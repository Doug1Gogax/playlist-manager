package com.playlist.playlist.manager.dto;

import java.util.List;

public record PlaylistResponseDTO(

    Long id,

    String nome,

    String descricao,

    List<MusicDTO> musicas

) {
}