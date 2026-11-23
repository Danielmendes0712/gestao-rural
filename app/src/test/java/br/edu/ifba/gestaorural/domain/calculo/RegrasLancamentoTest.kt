package br.edu.ifba.gestaorural.domain.calculo

import br.edu.ifba.gestaorural.domain.model.TipoMedida
import br.edu.ifba.gestaorural.domain.model.UnidadeIncompativelException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class RegrasLancamentoTest {

    @Test
    fun quantidadeEValorPrecisamSerPositivos() {
        assertTrue(RegrasLancamento.quantidadeValida(0.5))
        assertFalse(RegrasLancamento.quantidadeValida(0.0))
        assertFalse(RegrasLancamento.quantidadeValida(null))
        assertTrue(RegrasLancamento.valorValido(1))
        assertFalse(RegrasLancamento.valorValido(0))
        assertFalse(RegrasLancamento.valorValido(null))
    }

    @Test
    fun unidadeGeralOuPropriaDoMesmoTipoServe() {
        val alface = 1L
        assertTrue(RegrasLancamento.unidadeServeParaCultura(alface, TipoMedida.UNIDADE, null, TipoMedida.UNIDADE))
        assertTrue(RegrasLancamento.unidadeServeParaCultura(alface, TipoMedida.UNIDADE, alface, TipoMedida.UNIDADE))
    }

    @Test
    fun unidadeDeOutraCulturaOuOutroTipoNaoServe() {
        assertFalse(RegrasLancamento.unidadeServeParaCultura(1L, TipoMedida.UNIDADE, 2L, TipoMedida.UNIDADE))
        assertFalse(RegrasLancamento.unidadeServeParaCultura(1L, TipoMedida.MASSA, null, TipoMedida.UNIDADE))
    }

    @Test
    fun quantidadeBaseConverteParaGramasOuUnidades() {
        // 2 arrobas de mandioca = 30.000 g; 3 dúzias de ovos = 36 unidades
        assertEquals(30_000.0, RegrasLancamento.quantidadeBase(2.0, 15_000.0, TipoMedida.MASSA, TipoMedida.MASSA), 1e-9)
        assertEquals(36.0, RegrasLancamento.quantidadeBase(3.0, 12.0, TipoMedida.UNIDADE, TipoMedida.UNIDADE), 1e-9)
    }

    @Test
    fun quantidadeBaseRejeitaTipoIncompativelEQuantidadeZero() {
        assertThrows(UnidadeIncompativelException::class.java) {
            RegrasLancamento.quantidadeBase(1.0, 12.0, TipoMedida.MASSA, TipoMedida.UNIDADE)
        }
        assertThrows(IllegalArgumentException::class.java) {
            RegrasLancamento.quantidadeBase(0.0, 1.0, TipoMedida.UNIDADE, TipoMedida.UNIDADE)
        }
    }
}
