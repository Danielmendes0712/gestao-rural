package br.edu.ifba.gestaorural.domain.calculo

import br.edu.ifba.gestaorural.domain.model.CategoriaGasto
import br.edu.ifba.gestaorural.domain.model.CulturaParaRelatorio
import br.edu.ifba.gestaorural.domain.model.Periodo
import br.edu.ifba.gestaorural.domain.model.RegistroColheita
import br.edu.ifba.gestaorural.domain.model.RegistroGasto
import br.edu.ifba.gestaorural.domain.model.RegistroVenda
import br.edu.ifba.gestaorural.domain.model.UnidadeArea
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class GeradorRelatorioTest {

    private val novembro = Periodo.mesDe(LocalDate.of(2026, 11, 1))
    private fun dia(d: Int, mes: Int = 11) = LocalDate.of(2026, mes, d)

    private val alface = CulturaParaRelatorio(
        id = 1, nome = "Alface", ativa = true, unidadePadraoNome = "maço", fatorUnidadePadrao = 1.0,
        areaNome = "Horta", areaM2 = ConversaoArea.paraM2(1.0, UnidadeArea.TAREFA),
    )

    /** Cenário 10.1: todos os valores esperados da especificação. */
    @Test
    fun cenarioDeExemploDaEspecificacao() {
        val relatorio = GeradorRelatorio.gerar(
            culturas = listOf(alface),
            colheitas = listOf(RegistroColheita(1, dia(5), 120.0), RegistroColheita(1, dia(19), 80.0)),
            vendas = listOf(RegistroVenda(1, dia(20), 150.0, 30_000)),
            gastos = listOf(
                RegistroGasto(1, dia(2), CategoriaGasto.INSUMOS, 6_000),
                RegistroGasto(null, dia(10), CategoriaGasto.ENERGIA, 9_000),
            ),
            periodo = novembro,
        )
        val cultura = relatorio.culturas.single()
        assertEquals(200.0, cultura.producao, 1e-9)
        assertEquals(200.0, cultura.produtividade!!.porTarefa, 1e-9)
        assertEquals(459.1, cultura.produtividade!!.porHectare, 0.05)
        assertEquals(30_000L, cultura.receitaCentavos)
        assertEquals(6_000L, cultura.gastosDiretosCentavos)
        assertEquals(24_000L, cultura.resultadoCentavos)
        assertEquals(200L, cultura.precoMedioCentavos)

        val propriedade = relatorio.propriedade
        assertEquals(30_000L, propriedade.receitaCentavos)
        assertEquals(9_000L, propriedade.gastosGeraisCentavos)
        assertEquals(15_000L, propriedade.gastoTotalCentavos)
        assertEquals(15_000L, propriedade.resultadoCentavos)
        assertEquals(mapOf(CategoriaGasto.INSUMOS to 6_000L, CategoriaGasto.ENERGIA to 9_000L), propriedade.gastosPorCategoria)
    }

    @Test
    fun produtividadeNulaSemAreaEPrecoNuloSemVendas() {
        val semArea = alface.copy(areaNome = null, areaM2 = null)
        val r = GeradorRelatorio.relatorioDaCultura(
            semArea, listOf(RegistroColheita(1, dia(5), 50.0)), emptyList(), emptyList(), novembro,
        )
        assertEquals(50.0, r.producao, 1e-9)
        assertNull(r.produtividade)
        assertNull(r.precoMedioCentavos)
        assertEquals(0L, r.resultadoCentavos)
    }

    @Test
    fun producaoEPrecoMedioNaUnidadePadraoDeMassa() {
        // Mandioca em kg: 2 arrobas colhidas (30 kg) e 30 kg vendidos por R$ 75,00 → R$ 2,50/kg
        val mandioca = CulturaParaRelatorio(2, "Mandioca", true, "quilo (kg)", 1_000.0)
        val r = GeradorRelatorio.relatorioDaCultura(
            mandioca,
            listOf(RegistroColheita(2, dia(3), 30_000.0)),
            listOf(RegistroVenda(2, dia(4), 30_000.0, 7_500)),
            emptyList(),
            novembro,
        )
        assertEquals(30.0, r.producao, 1e-9)
        assertEquals(30.0, r.quantidadeVendida, 1e-9)
        assertEquals(250L, r.precoMedioCentavos)
    }

    @Test
    fun inativaSoEntraComMovimentoNoPeriodo() {
        val inativaSemMovimento = CulturaParaRelatorio(3, "Milho", false, "quilo (kg)", 1_000.0)
        val inativaComGasto = CulturaParaRelatorio(4, "Feijão", false, "quilo (kg)", 1_000.0)
        val relatorio = GeradorRelatorio.gerar(
            culturas = listOf(alface, inativaSemMovimento, inativaComGasto),
            colheitas = emptyList(),
            vendas = emptyList(),
            gastos = listOf(RegistroGasto(4, dia(8), CategoriaGasto.INSUMOS, 1_000)),
            periodo = novembro,
        )
        assertEquals(listOf("Alface", "Feijão"), relatorio.culturas.map { it.nome })
    }

    @Test
    fun gastosPorCategoriaSomaEIgnoraForaDoPeriodo() {
        val gastos = listOf(
            RegistroGasto(null, dia(1), CategoriaGasto.ENERGIA, 9_000),
            RegistroGasto(1, dia(2), CategoriaGasto.ENERGIA, 1_000),
            RegistroGasto(null, dia(3), CategoriaGasto.AGUA, 2_500),
            RegistroGasto(null, dia(1, 12), CategoriaGasto.COMBUSTIVEL, 99_000),
        )
        assertEquals(
            mapOf(CategoriaGasto.AGUA to 2_500L, CategoriaGasto.ENERGIA to 10_000L),
            Indicadores.gastosPorCategoria(gastos, novembro),
        )
        assertEquals(listOf(CategoriaGasto.AGUA, CategoriaGasto.ENERGIA), Indicadores.gastosPorCategoria(gastos, novembro).keys.toList())
    }
}
