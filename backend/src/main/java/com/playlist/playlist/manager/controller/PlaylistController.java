
package com.playlist.playlist.manager.controller;

import com.playlist.playlist.manager.dto.PlaylistRequestDTO;
import com.playlist.playlist.manager.dto.PlaylistResponseDTO;
import com.playlist.playlist.manager.service.PlaylistService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/playlists")
public class PlaylistController {

    private final PlaylistService service;

    public PlaylistController(PlaylistService service) {
        this.service = service;
    }


    @PostMapping
    public ResponseEntity<PlaylistResponseDTO> criar(
            @Valid @RequestBody PlaylistRequestDTO dto,
            Authentication authentication) {

        PlaylistResponseDTO playlist = service.criar(
                dto,
                authentication.getName()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(playlist);
    }


    @GetMapping
    public ResponseEntity<List<PlaylistResponseDTO>> listarTodas(
            Authentication authentication) {

        return ResponseEntity.ok(
                service.listarTodas(
                        authentication.getName()
                )
        );
    }


    @GetMapping("/{id}")
    public ResponseEntity<PlaylistResponseDTO> buscarPorId(
            @PathVariable Long id,
            Authentication authentication) {

        return ResponseEntity.ok(
                service.buscarPorId(
                        id,
                        authentication.getName()
                )
        );
    }


    @PutMapping("/{id}")
    public ResponseEntity<PlaylistResponseDTO> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody PlaylistRequestDTO dto,
            Authentication authentication) {

        return ResponseEntity.ok(
                service.atualizar(
                        id,
                        dto,
                        authentication.getName()
                )
        );
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(
            @PathVariable Long id,
            Authentication authentication) {

        service.excluir(
                id,
                authentication.getName()
        );

        return ResponseEntity.noContent().build();
    }
}
