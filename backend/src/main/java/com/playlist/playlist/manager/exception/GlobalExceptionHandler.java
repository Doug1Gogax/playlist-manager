
package com.playlist.playlist.manager.exception;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    
    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<ErroResposta> tratarNaoEncontrado(
            NoSuchElementException ex,
            HttpServletRequest request
    ) {

        return criarResposta(
                HttpStatus.NOT_FOUND,
                "Playlist não encontrada",
                ex.getMessage(),
                request
        );
    }

    
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErroResposta> tratarConflito(
            IllegalArgumentException ex,
            HttpServletRequest request
    ) {

        return criarResposta(
                HttpStatus.CONFLICT,
                "Conflito de dados",
                ex.getMessage(),
                request
        );
    }

    
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResposta> tratarValidacao(
            MethodArgumentNotValidException ex,
            HttpServletRequest request
    ) {

        String mensagem = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(erro -> erro.getField()
                        + ": "
                        + erro.getDefaultMessage())
                .collect(Collectors.joining("; "));

        return criarResposta(
                HttpStatus.BAD_REQUEST,
                "Erro de validação",
                mensagem,
                request
        );
    }

    
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErroResposta> tratarIntegridadeDados(
            DataIntegrityViolationException ex,
            HttpServletRequest request
    ) {

        return criarResposta(
                HttpStatus.CONFLICT,
                "Conflito de dados",
                "Não foi possível salvar a playlist devido a um conflito de integridade dos dados",
                request
        );
    }

    
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErroResposta> tratarStatusResposta(
            ResponseStatusException ex,
            HttpServletRequest request
    ) {

        HttpStatus status =
                HttpStatus.valueOf(ex.getStatusCode().value());

        return criarResposta(
                status,
                "Erro na requisição",
                ex.getReason(),
                request
        );
    }

    
    private ResponseEntity<ErroResposta> criarResposta(
            HttpStatus status,
            String erro,
            String mensagem,
            HttpServletRequest request
    ) {

        ErroResposta resposta = new ErroResposta(
                LocalDateTime.now(),
                status.value(),
                erro,
                mensagem,
                request.getRequestURI()
        );

        return ResponseEntity.status(status).body(resposta);
    }
}
