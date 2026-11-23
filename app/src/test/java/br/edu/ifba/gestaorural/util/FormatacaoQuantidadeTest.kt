package br.edu.ifba.gestaorural.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FormatacaoQuantidadeTest {

    @Test
    fun leQuantidadeComVirgula() {
        assertEquals(2.5, FormatacaoQuantidade.lerQuantidade("2,5")!!, 1e-9)
        assertEquals(1000.0, FormatacaoQuantidade.lerQuantidade("1.000")!!, 1e-9)
        assertEquals(120.0, FormatacaoQuantidade.lerQuantidade("120")!!, 1e-9)
        assertNull(FormatacaoQuantidade.lerQuantidade("dois"))
    }

    @Test
    fun formataSemZerosDesnecessarios() {
        assertEquals("1.234,5", FormatacaoQuantidade.formatar(1234.5))
        assertEquals("200", FormatacaoQuantidade.formatar(200.0))
        assertEquals("459,14", FormatacaoQuantidade.formatar(459.13682))
    }
}
