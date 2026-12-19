
package com.playlist.playlist.manager.repository;

import com.playlist.playlist.manager.entity.TokenRecuperacaoSenha;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;

public interface TokenRecuperacaoSenhaRepository
        extends JpaRepository<TokenRecuperacaoSenha, Long> {

    Optional<TokenRecuperacaoSenha> findByTokenHash(
            String tokenHash
    );

    long countByUsuario_IdAndCriadoEmAfter(
            Long usuarioId,
            Instant criadoEm
    );

    @Modifying(
        flushAutomatically = true,
        clearAutomatically = true
    )
    @Query("""
        UPDATE TokenRecuperacaoSenha t
        SET t.utilizado = true,
            t.utilizadoEm = :agora
        WHERE t.tokenHash = :tokenHash
          AND t.utilizado = false
          AND t.expiraEm > :agora
        """)
    int consumirTokenValido(
            @Param("tokenHash") String tokenHash,
            @Param("agora") Instant agora
    );

    @Modifying(flushAutomatically = true)
    @Query("""
        UPDATE TokenRecuperacaoSenha t
        SET t.utilizado = true,
            t.utilizadoEm = :agora
        WHERE t.usuario.id = :usuarioId
          AND t.utilizado = false
        """)
    int invalidarTokensDoUsuario(
            @Param("usuarioId") Long usuarioId,
            @Param("agora") Instant agora
    );
}
