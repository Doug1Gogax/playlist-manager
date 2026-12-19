
package com.playlist.playlist.manager.service;

import com.playlist.playlist.manager.dto.CadastroUsuarioDTO;
import com.playlist.playlist.manager.dto.UsuarioResponseDTO;
import com.playlist.playlist.manager.entity.Usuario;
import com.playlist.playlist.manager.repository.UsuarioRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
public class UsuarioService {

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository repository,
            PasswordEncoder passwordEncoder) {

        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    // Cadastrar novo usuário
    @Transactional
    public UsuarioResponseDTO cadastrar(CadastroUsuarioDTO dto) {

        String email = normalizarEmail(dto.email());

        if (repository.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Já existe um usuário com esse e-mail"
            );
        }

        validarSenha(dto.senha());

        Usuario usuario = new Usuario();

        usuario.setNome(dto.nome().strip());
        usuario.setEmail(email);

        usuario.setSenha(
                passwordEncoder.encode(dto.senha())
        );

        usuario.setAtivo(true);

        Usuario usuarioSalvo = repository.save(usuario);

        return converterParaDTO(usuarioSalvo);
    }

    // Buscar usuário pelo ID
    @Transactional(readOnly = true)
    public UsuarioResponseDTO buscarPorId(Long id) {

        Usuario usuario = repository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Usuário não encontrado"
                        )
                );

        return converterParaDTO(usuario);
    }

    // Buscar entidade pelo e-mail
    @Transactional(readOnly = true)
    public Usuario buscarEntidadePorEmail(String email) {

        return repository.findByEmailIgnoreCase(
                normalizarEmail(email)
        ).orElseThrow(() ->
                new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuário não encontrado"
                )
        );
    }

    // Buscar dados públicos do usuário
    @Transactional(readOnly = true)
    public UsuarioResponseDTO buscarPorEmail(String email) {

        Usuario usuario = buscarEntidadePorEmail(email);

        return converterParaDTO(usuario);
    }

    // Normalizar e-mail
    private String normalizarEmail(String email) {

        return email.strip()
                .toLowerCase(Locale.ROOT);
    }

    // Validar tamanho da senha
    private void validarSenha(String senha) {

        if (senha == null || senha.isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A senha é obrigatória"
            );
        }

        if (senha.length() < 8) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A senha deve ter pelo menos 8 caracteres"
            );
        }

        if (senha.getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A senha deve possuir no máximo 72 bytes"
            );
        }
    }

    // Converter entidade para DTO
    private UsuarioResponseDTO converterParaDTO(Usuario usuario) {

        return new UsuarioResponseDTO(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.isAtivo()
        );
    }
}
