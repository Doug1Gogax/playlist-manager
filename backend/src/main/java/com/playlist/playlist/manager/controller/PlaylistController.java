package com.playlist.playlist.manager.controller;

import com.playlist.playlist.manager.dto.PlaylistRequestDTO;
import com.playlist.playlist.manager.dto.PlaylistResponseDTO;
import com.playlist.playlist.manager.service.PlaylistService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
            @Valid @RequestBody PlaylistRequestDTO dto) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(service.criar(dto));
    }

    
    @GetMapping
    public ResponseEntity<List<PlaylistResponseDTO>> listarTodas() {

        return ResponseEntity.ok(service.listarTodas());
    }

    
    @GetMapping("/{id}")
    public ResponseEntity<PlaylistResponseDTO> buscarPorId(
            @PathVariable Long id) {

        return ResponseEntity.ok(service.buscarPorId(id));
    }

    
    @PutMapping("/{id}")
    public ResponseEntity<PlaylistResponseDTO> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody PlaylistRequestDTO dto) {

        return ResponseEntity.ok(service.atualizar(id, dto));
    }

    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(
            @PathVariable Long id) {

        service.excluir(id);

        return ResponseEntity.noContent().build();
    }
}