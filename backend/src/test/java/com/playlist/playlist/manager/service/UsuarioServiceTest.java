package com.playlist.playlist.manager.service;

import com.playlist.playlist.manager.dto.CadastroUsuarioDTO;
import com.playlist.playlist.manager.dto.UsuarioResponseDTO;
import com.playlist.playlist.manager.entity.Usuario;
import com.playlist.playlist.manager.repository.UsuarioRepository;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository repository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UsuarioService service;

    @Test
    @DisplayName("Deve cadastrar usuário com sucesso")
    void deveCadastrarUsuario() {

        CadastroUsuarioDTO dto = new CadastroUsuarioDTO(
                " Usuario Teste ",
                "USUARIO@EXAMPLE.COM",
                "SenhaTeste123"
        );

        when(repository.existsByEmailIgnoreCase(
                "usuario@example.com"
        )).thenReturn(false);

        when(passwordEncoder.encode("SenhaTeste123"))
                .thenReturn("hash-simulado");

        when(repository.save(any(Usuario.class)))
                .thenAnswer(invocacao -> {

                    Usuario usuario = invocacao.getArgument(0);
                    usuario.setId(1L);

                    return usuario;
                });

        UsuarioResponseDTO resultado =
                service.cadastrar(dto);

        assertNotNull(resultado);
        assertEquals(1L, resultado.id());
        assertEquals("Usuario Teste", resultado.nome());
        assertEquals("usuario@example.com", resultado.email());
        assertTrue(resultado.ativo());

        verify(passwordEncoder).encode("SenhaTeste123");

        verify(repository).save(argThat(usuario ->
                "hash-simulado".equals(usuario.getSenha())
                        && "usuario@example.com".equals(usuario.getEmail())
        ));
    }

    @Test
    @DisplayName("Não deve cadastrar e-mail duplicado")
    void naoDeveCadastrarEmailDuplicado() {

        CadastroUsuarioDTO dto = new CadastroUsuarioDTO(
                "Usuario Teste",
                "usuario@example.com",
                "SenhaTeste123"
        );

        when(repository.existsByEmailIgnoreCase(
                "usuario@example.com"
        )).thenReturn(true);

        ResponseStatusException erro = assertThrows(
                ResponseStatusException.class,
                () -> service.cadastrar(dto)
        );

        assertEquals(
                HttpStatus.CONFLICT,
                erro.getStatusCode()
        );

        verify(repository, never()).save(any(Usuario.class));
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    @DisplayName("Não deve aceitar senha menor que oito caracteres")
    void naoDeveAceitarSenhaCurta() {

        CadastroUsuarioDTO dto = new CadastroUsuarioDTO(
                "Usuario Teste",
                "usuario@example.com",
                "123"
        );

        ResponseStatusException erro = assertThrows(
                ResponseStatusException.class,
                () -> service.cadastrar(dto)
        );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                erro.getStatusCode()
        );

        verify(repository, never()).save(any(Usuario.class));
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    @DisplayName("Não deve aceitar senha maior que 72 bytes")
    void naoDeveAceitarSenhaMuitoLonga() {

        CadastroUsuarioDTO dto = new CadastroUsuarioDTO(
                "Usuario Teste",
                "usuario@example.com",
                "á".repeat(37)
        );

        ResponseStatusException erro = assertThrows(
                ResponseStatusException.class,
                () -> service.cadastrar(dto)
        );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                erro.getStatusCode()
        );

        verify(repository, never()).save(any(Usuario.class));
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    @DisplayName("Deve buscar usuário pelo ID")
    void deveBuscarUsuarioPorId() {

        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNome("Usuario Teste");
        usuario.setEmail("usuario@example.com");
        usuario.setAtivo(true);

        when(repository.findById(1L))
                .thenReturn(Optional.of(usuario));

        UsuarioResponseDTO resultado =
                service.buscarPorId(1L);

        assertEquals(1L, resultado.id());
        assertEquals("Usuario Teste", resultado.nome());
    }

    @Test
    @DisplayName("Deve normalizar e-mail durante a busca")
    void deveNormalizarEmailNaBusca() {

        Usuario usuario = new Usuario();
        usuario.setEmail("usuario@example.com");

        when(repository.findByEmailIgnoreCase(
                "usuario@example.com"
        )).thenReturn(Optional.of(usuario));

        Usuario resultado = service.buscarEntidadePorEmail(
                " USUARIO@EXAMPLE.COM "
        );

        assertSame(usuario, resultado);

        verify(repository)
                .findByEmailIgnoreCase("usuario@example.com");
    }

    @Test
    @DisplayName("Deve lançar exceção para usuário inexistente")
    void deveRejeitarUsuarioInexistente() {

        when(repository.findById(99L))
                .thenReturn(Optional.empty());

        ResponseStatusException erro = assertThrows(
                ResponseStatusException.class,
                () -> service.buscarPorId(99L)
        );

        assertEquals(
                HttpStatus.NOT_FOUND,
                erro.getStatusCode()
        );
    }
}