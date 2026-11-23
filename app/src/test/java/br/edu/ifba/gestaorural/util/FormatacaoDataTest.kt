package br.edu.ifba.gestaorural.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class FormatacaoDataTest {

    @Test
    fun formataDiaMesAno() {
        assertEquals("05/03/2026", FormatacaoData.formatar(LocalDate.of(2026, 3, 5)))
    }

    @Test
    fun leDataValidaERejeitaInvalida() {
        assertEquals(LocalDate.of(2026, 11, 23), FormatacaoData.ler("23/11/2026"))
        assertNull(FormatacaoData.ler("31/02/2026"))
        assertNull(FormatacaoData.ler("2026-11-23"))
    }

    @Test
    fun formataMesPorExtenso() {
        assertEquals("Novembro de 2026", FormatacaoData.formatarMes(LocalDate.of(2026, 11, 23)))
        assertEquals("Março de 2027", FormatacaoData.formatarMes(LocalDate.of(2027, 3, 1)))
    }
}
