package com.playlist.playlist.manager.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.List;

public record PlaylistRequestDTO(

    @NotBlank(message = "O nome da playlist é obrigatório")
    String nome,

    String descricao,

    @Valid
    List<MusicDTO> musicas

) {
}