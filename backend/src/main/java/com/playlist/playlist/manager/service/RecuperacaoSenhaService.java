
package com.playlist.playlist.manager.service;

import com.playlist.playlist.manager.dto.SolicitacaoRecuperacaoDTO;
import com.playlist.playlist.manager.dto.RedefinicaoSenhaDTO;
import com.playlist.playlist.manager.entity.Usuario;
import com.playlist.playlist.manager.entity.TokenRecuperacaoSenha;
import com.playlist.playlist.manager.repository.UsuarioRepository;
import com.playlist.playlist.manager.repository.TokenRecuperacaoSenhaRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Optional;


@Service
@Profile("dev")
public class RecuperacaoSenhaService {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(
                    RecuperacaoSenhaService.class
            );

    private static final SecureRandom RANDOM =
            new SecureRandom();

    private static final int LIMITE_SOLICITACOES = 3;

    private final UsuarioRepository usuarioRepository;

    private final TokenRecuperacaoSenhaRepository tokenRepository;

    private final PasswordEncoder passwordEncoder;

    private final EmailService emailService;

    private final ApplicationEventPublisher eventos;

    private final String urlBase;

    private final int validadeMinutos;

    public RecuperacaoSenhaService(
            UsuarioRepository usuarioRepository,
            TokenRecuperacaoSenhaRepository tokenRepository,
            PasswordEncoder passwordEncoder,
            EmailService emailService,
            ApplicationEventPublisher eventos,

            @Value("${app.recuperacao-senha.url-base}")
            String urlBase,

            @Value("${app.recuperacao-senha.validade-minutos:15}")
            int validadeMinutos) {

        this.usuarioRepository = usuarioRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
        this.eventos = eventos;
        this.urlBase = urlBase.replaceAll("/+$", "");
        this.validadeMinutos = validadeMinutos;
    }

    @Transactional
    public void solicitarRecuperacao(
            SolicitacaoRecuperacaoDTO dto) {

        String email = dto.email()
                .strip()
                .toLowerCase(Locale.ROOT);

        Optional<Usuario> resultado =
                usuarioRepository
                        .buscarPorEmailParaAtualizacao(email);

        // Não revelar se o usuário existe.
        if (resultado.isEmpty()) {
            return;
        }

        Usuario usuario = resultado.get();

        if (!usuario.isAtivo()) {
            return;
        }

        Instant agora = Instant.now();

        Instant inicioPeriodo =
                agora.minus(15, ChronoUnit.MINUTES);

        long quantidadeSolicitacoes =
                tokenRepository
                        .countByUsuario_IdAndCriadoEmAfter(
                                usuario.getId(),
                                inicioPeriodo
                        );

        if (quantidadeSolicitacoes >= LIMITE_SOLICITACOES) {
            return;
        }

        // Invalidar os links anteriores.
        tokenRepository.invalidarTokensDoUsuario(
                usuario.getId(),
                agora
        );

        String tokenOriginal = gerarToken();

        String tokenHash = gerarHash(tokenOriginal);

        Instant expiracao =
                agora.plus(
                        validadeMinutos,
                        ChronoUnit.MINUTES
                );

        TokenRecuperacaoSenha token =
                new TokenRecuperacaoSenha(
                        tokenHash,
                        usuario,
                        agora,
                        expiracao
                );

        tokenRepository.save(token);

        String linkRecuperacao =
                urlBase
                + "/redefinir-senha.html#token="
                + tokenOriginal;

        // O e-mail será enviado somente após
        // a confirmação da transação.
        eventos.publishEvent(
                new EmailRecuperacaoEvento(
                        usuario.getEmail(),
                        usuario.getNome(),
                        linkRecuperacao
                )
        );
    }

    @TransactionalEventListener(
            phase = TransactionPhase.AFTER_COMMIT
    )
    public void enviarEmailAposConfirmacao(
            EmailRecuperacaoEvento evento) {

        try {

            emailService.enviarEmailRecuperacao(
                    evento.email(),
                    evento.nome(),
                    evento.link()
            );

        } catch (Exception exception) {

            // Não registrar senhas, tokens ou links.
            LOGGER.warn(
                    "Não foi possível enviar o e-mail "
                    + "de recuperação de senha."
            );
        }
    }

    @Transactional
    public void redefinirSenha(
            RedefinicaoSenhaDTO dto) {

        validarNovaSenha(
                dto.novaSenha(),
                dto.confirmarSenha()
        );

        String tokenHash = gerarHash(dto.token());

        TokenRecuperacaoSenha tokenInicial =
                tokenRepository
                        .findByTokenHash(tokenHash)
                        .orElseThrow(this::tokenInvalido);

        Long usuarioId =
                tokenInicial.getUsuario().getId();

        // Bloquear primeiro o usuário, mantendo
        // a mesma ordem da solicitação de recuperação.
        Usuario usuario =
                usuarioRepository
                        .buscarPorIdParaAtualizacao(usuarioId)
                        .orElseThrow(this::tokenInvalido);

        if (!usuario.isAtivo()) {
            throw tokenInvalido();
        }

        Instant agora = Instant.now();

        // Consumir o token atomicamente.
        int tokensConsumidos =
                tokenRepository.consumirTokenValido(
                        tokenHash,
                        agora
                );

        if (tokensConsumidos != 1) {
            throw tokenInvalido();
        }

        // A atualização do token limpa o contexto JPA.
        // Recuperar novamente a entidade gerenciada.
        usuario = usuarioRepository
                .buscarPorIdParaAtualizacao(usuarioId)
                .orElseThrow(this::tokenInvalido);

        usuario.setSenha(
                passwordEncoder.encode(dto.novaSenha())
        );

        usuario.invalidarSessoes();

        usuarioRepository.save(usuario);

        tokenRepository.invalidarTokensDoUsuario(
                usuarioId,
                agora
        );
    }

    private String gerarToken() {

        byte[] bytes = new byte[32];

        RANDOM.nextBytes(bytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);
    }

    private String gerarHash(String token) {

        try {

            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException exception) {

            throw new IllegalStateException(
                    "Não foi possível gerar o hash.",
                    exception
            );
        }
    }

    private void validarNovaSenha(
            String novaSenha,
            String confirmarSenha) {

        if (novaSenha == null
                || novaSenha.isBlank()
                || novaSenha.length() < 8) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A senha deve ter pelo menos 8 caracteres"
            );
        }

        if (!novaSenha.equals(confirmarSenha)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "As senhas não coincidem"
            );
        }

        if (novaSenha.getBytes(
                StandardCharsets.UTF_8
        ).length > 72) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A senha deve possuir no máximo 72 bytes"
            );
        }
    }

    private ResponseStatusException tokenInvalido() {

        return new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Link de recuperação inválido ou expirado"
        );
    }

    public record EmailRecuperacaoEvento(
            String email,
            String nome,
            String link
    ) {
    }
}
