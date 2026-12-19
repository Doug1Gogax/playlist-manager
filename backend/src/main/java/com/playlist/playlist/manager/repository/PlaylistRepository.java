
package com.playlist.playlist.manager.repository;

import com.playlist.playlist.manager.entity.Playlist;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlaylistRepository extends JpaRepository<Playlist, Long> {

    boolean existsByNomeNormalizado(String nomeNormalizado);

    boolean existsByNomeNormalizadoAndIdNot(
            String nomeNormalizado,
            Long id
    );
}
