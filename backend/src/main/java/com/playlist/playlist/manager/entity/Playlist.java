
package com.playlist.playlist.manager.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import com.playlist.playlist.manager.util.NormalizadorTexto;

@Entity
@Table(name = "playlists")
public class Playlist {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String nome;

    @Column(
    name = "nome_normalizado",
    nullable = false,
    unique = true,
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

    // Construtor vazio
    public Playlist() {
    }

    // Construtor com parâmetros
    public Playlist(String nome, String descricao,
                    List<Music> musicas) {
        this.nome = nome;
        this.descricao = descricao;
        this.musicas = musicas;
    }

    // Getters e Setters
    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
    this.nome = nome;
    this.nomeNormalizado = NormalizadorTexto.normalizar(nome);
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

    public String getNomeNormalizado() {
    return nomeNormalizado;
    }

    public void setMusicas(List<Music> musicas) {
        this.musicas = musicas;
    }
}
