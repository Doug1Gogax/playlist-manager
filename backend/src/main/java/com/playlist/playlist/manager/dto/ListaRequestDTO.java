package com.playlist.playlist.manager.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonAlias;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import java.util.List;

public record ListaRequestDTO(

        @NotBlank(message = "O nome da playlist é obrigatório")
        String nome,

        @JsonProperty("descrição")
        @JsonAlias("descricao")
        String descricao,

        @JsonProperty("músicas")
        @JsonAlias("musicas")
        @Valid
        List<MusicDTO> musicas

) {

    public PlaylistRequestDTO converterParaPlaylist() {

        return new PlaylistRequestDTO(
                nome,
                descricao,
                musicas
        );
    }
}