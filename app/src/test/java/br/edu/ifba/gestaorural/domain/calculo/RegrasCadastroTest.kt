package br.edu.ifba.gestaorural.domain.calculo

import br.edu.ifba.gestaorural.domain.model.TipoMedida
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RegrasCadastroTest {

    private val delta = 1e-9

    @Test
    fun pesoDigitadoEmKgViraFatorEmGramas() {
        // "1 saca de cacau pesa quantos kg?" → 60 kg = 60.000 g
        assertEquals(60_000.0, RegrasCadastro.fatorDaEntrada(60.0, TipoMedida.MASSA), delta)
        assertEquals(500.0, RegrasCadastro.fatorDaEntrada(0.5, TipoMedida.MASSA), delta)
    }

    @Test
    fun quantidadeDigitadaEOProprioFator() {
        // "1 caixa de mamão tem quantas unidades?" → 20
        assertEquals(20.0, RegrasCadastro.fatorDaEntrada(20.0, TipoMedida.UNIDADE), delta)
    }

    @Test
    fun fatorVoltaParaOValorDigitado() {
        assertEquals(15.0, RegrasCadastro.entradaDoFator(15_000.0, TipoMedida.MASSA), delta)
        assertEquals(12.0, RegrasCadastro.entradaDoFator(12.0, TipoMedida.UNIDADE), delta)
        val fator = RegrasCadastro.fatorDaEntrada(2.75, TipoMedida.MASSA)
        assertEquals(2.75, RegrasCadastro.entradaDoFator(fator, TipoMedida.MASSA), delta)
    }

    @Test
    fun validacoesDeFormulario() {
        assertTrue(RegrasCadastro.nomeValido("Horta"))
        assertFalse(RegrasCadastro.nomeValido("   "))
        assertTrue(RegrasCadastro.valorPositivo(0.1))
        assertFalse(RegrasCadastro.valorPositivo(0.0))
        assertFalse(RegrasCadastro.valorPositivo(null))
        assertTrue(RegrasCadastro.valorOpcionalValido(null))
        assertTrue(RegrasCadastro.valorOpcionalValido(4_356.0))
        assertFalse(RegrasCadastro.valorOpcionalValido(-1.0))
    }

    @Test
    fun tipoDeMedidaSoMudaSemColheitaOuVenda() {
        assertTrue(RegrasCadastro.podeAlterarTipoMedida(possuiColheitaOuVenda = false))
        assertFalse(RegrasCadastro.podeAlterarTipoMedida(possuiColheitaOuVenda = true))
    }

    @Test
    fun trocaDeTipoRemoveAsUnidadesProprias() {
        assertEquals(3, RegrasCadastro.unidadesARemoverNaTroca(TipoMedida.MASSA, TipoMedida.UNIDADE, 3))
        assertEquals(0, RegrasCadastro.unidadesARemoverNaTroca(TipoMedida.MASSA, TipoMedida.MASSA, 3))
    }

    @Test
    fun conversaoDeUnidadeEmUsoFicaTravada() {
        assertTrue(RegrasCadastro.podeAlterarConversao(usadaEmLancamentos = false))
        assertFalse(RegrasCadastro.podeAlterarConversao(usadaEmLancamentos = true))
    }
}
