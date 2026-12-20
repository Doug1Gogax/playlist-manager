package com.playlist.playlist.manager.service;

import com.playlist.playlist.manager.dto.MusicDTO;
import com.playlist.playlist.manager.dto.PlaylistRequestDTO;
import com.playlist.playlist.manager.dto.PlaylistResponseDTO;
import com.playlist.playlist.manager.entity.Playlist;
import com.playlist.playlist.manager.entity.Usuario;
import com.playlist.playlist.manager.repository.PlaylistRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PlaylistServiceTest {

        @Mock
        private PlaylistRepository repository;

        @Mock
        private UsuarioService usuarioService;

        @InjectMocks
        private PlaylistService service;

        private Usuario usuario;
        private Playlist playlist;

        private static final String EMAIL = "usuario@example.com";

        @BeforeEach
        void configurar() {

                usuario = new Usuario();
                usuario.setId(1L);
                usuario.setNome("Usuario Teste");
                usuario.setEmail(EMAIL);
                usuario.setAtivo(true);

                playlist = new Playlist(
                                "Rock",
                                "Playlist de rock");

                playlist.setId(1L);
                playlist.setUsuario(usuario);

                when(usuarioService.buscarEntidadePorEmail(EMAIL))
                                .thenReturn(usuario);
        }

        @Test
        @DisplayName("Deve criar uma playlist com sucesso")
        void deveCriarPlaylist() {

                MusicDTO musica = new MusicDTO(
                                "Numb",
                                "Linkin Park",
                                "Meteora",
                                "2003",
                                "Rock");

                PlaylistRequestDTO dto = new PlaylistRequestDTO(
                                "Rock",
                                "Playlist de rock",
                                List.of(musica));

                when(repository.existsByNomeNormalizadoAndUsuario_Id(
                                "rock", 1L)).thenReturn(false);

                when(repository.save(any(Playlist.class)))
                                .thenAnswer(invocacao -> {

                                        Playlist entidade = invocacao.getArgument(0);
                                        entidade.setId(1L);

                                        return entidade;
                                });

                PlaylistResponseDTO resultado = service.criar(dto, EMAIL);

                assertNotNull(resultado);
                assertEquals(1L, resultado.id());
                assertEquals("Rock", resultado.nome());
                assertEquals("Playlist de rock", resultado.descricao());
                assertEquals(List.of(musica), resultado.musicas());

                verify(repository).save(argThat(entidade -> entidade.getUsuario().equals(usuario)
                                && entidade.getNomeNormalizado().equals("rock")));
        }

        @Test
        @DisplayName("Não deve permitir playlists duplicadas")
        void naoDeveCriarPlaylistDuplicada() {

                PlaylistRequestDTO dto = new PlaylistRequestDTO(
                                "ROCK",
                                "Playlist duplicada",
                                List.of());

                when(repository.existsByNomeNormalizadoAndUsuario_Id(
                                "rock", 1L)).thenReturn(true);

                IllegalArgumentException erro = assertThrows(
                                IllegalArgumentException.class,
                                () -> service.criar(dto, EMAIL));

                assertEquals(
                                "Já existe uma playlist com esse nome",
                                erro.getMessage());

                verify(repository, never()).save(any(Playlist.class));
        }

        @Test
        @DisplayName("Não deve criar playlist com nome vazio")
        void naoDeveCriarPlaylistComNomeVazio() {

                PlaylistRequestDTO dto = new PlaylistRequestDTO(
                                "   ",
                                "Descrição",
                                List.of());

                ResponseStatusException erro = assertThrows(
                                ResponseStatusException.class,
                                () -> service.criar(dto, EMAIL));

                assertEquals(
                                HttpStatus.BAD_REQUEST,
                                erro.getStatusCode());

                verifyNoInteractions(repository);
        }

        @Test
        @DisplayName("Não deve criar playlist com nome nulo")
        void naoDeveCriarPlaylistComNomeNulo() {

                PlaylistRequestDTO dto = new PlaylistRequestDTO(
                                null,
                                "Descrição",
                                List.of());

                ResponseStatusException erro = assertThrows(
                                ResponseStatusException.class,
                                () -> service.criar(dto, EMAIL));

                assertEquals(
                                HttpStatus.BAD_REQUEST,
                                erro.getStatusCode());

                verifyNoInteractions(repository);
        }

        @Test
        @DisplayName("Deve listar playlists do usuário")
        void deveListarPlaylists() {

                when(repository.findAllByUsuario_Id(1L))
                                .thenReturn(List.of(playlist));

                List<PlaylistResponseDTO> resultado = service.listarTodas(EMAIL);

                assertEquals(1, resultado.size());
                assertEquals("Rock", resultado.getFirst().nome());

                verify(repository).findAllByUsuario_Id(1L);
        }

        @Test
        @DisplayName("Deve retornar lista vazia")
        void deveRetornarListaVazia() {

                when(repository.findAllByUsuario_Id(1L))
                                .thenReturn(List.of());

                List<PlaylistResponseDTO> resultado = service.listarTodas(EMAIL);

                assertTrue(resultado.isEmpty());
        }

        @Test
        @DisplayName("Deve buscar playlist pelo ID")
        void deveBuscarPlaylistPorId() {

                when(repository.findByIdAndUsuario_Id(1L, 1L))
                                .thenReturn(Optional.of(playlist));

                PlaylistResponseDTO resultado = service.buscarPorId(1L, EMAIL);

                assertEquals(1L, resultado.id());
                assertEquals("Rock", resultado.nome());
        }

        @Test
        @DisplayName("Deve buscar playlist pelo nome normalizado")
        void deveBuscarPlaylistPorNome() {

                when(repository.findByNomeNormalizadoAndUsuario_Id(
                                "rock", 1L)).thenReturn(Optional.of(playlist));

                PlaylistResponseDTO resultado = service.buscarPorNome(" ROCK ", EMAIL);

                assertEquals("Rock", resultado.nome());

                verify(repository)
                                .findByNomeNormalizadoAndUsuario_Id("rock", 1L);
        }

        @Test
        @DisplayName("Deve lançar exceção para playlist inexistente")
        void deveRejeitarPlaylistInexistente() {

                when(repository.findByNomeNormalizadoAndUsuario_Id(
                                "jazz", 1L)).thenReturn(Optional.empty());

                assertThrows(
                                NoSuchElementException.class,
                                () -> service.buscarPorNome("Jazz", EMAIL));
        }

        @Test
        @DisplayName("Deve atualizar uma playlist")
        void deveAtualizarPlaylist() {

                PlaylistRequestDTO dto = new PlaylistRequestDTO(
                                "Jazz",
                                "Nova descrição",
                                List.of());

                when(repository.findByIdAndUsuario_Id(1L, 1L))
                                .thenReturn(Optional.of(playlist));

                when(repository.existsByNomeNormalizadoAndUsuario_IdAndIdNot(
                                "jazz", 1L, 1L)).thenReturn(false);

                when(repository.save(any(Playlist.class)))
                                .thenAnswer(invocacao -> invocacao.getArgument(0));

                PlaylistResponseDTO resultado = service.atualizar(1L, dto, EMAIL);

                assertEquals("Jazz", resultado.nome());
                assertEquals("Nova descrição", resultado.descricao());

                verify(repository).save(playlist);
        }

        @Test
        @DisplayName("Deve excluir playlist pelo ID")
        void deveExcluirPlaylistPorId() {

                when(repository.findByIdAndUsuario_Id(1L, 1L))
                                .thenReturn(Optional.of(playlist));

                service.excluir(1L, EMAIL);

                verify(repository).delete(playlist);
        }

        @Test
        @DisplayName("Deve excluir playlist pelo nome")
        void deveExcluirPlaylistPorNome() {

                when(repository.findByNomeNormalizadoAndUsuario_Id(
                                "rock", 1L)).thenReturn(Optional.of(playlist));

                service.excluirPorNome("Rock", EMAIL);

                verify(repository).delete(playlist);
        }

        @Test
        @DisplayName("Não deve excluir playlist inexistente")
        void naoDeveExcluirPlaylistInexistente() {

                when(repository.findByNomeNormalizadoAndUsuario_Id(
                                "jazz", 1L)).thenReturn(Optional.empty());

                assertThrows(
                                NoSuchElementException.class,
                                () -> service.excluirPorNome("Jazz", EMAIL));

                verify(repository, never()).delete(any(Playlist.class));
        }

        @Test
        @DisplayName("Não deve permitir operações de usuário inativo")
        void naoDevePermitirUsuarioInativo() {

                usuario.setAtivo(false);

                ResponseStatusException erro = assertThrows(
                                ResponseStatusException.class,
                                () -> service.listarTodas(EMAIL));

                assertEquals(
                                HttpStatus.FORBIDDEN,
                                erro.getStatusCode());

                verifyNoInteractions(repository);
        }

        @Test
        @DisplayName("Deve atualizar uma playlist pelo nome")
        void deveAtualizarPlaylistPorNome() {

                PlaylistRequestDTO dto = new PlaylistRequestDTO(
                                "Jazz",
                                "Nova descrição",
                                List.of());

                when(repository.findByNomeNormalizadoAndUsuario_Id(
                                "rock", 1L)).thenReturn(Optional.of(playlist));

                when(repository.findByIdAndUsuario_Id(1L, 1L))
                                .thenReturn(Optional.of(playlist));

                when(repository.existsByNomeNormalizadoAndUsuario_IdAndIdNot(
                                "jazz", 1L, 1L)).thenReturn(false);

                when(repository.save(any(Playlist.class)))
                                .thenAnswer(invocacao -> invocacao.getArgument(0));

                PlaylistResponseDTO resultado = service.atualizarPorNome("Rock", dto, EMAIL);

                assertEquals("Jazz", resultado.nome());
                assertEquals("Nova descrição", resultado.descricao());

                verify(repository).save(playlist);
        }

        @Test
        @DisplayName("Não deve atualizar playlist inexistente")
        void naoDeveAtualizarPlaylistInexistentePorNome() {

                PlaylistRequestDTO dto = new PlaylistRequestDTO(
                                "Jazz",
                                "Descrição",
                                List.of());

                when(repository.findByNomeNormalizadoAndUsuario_Id(
                                "inexistente", 1L)).thenReturn(Optional.empty());

                assertThrows(
                                NoSuchElementException.class,
                                () -> service.atualizarPorNome(
                                                "Inexistente", dto, EMAIL));

                verify(repository, never()).save(any(Playlist.class));
        }

        @Test
        @DisplayName("Não deve atualizar para um nome duplicado")
        void naoDeveAtualizarParaNomeDuplicado() {

                PlaylistRequestDTO dto = new PlaylistRequestDTO(
                                "Jazz",
                                "Descrição",
                                List.of());

                when(repository.findByNomeNormalizadoAndUsuario_Id(
                                "rock", 1L)).thenReturn(Optional.of(playlist));

                when(repository.findByIdAndUsuario_Id(1L, 1L))
                                .thenReturn(Optional.of(playlist));

                when(repository.existsByNomeNormalizadoAndUsuario_IdAndIdNot(
                                "jazz", 1L, 1L)).thenReturn(true);

                assertThrows(
                                IllegalArgumentException.class,
                                () -> service.atualizarPorNome(
                                                "Rock", dto, EMAIL));

                verify(repository, never()).save(any(Playlist.class));
        }

        @Test
        @DisplayName("Não deve atualizar playlist com nome vazio")
        void naoDeveAtualizarPlaylistComNomeVazio() {

                PlaylistRequestDTO dto = new PlaylistRequestDTO(
                                "   ",
                                "Descrição",
                                List.of());

                when(repository.findByNomeNormalizadoAndUsuario_Id(
                                "rock", 1L)).thenReturn(Optional.of(playlist));

                when(repository.findByIdAndUsuario_Id(1L, 1L))
                                .thenReturn(Optional.of(playlist));

                ResponseStatusException erro = assertThrows(
                                ResponseStatusException.class,
                                () -> service.atualizarPorNome(
                                                "Rock", dto, EMAIL));

                assertEquals(
                                HttpStatus.BAD_REQUEST,
                                erro.getStatusCode());

                verify(repository, never()).save(any(Playlist.class));
        }

}