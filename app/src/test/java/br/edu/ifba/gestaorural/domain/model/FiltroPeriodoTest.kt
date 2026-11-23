package br.edu.ifba.gestaorural.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class FiltroPeriodoTest {

    private val hoje = LocalDate.of(2026, 11, 23)
    private fun data(a: Int, m: Int, d: Int) = LocalDate.of(a, m, d)

    @Test
    fun mesAtualEMesAnterior() {
        assertEquals(Periodo(data(2026, 11, 1), data(2026, 11, 30)), FiltroPeriodo.MES_ATUAL.periodo(hoje))
        assertEquals(Periodo(data(2026, 10, 1), data(2026, 10, 31)), FiltroPeriodo.MES_ANTERIOR.periodo(hoje))
    }

    @Test
    fun mesAnteriorEmJaneiroVoltaParaDezembro() {
        assertEquals(Periodo(data(2026, 12, 1), data(2026, 12, 31)), FiltroPeriodo.MES_ANTERIOR.periodo(data(2027, 1, 10)))
    }

    @Test
    fun ultimos3MesesIncluiOMesAtualEOsDoisAnteriores() {
        assertEquals(Periodo(data(2026, 9, 1), data(2026, 11, 30)), FiltroPeriodo.ULTIMOS_3_MESES.periodo(hoje))
        // atravessando o ano
        assertEquals(Periodo(data(2026, 12, 1), data(2027, 2, 28)), FiltroPeriodo.ULTIMOS_3_MESES.periodo(data(2027, 2, 5)))
    }

    @Test
    fun anoAtualVaiDeJaneiroADezembro() {
        assertEquals(Periodo(data(2026, 1, 1), data(2026, 12, 31)), FiltroPeriodo.ANO_ATUAL.periodo(hoje))
    }

    @Test
    fun personalizadoUsaOPeriodoInformado() {
        val escolhido = Periodo(data(2026, 3, 10), data(2026, 5, 20))
        assertEquals(escolhido, FiltroPeriodo.PERSONALIZADO.periodo(hoje, escolhido))
        assertEquals(FiltroPeriodo.MES_ATUAL.periodo(hoje), FiltroPeriodo.PERSONALIZADO.periodo(hoje, null))
    }
}
