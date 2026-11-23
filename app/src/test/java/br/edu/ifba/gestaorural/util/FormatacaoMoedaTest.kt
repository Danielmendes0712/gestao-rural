package br.edu.ifba.gestaorural.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FormatacaoMoedaTest {

    @Test
    fun leValorComVirgula() {
        assertEquals(1250L, FormatacaoMoeda.lerCentavos("12,50"))
        assertEquals(1250L, FormatacaoMoeda.lerCentavos("12,5"))
        assertEquals(1200L, FormatacaoMoeda.lerCentavos("12"))
        assertEquals(125050L, FormatacaoMoeda.lerCentavos("1.250,50"))
        assertEquals(125050L, FormatacaoMoeda.lerCentavos("R$ 1.250,50"))
        assertEquals(1250L, FormatacaoMoeda.lerCentavos("12.50"))
        assertEquals(30000L, FormatacaoMoeda.lerCentavos(" 300,00 "))
    }

    @Test
    fun rejeitaValorInvalido() {
        assertNull(FormatacaoMoeda.lerCentavos(""))
        assertNull(FormatacaoMoeda.lerCentavos("abc"))
        assertNull(FormatacaoMoeda.lerCentavos("12,555"))
        assertNull(FormatacaoMoeda.lerCentavos("-5,00"))
        assertNull(FormatacaoMoeda.lerCentavos("1,2,3"))
    }

    @Test
    fun formataNoPadraoBrasileiro() {
        assertEquals("R$ 1.250,00", FormatacaoMoeda.formatarCentavos(125000))
        assertEquals("R$ 0,05", FormatacaoMoeda.formatarCentavos(5))
        assertEquals("R$ 1.234.567,89", FormatacaoMoeda.formatarCentavos(123456789))
        assertEquals("-R$ 90,00", FormatacaoMoeda.formatarCentavos(-9000))
    }

    @Test
    fun formataParaCampoSemSimboloEReleComoOMesmoValor() {
        assertEquals("300,00", FormatacaoMoeda.formatarParaCampo(30000))
        assertEquals("1.250,50", FormatacaoMoeda.formatarParaCampo(125050))
        assertEquals(125050L, FormatacaoMoeda.lerCentavos(FormatacaoMoeda.formatarParaCampo(125050)))
    }
}
