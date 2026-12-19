
package com.playlist.playlist.manager.controller;

import com.playlist.playlist.manager.dto.CadastroUsuarioDTO;
import com.playlist.playlist.manager.dto.LoginDTO;
import com.playlist.playlist.manager.dto.UsuarioResponseDTO;
import com.playlist.playlist.manager.entity.Usuario;
import com.playlist.playlist.manager.repository.UsuarioRepository;
import com.playlist.playlist.manager.service.UsuarioService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.HttpSessionCsrfTokenRepository;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UsuarioService usuarioService;
    private final UsuarioRepository usuarioRepository;
    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;

    public AuthController(
            UsuarioService usuarioService,
            UsuarioRepository usuarioRepository,
            AuthenticationManager authenticationManager,
            SecurityContextRepository securityContextRepository) {

        this.usuarioService = usuarioService;
        this.usuarioRepository = usuarioRepository;
        this.authenticationManager = authenticationManager;
        this.securityContextRepository = securityContextRepository;
    }

    @PostMapping("/cadastro")
    public ResponseEntity<UsuarioResponseDTO> cadastrar(
            @Valid @RequestBody CadastroUsuarioDTO dto) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(usuarioService.cadastrar(dto));
    }

    @PostMapping("/login")
    public ResponseEntity<UsuarioResponseDTO> login(
            @Valid @RequestBody LoginDTO dto,
            HttpServletRequest request,
            HttpServletResponse response) {

        String email = dto.email()
                .strip()
                .toLowerCase(Locale.ROOT);

        if (dto.senha().getBytes(
                StandardCharsets.UTF_8
        ).length > 72) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "E-mail ou senha inválidos"
            );
        }

        Long versaoSessao = usuarioRepository
                .findByEmailIgnoreCase(email)
                .map(Usuario::getVersaoSessao)
                .orElse(-1L);

        Authentication authentication;

        try {

            authentication =
                    authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                email,
                                dto.senha()
                        )
                    );

        } catch (AuthenticationException exception) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "E-mail ou senha inválidos"
            );
        }

        request.getSession(true);
        request.changeSessionId();

        request.getSession().setAttribute(
                "versaoSessao",
                versaoSessao
        );

        new HttpSessionCsrfTokenRepository()
                .saveToken(null, request, response);

        SecurityContext context =
                SecurityContextHolder.createEmptyContext();

        context.setAuthentication(authentication);

        SecurityContextHolder.setContext(context);

        securityContextRepository.saveContext(
                context,
                request,
                response
        );

        return ResponseEntity.ok(
                usuarioService.buscarPorEmail(
                        authentication.getName()
                )
        );
    }

    @GetMapping("/me")
    public ResponseEntity<UsuarioResponseDTO> consultarUsuario(
            Authentication authentication) {

        return ResponseEntity.ok(
                usuarioService.buscarPorEmail(
                        authentication.getName()
                )
        );
    }

    @GetMapping("/csrf")
    public ResponseEntity<Map<String, String>> obterCsrf(
            CsrfToken csrfToken) {

        return ResponseEntity.ok(
                Map.of(
                    "token", csrfToken.getToken(),
                    "headerName", csrfToken.getHeaderName(),
                    "parameterName", csrfToken.getParameterName()
                )
        );
    }
}
