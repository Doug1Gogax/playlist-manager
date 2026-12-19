
package com.playlist.playlist.manager.entity;

import com.playlist.playlist.manager.util.NormalizadorTexto;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
    name = "playlists",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_playlist_usuario_nome",
            columnNames = {
                "usuario_id",
                "nome_normalizado"
            }
        )
    }
)
public class Playlist {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Column(
        name = "nome_normalizado",
        nullable = false,
        length = 1024
    )
    private String nomeNormalizado;

    private String descricao;

    @ElementCollection
    @CollectionTable(
        name = "playlist_musicas",
        joinColumns = @JoinColumn(name = "playlist_id")
    )
    @OrderColumn(name = "ordem")
    private List<Music> musicas = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;


    public Playlist() {
    }


    public Playlist(String nome, String descricao) {
        setNome(nome);
        this.descricao = descricao;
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
        this.nomeNormalizado =
                NormalizadorTexto.normalizar(nome);
    }


    public String getNomeNormalizado() {
        return nomeNormalizado;
    }


    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }


    public List<Music> getMusicas() {
        return musicas;
    }

    public void setMusicas(List<Music> musicas) {
        this.musicas = musicas != null
                ? new ArrayList<>(musicas)
                : new ArrayList<>();
    }


    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }
}
