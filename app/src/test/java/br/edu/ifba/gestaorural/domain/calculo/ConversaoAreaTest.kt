package br.edu.ifba.gestaorural.domain.calculo

import br.edu.ifba.gestaorural.domain.model.UnidadeArea
import org.junit.Assert.assertEquals
import org.junit.Test

class ConversaoAreaTest {

    private val delta = 1e-9

    @Test
    fun hectareParaMetroQuadrado() {
        assertEquals(25_000.0, ConversaoArea.paraM2(2.5, UnidadeArea.HECTARE), delta)
    }

    @Test
    fun tarefaParaMetroQuadrado() {
        assertEquals(4_356.0, ConversaoArea.paraM2(1.0, UnidadeArea.TAREFA), delta)
        assertEquals(8_712.0, ConversaoArea.paraM2(2.0, UnidadeArea.TAREFA), delta)
    }

    @Test
    fun metroQuadradoNaoMuda() {
        assertEquals(350.0, ConversaoArea.paraM2(350.0, UnidadeArea.METRO_QUADRADO), delta)
    }

    @Test
    fun metroQuadradoParaHectareETarefa() {
        assertEquals(2.5, ConversaoArea.deM2(25_000.0, UnidadeArea.HECTARE), delta)
        assertEquals(1.0, ConversaoArea.deM2(4_356.0, UnidadeArea.TAREFA), delta)
    }
}
