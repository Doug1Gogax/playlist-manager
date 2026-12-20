package com.playlist.playlist.manager.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record ListaResponseDTO(

        String nome,

        @JsonProperty("descrição")
        String descricao,

        @JsonProperty("músicas")
        List<MusicDTO> musicas

) {

    public static ListaResponseDTO converter(
            PlaylistResponseDTO playlist) {

        return new ListaResponseDTO(
                playlist.nome(),
                playlist.descricao(),
                playlist.musicas()
        );
    }
}