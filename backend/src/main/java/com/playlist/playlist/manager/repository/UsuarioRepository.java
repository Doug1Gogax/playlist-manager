
package com.playlist.playlist.manager.repository;

import com.playlist.playlist.manager.entity.Usuario;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UsuarioRepository
        extends JpaRepository<Usuario, Long> {

    // Buscar usuário pelo e-mail
    Optional<Usuario> findByEmailIgnoreCase(String email);

    // Verificar se o e-mail já está cadastrado
    boolean existsByEmailIgnoreCase(String email);
}
