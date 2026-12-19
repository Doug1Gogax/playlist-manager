
package com.playlist.playlist.manager.controller;

import com.playlist.playlist.manager.dto.CadastroUsuarioDTO;
import com.playlist.playlist.manager.dto.LoginDTO;
import com.playlist.playlist.manager.dto.UsuarioResponseDTO;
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
    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;

    public AuthController(
            UsuarioService usuarioService,
            AuthenticationManager authenticationManager,
            SecurityContextRepository securityContextRepository) {

        this.usuarioService = usuarioService;
        this.authenticationManager = authenticationManager;
        this.securityContextRepository = securityContextRepository;
    }

    // Cadastrar novo usuário
    @PostMapping("/cadastro")
    public ResponseEntity<UsuarioResponseDTO> cadastrar(
            @Valid @RequestBody CadastroUsuarioDTO dto) {

        UsuarioResponseDTO usuario =
                usuarioService.cadastrar(dto);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(usuario);
    }

    // Autenticar usuário
    @PostMapping("/login")
    public ResponseEntity<UsuarioResponseDTO> login(
            @Valid @RequestBody LoginDTO dto,
            HttpServletRequest request,
            HttpServletResponse response) {

        String email = dto.email()
                .strip()
                .toLowerCase(Locale.ROOT);

        if (dto.senha()
                .getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "E-mail ou senha inválidos"
            );
        }

        Authentication authentication;

        try {

            authentication = authenticationManager.authenticate(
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

        // Renovar o identificador da sessão
        request.getSession(true);
        request.changeSessionId();

        // Invalidar o token CSRF anterior ao login
        new HttpSessionCsrfTokenRepository()
                .saveToken(null, request, response);

        // Criar contexto de segurança
        SecurityContext context =
                SecurityContextHolder.createEmptyContext();

        context.setAuthentication(authentication);

        SecurityContextHolder.setContext(context);

        // Salvar autenticação na sessão HTTP
        securityContextRepository.saveContext(
                context,
                request,
                response
        );

        UsuarioResponseDTO usuario =
                usuarioService.buscarPorEmail(
                        authentication.getName()
                );

        return ResponseEntity.ok(usuario);
    }

    // Consultar usuário autenticado
    @GetMapping("/me")
    public ResponseEntity<UsuarioResponseDTO> consultarUsuario(
            Authentication authentication) {

        UsuarioResponseDTO usuario =
                usuarioService.buscarPorEmail(
                        authentication.getName()
                );

        return ResponseEntity.ok(usuario);
    }

    // Disponibilizar token CSRF para o frontend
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
