package com.playlist.playlist.manager.config;

import com.playlist.playlist.manager.repository.UsuarioRepository;
import com.playlist.playlist.manager.service.UsuarioDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextHolderFilter;
import org.springframework.security.web.context.SecurityContextRepository;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public AuthenticationManager authenticationManager(
            UsuarioDetailsService usuarioDetailsService, PasswordEncoder passwordEncoder) {

        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(usuarioDetailsService);

        provider.setPasswordEncoder(passwordEncoder);

        return new ProviderManager(provider);
    }

    @Bean
    public SecurityContextRepository securityContextRepository() {

        return new HttpSessionSecurityContextRepository();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            SecurityContextRepository securityContextRepository,
            UsuarioRepository usuarioRepository)
            throws Exception {

        http.addFilterAfter(
                        new ValidacaoSessaoFilter(usuarioRepository),
                        SecurityContextHolderFilter.class)
                .authorizeHttpRequests(
                        auth ->
                                auth.requestMatchers(
                                                "/login.html",
                                                "/cadastro.html",
                                                "/esqueci-senha.html",
                                                "/redefinir-senha.html",
                                                "/css/**",
                                                "/js/**",
                                                "/assets/**",
                                                "/favicon.ico",
                                                "/error")
                                        .permitAll()
                                        .requestMatchers(
                                                "/auth/cadastro",
                                                "/auth/login",
                                                "/auth/csrf",
                                                "/auth/esqueci-senha",
                                                "/auth/redefinir-senha")
                                        .permitAll()
                                        .anyRequest()
                                        .authenticated())
                .csrf(csrf -> {})
                .sessionManagement(
                        session -> session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
                .securityContext(
                        context -> context.securityContextRepository(securityContextRepository))
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable())
                .requestCache(cache -> cache.disable())
                .exceptionHandling(
                        exception ->
                                exception.authenticationEntryPoint(
                                        (request, response, authException) -> {
                                            String caminho = request.getRequestURI();

                                            String contexto = request.getContextPath();

                                            boolean paginaInicial =
                                                    caminho.equals(contexto + "/")
                                                            || caminho.equals(
                                                                    contexto + "/index.html");

                                            boolean requisicaoGet =
                                                    "GET".equals(request.getMethod());

                                            if (paginaInicial && requisicaoGet) {

                                                response.sendRedirect(contexto + "/login.html");

                                            } else {

                                                response.setStatus(HttpStatus.UNAUTHORIZED.value());
                                            }
                                        }))
                .logout(
                        logout ->
                                logout.logoutUrl("/auth/logout")
                                        .invalidateHttpSession(true)
                                        .clearAuthentication(true)
                                        .deleteCookies("JSESSIONID")
                                        .logoutSuccessHandler(
                                                (request, response, authentication) ->
                                                        response.setStatus(
                                                                HttpStatus.NO_CONTENT.value())));

        return http.build();
    }
}
