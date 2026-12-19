package com.playlist.playlist.manager.exception;

import java.time.LocalDateTime;

public record ErroResposta(

    LocalDateTime dataHora,
    int status,
    String erro,
    String mensagem,
    String caminho

) {}