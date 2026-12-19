package com.playlist.playlist.manager.service;

import com.playlist.playlist.manager.dto.MusicDTO;
import com.playlist.playlist.manager.dto.PlaylistRequestDTO;
import com.playlist.playlist.manager.dto.PlaylistResponseDTO;
import com.playlist.playlist.manager.entity.Music;
import com.playlist.playlist.manager.entity.Playlist;
import com.playlist.playlist.manager.repository.PlaylistRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class PlaylistService {

    private final PlaylistRepository repository;

    
    public PlaylistService(PlaylistRepository repository) {
        this.repository = repository;
    }

    
    @Transactional
    public PlaylistResponseDTO criar(PlaylistRequestDTO dto) {

        if (repository.existsByNome(dto.nome())) {
            throw new IllegalArgumentException(
                "Já existe uma playlist com esse nome"
            );
        }

        Playlist playlist = new Playlist();

        playlist.setNome(dto.nome());
        playlist.setDescricao(dto.descricao());
        playlist.setMusicas(converterMusicas(dto.musicas()));

        Playlist salva = repository.save(playlist);

        return converterParaDTO(salva);
    }

    
    @Transactional(readOnly = true)
    public List<PlaylistResponseDTO> listarTodas() {

        return repository.findAll()
                .stream()
                .map(this::converterParaDTO)
                .toList();
    }

    
    @Transactional(readOnly = true)
    public PlaylistResponseDTO buscarPorId(Long id) {

        Playlist playlist = buscarEntidade(id);

        return converterParaDTO(playlist);
    }

    
    @Transactional
    public PlaylistResponseDTO atualizar(
            Long id, PlaylistRequestDTO dto) {

        Playlist playlist = buscarEntidade(id);

        if (!playlist.getNome().equals(dto.nome())
                && repository.existsByNome(dto.nome())) {

            throw new IllegalArgumentException(
                "Já existe uma playlist com esse nome"
            );
        }

        playlist.setNome(dto.nome());
        playlist.setDescricao(dto.descricao());
        playlist.setMusicas(converterMusicas(dto.musicas()));

        return converterParaDTO(repository.save(playlist));
    }

    
    @Transactional
    public void excluir(Long id) {

        Playlist playlist = buscarEntidade(id);

        repository.delete(playlist);
    }

    
    private Playlist buscarEntidade(Long id) {

        return repository.findById(id)
                .orElseThrow(() ->
                    new java.util.NoSuchElementException(
                        "Playlist não encontrada: " + id
                    )
                );
    }

    
    private List<Music> converterMusicas(List<MusicDTO> dtos) {

        List<Music> musicas = new ArrayList<>();

        if (dtos != null) {

            for (MusicDTO dto : dtos) {

                Music music = new Music();

                music.setTitulo(dto.titulo());
                music.setArtista(dto.artista());
                music.setAlbum(dto.album());
                music.setAno(dto.ano());
                music.setGenero(dto.genero());

                musicas.add(music);
            }
        }

        return musicas;
    }

    
    private PlaylistResponseDTO converterParaDTO(
            Playlist playlist) {

        List<MusicDTO> musicas = playlist.getMusicas()
                .stream()
                .map(music -> new MusicDTO(
                        music.getTitulo(),
                        music.getArtista(),
                        music.getAlbum(),
                        music.getAno(),
                        music.getGenero()
                ))
                .toList();

        return new PlaylistResponseDTO(
                playlist.getId(),
                playlist.getNome(),
                playlist.getDescricao(),
                musicas
        );
    }
}