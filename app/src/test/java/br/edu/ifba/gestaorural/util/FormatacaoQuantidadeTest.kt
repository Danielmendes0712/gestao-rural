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

    @Test
    fun unidadeFicaNoPluralAcimaDeUm() {
        assertEquals("80 maços", FormatacaoQuantidade.formatarComUnidade(80.0, "maço"))
        assertEquals("200 maços", FormatacaoQuantidade.formatarComUnidade(200.0, "maço"))
        assertEquals("2 dúzias", FormatacaoQuantidade.formatarComUnidade(2.0, "dúzia"))
    }

    @Test
    fun unidadeFicaNoSingularDeUmAteMenosDeDois() {
        assertEquals("1 maço", FormatacaoQuantidade.formatarComUnidade(1.0, "maço"))
        assertEquals("1,5 quilo (kg)", FormatacaoQuantidade.formatarComUnidade(1.5, "quilo (kg)"))
        assertEquals("1,99 saca (60 kg)", FormatacaoQuantidade.formatarComUnidade(1.99, "saca (60 kg)"))
    }

    @Test
    fun zeroEFracaoMenorQueUmFicamNoPlural() {
        assertEquals("0 maços", FormatacaoQuantidade.formatarComUnidade(0.0, "maço"))
        assertEquals("0,5 quilos (kg)", FormatacaoQuantidade.formatarComUnidade(0.5, "quilo (kg)"))
    }

    @Test
    fun valorArredondadoParaDoisUsaPlural() {
        assertEquals("2 maços", FormatacaoQuantidade.formatarComUnidade(1.999, "maço"))
    }

    @Test
    fun valorNegativoSegueAMesmaRegra() {
        assertEquals("-1 maço", FormatacaoQuantidade.formatarComUnidade(-1.0, "maço"))
        assertEquals("-3 maços", FormatacaoQuantidade.formatarComUnidade(-3.0, "maço"))
    }

    @Test
    fun semUnidadeMostraSoONumero() {
        assertEquals("12", FormatacaoQuantidade.formatarComUnidade(12.0, null))
    }

    @Test
    fun todasAsUnidadesIniciaisTemPluralCorreto() {
        val esperado = mapOf(
            "grama" to "gramas",
            "quilo (kg)" to "quilos (kg)",
            "arroba" to "arrobas",
            "saca (60 kg)" to "sacas (60 kg)",
            "tonelada" to "toneladas",
            "unidade" to "unidades",
            "dúzia" to "dúzias",
            "cento" to "centos",
            "maço" to "maços",
        )
        esperado.forEach { (singular, plural) -> assertEquals(plural, FormatacaoQuantidade.pluralizar(singular)) }
    }

    @Test
    fun pluralMudaSoAPrimeiraPalavra() {
        assertEquals("sacos de 20 kg", FormatacaoQuantidade.pluralizar("saco de 20 kg"))
        assertEquals("caixas(20)", FormatacaoQuantidade.pluralizar("caixa(20)"))
    }

    @Test
    fun pluralSegueATerminacaoDaPalavra() {
        assertEquals("litros", FormatacaoQuantidade.pluralizar("litro"))
        assertEquals("colheres", FormatacaoQuantidade.pluralizar("colher"))
        assertEquals("bandejões", FormatacaoQuantidade.pluralizar("bandejão"))
        assertEquals("bons", FormatacaoQuantidade.pluralizar("bom"))
        assertEquals("barris", FormatacaoQuantidade.pluralizar("barril"))
        assertEquals("jornais", FormatacaoQuantidade.pluralizar("jornal"))
        assertEquals("Maços", FormatacaoQuantidade.pluralizar("Maço"))
        assertEquals("CAIXAS", FormatacaoQuantidade.pluralizar("CAIXA"))
    }

    @Test
    fun siglasEPalavrasJaNoPluralNaoMudam() {
        assertEquals("kg", FormatacaoQuantidade.pluralizar("kg"))
        assertEquals("g", FormatacaoQuantidade.pluralizar("g"))
        assertEquals("cachos", FormatacaoQuantidade.pluralizar("cachos"))
        assertEquals("un", FormatacaoQuantidade.pluralizar("un"))
    }

    @Test
    fun sufixoDoCampoConcordaComAQuantidadeDigitada() {
        assertEquals("maços", FormatacaoQuantidade.sufixoDoCampo("maço", "50"))
        assertEquals("maço", FormatacaoQuantidade.sufixoDoCampo("maço", "1"))
        assertEquals("maço", FormatacaoQuantidade.sufixoDoCampo("maço", "1,5"))
        assertEquals("maços", FormatacaoQuantidade.sufixoDoCampo("maço", "2"))
        assertEquals("quilos (kg)", FormatacaoQuantidade.sufixoDoCampo("quilo (kg)", "1.250,5"))
    }

    @Test
    fun sufixoDoCampoVazioOuInvalidoMantemONomeDaUnidade() {
        assertEquals("maço", FormatacaoQuantidade.sufixoDoCampo("maço", ""))
        assertEquals("maço", FormatacaoQuantidade.sufixoDoCampo("maço", "   "))
        assertEquals("maço", FormatacaoQuantidade.sufixoDoCampo("maço", "dois"))
    }
}
