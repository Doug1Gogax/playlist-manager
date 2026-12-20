package com.playlist.playlist.manager.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NormalizadorTextoTest {

    @Test
    @DisplayName("Deve converter letras para minúsculas")
    void deveConverterParaMinusculas() {

        assertEquals(
                "rock",
                NormalizadorTexto.normalizar("ROCK")
        );
    }

    @Test
    @DisplayName("Deve remover acentos")
    void deveRemoverAcentos() {

        assertEquals(
                "musica classica",
                NormalizadorTexto.normalizar("Música Clássica")
        );
    }

    @Test
    @DisplayName("Deve remover espaços desnecessários")
    void deveRemoverEspacos() {

        assertEquals(
                "rock nacional",
                NormalizadorTexto.normalizar("  Rock   Nacional  ")
        );
    }

    @Test
    @DisplayName("Deve tratar texto nulo")
    void deveTratarTextoNulo() {

        assertEquals(
                "",
                NormalizadorTexto.normalizar(null)
        );
    }

    @Test
    @DisplayName("Deve tratar texto vazio")
    void deveTratarTextoVazio() {

        assertEquals(
                "",
                NormalizadorTexto.normalizar("   ")
        );
    }
}
