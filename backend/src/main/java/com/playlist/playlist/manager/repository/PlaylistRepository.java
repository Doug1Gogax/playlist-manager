package com.playlist.playlist.manager.repository;

import com.playlist.playlist.manager.entity.Playlist;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PlaylistRepository
        extends JpaRepository<Playlist, Long> {

    List<Playlist> findAllByUsuario_Id(Long usuarioId);

    Optional<Playlist> findByIdAndUsuario_Id(
            Long id,
            Long usuarioId
    );

    Optional<Playlist> findByNomeNormalizadoAndUsuario_Id(
            String nomeNormalizado,
            Long usuarioId
    );

    boolean existsByNomeNormalizadoAndUsuario_Id(
            String nomeNormalizado,
            Long usuarioId
    );

    boolean existsByNomeNormalizadoAndUsuario_IdAndIdNot(
            String nomeNormalizado,
            Long usuarioId,
            Long id
    );
}