
package com.playlist.playlist.manager.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "tokens_recuperacao_senha")
public class TokenRecuperacaoSenha {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "token_hash", nullable = false,
            unique = true, length = 64)
    private String tokenHash;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(name = "criado_em", nullable = false)
    private Instant criadoEm;

    @Column(name = "expira_em", nullable = false)
    private Instant expiraEm;

    @Column(nullable = false)
    private boolean utilizado = false;

    @Column(name = "utilizado_em")
    private Instant utilizadoEm;

    public TokenRecuperacaoSenha() {
    }

    public TokenRecuperacaoSenha(
            String tokenHash,
            Usuario usuario,
            Instant criadoEm,
            Instant expiraEm) {

        this.tokenHash = tokenHash;
        this.usuario = usuario;
        this.criadoEm = criadoEm;
        this.expiraEm = expiraEm;
        this.utilizado = false;
    }

    public Long getId() {
        return id;
    }

    public String getTokenHash() {
        return tokenHash;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }

    public Instant getExpiraEm() {
        return expiraEm;
    }

    public boolean isUtilizado() {
        return utilizado;
    }

    public Instant getUtilizadoEm() {
        return utilizadoEm;
    }

    public boolean isExpirado() {
        return !Instant.now().isBefore(expiraEm);
    }

    public boolean isValido() {
        return !utilizado && !isExpirado();
    }

    public void marcarComoUtilizado() {
        this.utilizado = true;
        this.utilizadoEm = Instant.now();
    }
}
