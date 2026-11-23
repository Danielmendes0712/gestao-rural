package br.edu.ifba.gestaorural.domain.calculo

import br.edu.ifba.gestaorural.domain.model.TipoMedida
import br.edu.ifba.gestaorural.domain.model.UnidadeIncompativelException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class ConversaoQuantidadeTest {

    private val delta = 1e-9

    @Test
    fun quiloParaGrama() {
        assertEquals(2_500.0, ConversaoQuantidade.paraBase(2.5, 1_000.0), delta)
    }

    @Test
    fun arrobaParaQuilo() {
        assertEquals(15.0, ConversaoQuantidade.converter(1.0, 15_000.0, 1_000.0), delta)
        assertEquals(45.0, ConversaoQuantidade.converter(3.0, 15_000.0, 1_000.0), delta)
    }

    @Test
    fun duziaParaUnidades() {
        assertEquals(36.0, ConversaoQuantidade.paraBase(3.0, 12.0), delta)
    }

    @Test
    fun idaEVoltaSemPerda() {
        val casos = listOf(2.5 to 15_000.0, 7.0 to 12.0, 0.3 to 1_000.0, 1.75 to 60_000.0)
        casos.forEach { (quantidade, fator) ->
            val base = ConversaoQuantidade.paraBase(quantidade, fator)
            assertEquals(quantidade, ConversaoQuantidade.daBase(base, fator), delta)
        }
    }

    @Test
    fun unidadeDeTipoIncompativelERejeitada() {
        val erro = assertThrows(UnidadeIncompativelException::class.java) {
            ConversaoQuantidade.validarTipo(TipoMedida.MASSA, TipoMedida.UNIDADE)
        }
        assertEquals(TipoMedida.MASSA, erro.tipoCultura)
        assertEquals(TipoMedida.UNIDADE, erro.tipoUnidade)
    }

    @Test
    fun unidadeDoMesmoTipoEAceita() {
        ConversaoQuantidade.validarTipo(TipoMedida.UNIDADE, TipoMedida.UNIDADE)
        ConversaoQuantidade.validarTipo(TipoMedida.MASSA, TipoMedida.MASSA)
    }

    @Test
    fun fatorZeroOuNegativoERejeitado() {
        assertThrows(IllegalArgumentException::class.java) { ConversaoQuantidade.paraBase(1.0, 0.0) }
        assertThrows(IllegalArgumentException::class.java) { ConversaoQuantidade.daBase(1.0, -5.0) }
    }
}
