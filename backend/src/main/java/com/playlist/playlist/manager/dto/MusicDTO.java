package com.playlist.playlist.manager.dto;

import jakarta.validation.constraints.NotBlank;

public record MusicDTO(
        @NotBlank(message = "O título da música é obrigatório") String titulo,
        String artista,
        String album,
        String ano,
        String genero) {}
