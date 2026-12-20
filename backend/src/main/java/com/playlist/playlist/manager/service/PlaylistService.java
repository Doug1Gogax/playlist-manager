
package com.playlist.playlist.manager.service;

import com.playlist.playlist.manager.dto.MusicDTO;
import com.playlist.playlist.manager.dto.PlaylistRequestDTO;
import com.playlist.playlist.manager.dto.PlaylistResponseDTO;
import com.playlist.playlist.manager.entity.Music;
import com.playlist.playlist.manager.entity.Playlist;
import com.playlist.playlist.manager.entity.Usuario;
import com.playlist.playlist.manager.repository.PlaylistRepository;
import com.playlist.playlist.manager.util.NormalizadorTexto;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class PlaylistService {

    private final PlaylistRepository repository;
    private final UsuarioService usuarioService;

    public PlaylistService(
            PlaylistRepository repository,
            UsuarioService usuarioService) {

        this.repository = repository;
        this.usuarioService = usuarioService;
    }


    @Transactional
    public PlaylistResponseDTO criar(
            PlaylistRequestDTO dto,
            String email) {
        Usuario usuario = buscarUsuario(email);

        String nomeNormalizado =
                validarNomeNormalizado(dto.nome());

        if (repository.existsByNomeNormalizadoAndUsuario_Id(
                nomeNormalizado,
                usuario.getId())) {

            throw new IllegalArgumentException(
                    "Já existe uma playlist com esse nome"
            );
        }

        Playlist playlist = new Playlist();

        playlist.setNome(dto.nome());
        playlist.setDescricao(dto.descricao());
        playlist.setMusicas(converterMusicas(dto.musicas()));
        playlist.setUsuario(usuario);

        Playlist playlistSalva = repository.save(playlist);

        return converterParaDTO(playlistSalva);
    }


    @Transactional(readOnly = true)
    public List<PlaylistResponseDTO> listarTodas(String email) {

        Usuario usuario = buscarUsuario(email);

        return repository
                .findAllByUsuario_Id(usuario.getId())
                .stream()
                .map(this::converterParaDTO)
                .toList();
    }


    @Transactional(readOnly = true)
    public PlaylistResponseDTO buscarPorId(
            Long id,
            String email) {

        Usuario usuario = buscarUsuario(email);

        Playlist playlist = buscarEntidade(
                id,
                usuario.getId()
        );

        return converterParaDTO(playlist);
    }


    @Transactional
    public PlaylistResponseDTO atualizar(
            Long id,
            PlaylistRequestDTO dto,
            String email) {

        Usuario usuario = buscarUsuario(email);

        Playlist playlist = buscarEntidade(
                id,
                usuario.getId()
        );

        String nomeNormalizado =
                validarNomeNormalizado(dto.nome());

        if (repository
                .existsByNomeNormalizadoAndUsuario_IdAndIdNot(
                        nomeNormalizado,
                        usuario.getId(),
                        id)) {

            throw new IllegalArgumentException(
                    "Já existe uma playlist com esse nome"
            );
        }

        playlist.setNome(dto.nome());
        playlist.setDescricao(dto.descricao());
        playlist.setMusicas(converterMusicas(dto.musicas()));

        Playlist playlistAtualizada =
                repository.save(playlist);

        return converterParaDTO(playlistAtualizada);
    }


    @Transactional
    public void excluir(Long id, String email) {

        Usuario usuario = buscarUsuario(email);

        Playlist playlist = buscarEntidade(
                id,
                usuario.getId()
        );

        repository.delete(playlist);
    }

    @Transactional(readOnly = true)
public PlaylistResponseDTO buscarPorNome(
        String nome,
        String email) {

    Usuario usuario = buscarUsuario(email);

    Playlist playlist = buscarEntidadePorNome(
            nome,
            usuario.getId()
    );

    return converterParaDTO(playlist);
}

@Transactional
public void excluirPorNome(
        String nome,
        String email) {

    Usuario usuario = buscarUsuario(email);

    Playlist playlist = buscarEntidadePorNome(
            nome,
            usuario.getId()
    );

    repository.delete(playlist);
}

private Playlist buscarEntidadePorNome(
        String nome,
        Long usuarioId) {

    String nomeNormalizado =
            validarNomeNormalizado(nome);

    return repository
            .findByNomeNormalizadoAndUsuario_Id(
                    nomeNormalizado,
                    usuarioId
            )
            .orElseThrow(() ->
                    new NoSuchElementException(
                            "Playlist não encontrada: " + nome
                    )
            );
}
@Transactional
public PlaylistResponseDTO atualizarPorNome(
        String nome,
        PlaylistRequestDTO dto,
        String email) {

    Usuario usuario = buscarUsuario(email);

    Playlist playlist = buscarEntidadePorNome(
            nome,
            usuario.getId()
    );

    return atualizar(playlist.getId(), dto, email);
}

private Usuario buscarUsuario(String email) {

        Usuario usuario =
                usuarioService.buscarEntidadePorEmail(email);

        if (!usuario.isAtivo()) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Usuário inativo"
            );
        }

        return usuario;
    }


    private Playlist buscarEntidade(
            Long id,
            Long usuarioId) {

        return repository
                .findByIdAndUsuario_Id(id, usuarioId)
                .orElseThrow(() ->
                        new NoSuchElementException(
                                "Playlist não encontrada: " + id
                        )
                );
    }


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

    // Converter DTOs de músicas para entidades
    private List<Music> converterMusicas(
            List<MusicDTO> dtos) {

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

        List<MusicDTO> musicas = playlist
                .getMusicas()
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
