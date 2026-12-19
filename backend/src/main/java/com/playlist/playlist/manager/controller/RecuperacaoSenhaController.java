
package com.playlist.playlist.manager.controller;

import com.playlist.playlist.manager.dto.SolicitacaoRecuperacaoDTO;
import com.playlist.playlist.manager.dto.RedefinicaoSenhaDTO;
import com.playlist.playlist.manager.service.RecuperacaoSenhaService;

import jakarta.validation.Valid;

import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
@Profile("dev")
public class RecuperacaoSenhaController {

    private final RecuperacaoSenhaService recuperacaoSenhaService;

    public RecuperacaoSenhaController(
            RecuperacaoSenhaService recuperacaoSenhaService) {

        this.recuperacaoSenhaService = recuperacaoSenhaService;
    }

    @PostMapping("/esqueci-senha")
    public ResponseEntity<Map<String, String>> solicitarRecuperacao(
            @Valid @RequestBody SolicitacaoRecuperacaoDTO dto) {

        recuperacaoSenhaService.solicitarRecuperacao(dto);

        return ResponseEntity.accepted().body(
                Map.of(
                    "mensagem",
                    "Se o e-mail estiver cadastrado, "
                    + "você receberá as instruções "
                    + "para recuperar sua senha."
                )
        );
    }

    @PostMapping("/redefinir-senha")
    public ResponseEntity<Map<String, String>> redefinirSenha(
            @Valid @RequestBody RedefinicaoSenhaDTO dto) {

        recuperacaoSenhaService.redefinirSenha(dto);

        return ResponseEntity.ok(
                Map.of(
                    "mensagem",
                    "Senha redefinida com sucesso!"
                )
        );
    }
}
