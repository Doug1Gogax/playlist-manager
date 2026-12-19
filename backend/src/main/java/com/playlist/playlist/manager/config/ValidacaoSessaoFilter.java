
package com.playlist.playlist.manager.config;

import com.playlist.playlist.manager.repository.UsuarioRepository;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Objects;

public class ValidacaoSessaoFilter
        extends OncePerRequestFilter {

    private final UsuarioRepository usuarioRepository;

    public ValidacaoSessaoFilter(
            UsuarioRepository usuarioRepository) {

        this.usuarioRepository = usuarioRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        if (authentication != null
                && authentication.isAuthenticated()
                && !(authentication
                    instanceof AnonymousAuthenticationToken)) {

            HttpSession sessao = request.getSession(false);

            Object versaoSessao = sessao == null
                    ? null
                    : sessao.getAttribute("versaoSessao");

            boolean sessaoValida =
                    usuarioRepository
                        .findByEmailIgnoreCase(
                                authentication.getName()
                        )
                        .map(usuario ->
                            usuario.isAtivo()
                            && Objects.equals(
                                versaoSessao,
                                usuario.getVersaoSessao()
                            )
                        )
                        .orElse(false);

            if (!sessaoValida) {

                SecurityContextHolder.clearContext();

                if (sessao != null) {
                    sessao.invalidate();
                }
            }
        }

        filterChain.doFilter(request, response);
    }
}
