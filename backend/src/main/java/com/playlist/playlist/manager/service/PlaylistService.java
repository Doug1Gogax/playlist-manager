
package com.playlist.playlist.manager.service;

import com.playlist.playlist.manager.dto.MusicDTO;
import com.playlist.playlist.manager.dto.PlaylistRequestDTO;
import com.playlist.playlist.manager.dto.PlaylistResponseDTO;
import com.playlist.playlist.manager.entity.Music;
import com.playlist.playlist.manager.entity.Playlist;
import com.playlist.playlist.manager.repository.PlaylistRepository;
import com.playlist.playlist.manager.util.NormalizadorTexto;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;



@Service
public class PlaylistService {

    private String validarNomeNormalizado(String nome) {

    String nomeNormalizado =
            NormalizadorTexto.normalizar(nome);

    if (nomeNormalizado.isBlank()) {

        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "O nome da playlist é inválido"
        );
    }

        return nomeNormalizado;
    }

    private final PlaylistRepository repository;

    public PlaylistService(PlaylistRepository repository) {
        this.repository = repository;
    }

    // Cadastrar playlist
    @Transactional
    public PlaylistResponseDTO criar(PlaylistRequestDTO dto) {

        String nomeNormalizado =
        validarNomeNormalizado(dto.nome());

        if (repository.existsByNomeNormalizado(nomeNormalizado)) {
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

    // Listar todas as playlists
    @Transactional(readOnly = true)
    public List<PlaylistResponseDTO> listarTodas() {

        return repository.findAll()
                .stream()
                .map(this::converterParaDTO)
                .toList();
    }

    // Buscar playlist por ID
    @Transactional(readOnly = true)
    public PlaylistResponseDTO buscarPorId(Long id) {

        Playlist playlist = buscarEntidade(id);

        return converterParaDTO(playlist);
    }

    // Atualizar playlist
    @Transactional
    public PlaylistResponseDTO atualizar(
            Long id,
            PlaylistRequestDTO dto
    ) {

        Playlist playlist = buscarEntidade(id);

        String nomeNormalizado =
        validarNomeNormalizado(dto.nome());

        if (repository.existsByNomeNormalizadoAndIdNot(
                nomeNormalizado, id)) {

            throw new IllegalArgumentException(
                    "Já existe uma playlist com esse nome"
            );
        }

        playlist.setNome(dto.nome());
        playlist.setDescricao(dto.descricao());
        playlist.setMusicas(converterMusicas(dto.musicas()));

        Playlist atualizada = repository.save(playlist);

        return converterParaDTO(atualizada);
    }

    // Excluir playlist
    @Transactional
    public void excluir(Long id) {

        Playlist playlist = buscarEntidade(id);

        repository.delete(playlist);
    }

    // Buscar entidade no banco
    private Playlist buscarEntidade(Long id) {

        return repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException(
                        "Playlist não encontrada: " + id
                ));
    }

    // Converter DTOs de músicas em entidades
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

    // Converter entidade Playlist em DTO de resposta
    private PlaylistResponseDTO converterParaDTO(
            Playlist playlist
    ) {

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
