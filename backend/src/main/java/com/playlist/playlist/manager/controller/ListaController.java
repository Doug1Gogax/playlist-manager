package com.playlist.playlist.manager.controller;

import com.playlist.playlist.manager.dto.ListaRequestDTO;
import com.playlist.playlist.manager.dto.ListaResponseDTO;
import com.playlist.playlist.manager.dto.PlaylistResponseDTO;
import com.playlist.playlist.manager.service.PlaylistService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/lists")
public class ListaController {

    private final PlaylistService service;

    public ListaController(PlaylistService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ListaResponseDTO> criar(
            @Valid @RequestBody ListaRequestDTO dto,
            Authentication authentication) {

        PlaylistResponseDTO playlist = service.criar(
                dto.converterParaPlaylist(),
                authentication.getName()
        );

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{listName}")
                .encode()
                .buildAndExpand(playlist.nome())
                .toUri();

        return ResponseEntity
                .created(location)
                .body(ListaResponseDTO.converter(playlist));
    }

    @GetMapping
    public ResponseEntity<List<ListaResponseDTO>> listarTodas(
            Authentication authentication) {

        List<ListaResponseDTO> listas = service
                .listarTodas(authentication.getName())
                .stream()
                .map(ListaResponseDTO::converter)
                .toList();

        return ResponseEntity.ok(listas);
    }

    @GetMapping("/{listName}")
    public ResponseEntity<ListaResponseDTO> buscarPorNome(
            @PathVariable("listName") String listName,
            Authentication authentication) {

        PlaylistResponseDTO playlist = service.buscarPorNome(
                listName,
                authentication.getName()
        );

        return ResponseEntity.ok(
                ListaResponseDTO.converter(playlist)
        );
    }


    @PutMapping("/{listName}")
        public ResponseEntity<ListaResponseDTO> atualizar(
        @PathVariable("listName") String listName,
        @Valid @RequestBody ListaRequestDTO dto,
        Authentication authentication) {

    PlaylistResponseDTO playlist = service.atualizarPorNome(
            listName,
            dto.converterParaPlaylist(),
            authentication.getName()
    );

    return ResponseEntity.ok(
            ListaResponseDTO.converter(playlist)
    );
}

    @DeleteMapping("/{listName}")
    public ResponseEntity<Void> excluir(
            @PathVariable("listName") String listName,
            Authentication authentication) {

        service.excluirPorNome(
                listName,
                authentication.getName()
        );

        return ResponseEntity.noContent().build();
    }
}