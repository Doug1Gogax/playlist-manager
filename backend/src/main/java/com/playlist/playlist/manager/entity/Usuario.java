
package com.playlist.playlist.manager.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nome;

    @Column(
        nullable = false,
        unique = true,
        length = 254
    )
    private String email;

    @Column(nullable = false, length = 255)
    private String senha;

    @Column(nullable = false)
    private boolean ativo = true;

    @Column(name = "versao_sessao")
    private Long versaoSessao = 0L;

    public Usuario() {
    }

    public Usuario(
            String nome,
            String email,
            String senha) {

        this.nome = nome;
        this.email = email;
        this.senha = senha;
        this.ativo = true;
        this.versaoSessao = 0L;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    public Long getVersaoSessao() {
        return versaoSessao == null
                ? 0L
                : versaoSessao;
    }

    public void invalidarSessoes() {
        this.versaoSessao = getVersaoSessao() + 1L;
    }
}
