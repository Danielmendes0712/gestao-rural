package br.edu.ifba.gestaorural.domain.calculo

import br.edu.ifba.gestaorural.domain.model.CategoriaGasto
import br.edu.ifba.gestaorural.domain.model.Periodo
import br.edu.ifba.gestaorural.domain.model.RegistroColheita
import br.edu.ifba.gestaorural.domain.model.RegistroGasto
import br.edu.ifba.gestaorural.domain.model.RegistroVenda
import br.edu.ifba.gestaorural.domain.model.UnidadeArea
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class IndicadoresTest {

    private val delta = 1e-6
    private val alface = 1L
    private val milho = 2L
    private val novembro = Periodo(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30))

    private fun dia(d: Int, mes: Int = 11) = LocalDate.of(2026, mes, d)

    // --- Produção no período (regra 4) ---

    @Test
    fun producaoIncluiPrimeiroEUltimoDia() {
        val colheitas = listOf(
            RegistroColheita(alface, dia(1), 10.0),       // primeiro dia: entra
            RegistroColheita(alface, dia(30), 20.0),      // último dia: entra
            RegistroColheita(alface, dia(31, 10), 100.0), // dia anterior: fora
            RegistroColheita(alface, dia(1, 12), 100.0),  // dia seguinte: fora
            RegistroColheita(milho, dia(15), 500.0),      // outra cultura: fora
        )
        assertEquals(30.0, Indicadores.producaoNoPeriodo(colheitas, alface, novembro), delta)
    }

    @Test
    fun producaoSemColheitasEZero() {
        assertEquals(0.0, Indicadores.producaoNoPeriodo(emptyList(), alface, novembro), delta)
    }

    // --- Produtividade (regra 5) ---

    @Test
    fun produtividadeComAreaInformadaEmMassa() {
        // 3.000 kg (3.000.000 g) colhidos em 1 hectare, unidade padrão kg.
        val p = Indicadores.produtividade(3_000_000.0, 10_000.0, 1_000.0)
        assertNotNull(p)
        assertEquals(3_000.0, p!!.porHectare, delta)
        assertEquals(1_306.8, p.porTarefa, delta)
    }

    @Test
    fun produtividadeSemAreaRetornaNulo() {
        assertNull(Indicadores.produtividade(1_000.0, null, 1.0))
        assertNull(Indicadores.produtividade(1_000.0, 0.0, 1.0))
    }

    // --- Receita, gastos e resultados (regras 6 a 10) ---

    private val vendas = listOf(
        RegistroVenda(alface, dia(5), 100.0, 20_000),
        RegistroVenda(milho, dia(10), 60_000.0, 15_000),
        RegistroVenda(alface, dia(1, 12), 50.0, 99_999), // fora do período
    )

    private val gastos = listOf(
        RegistroGasto(alface, dia(3), CategoriaGasto.INSUMOS, 5_000),
        RegistroGasto(milho, dia(4), CategoriaGasto.INSUMOS, 25_000),
        RegistroGasto(null, dia(20), CategoriaGasto.ENERGIA, 8_000),
        RegistroGasto(null, dia(21), CategoriaGasto.MAO_DE_OBRA, 12_000),
        RegistroGasto(null, dia(31, 10), CategoriaGasto.AGUA, 77_777), // fora do período
    )

    @Test
    fun receitaPorCulturaETotal() {
        assertEquals(20_000, Indicadores.receitaDaCultura(vendas, alface, novembro))
        assertEquals(35_000, Indicadores.receitaTotal(vendas, novembro))
    }

    @Test
    fun gastosDiretosEGerais() {
        assertEquals(5_000, Indicadores.gastosDiretosDaCultura(gastos, alface, novembro))
        assertEquals(30_000, Indicadores.gastosDiretosTotais(gastos, novembro))
        assertEquals(20_000, Indicadores.gastosGerais(gastos, novembro))
    }

    @Test
    fun resultadoDaCulturaPositivoENegativo() {
        assertEquals(15_000, Indicadores.resultadoCultura(20_000, 5_000))
        assertEquals(-10_000, Indicadores.resultadoCultura(15_000, 25_000))
    }

    @Test
    fun resultadoDaPropriedadeNegativo() {
        // 35.000 − (30.000 + 20.000) = −15.000
        val resultado = Indicadores.resultadoPropriedade(
            Indicadores.receitaTotal(vendas, novembro),
            Indicadores.gastosDiretosTotais(gastos, novembro),
            Indicadores.gastosGerais(gastos, novembro),
        )
        assertEquals(-15_000, resultado)
    }

    // --- Preço médio (regra 11) ---

    @Test
    fun precoMedioNaUnidadePadrao() {
        // 60 kg (60.000 g) vendidos por R$ 150,00 → R$ 2,50 por kg.
        assertEquals(250L, Indicadores.precoMedioCentavos(15_000, 60_000.0, 1_000.0))
        // 3 unidades por R$ 10,00 → R$ 3,33 (arredondado)
        assertEquals(333L, Indicadores.precoMedioCentavos(1_000, 3.0, 1.0))
    }

    @Test
    fun precoMedioSemVendasRetornaNulo() {
        assertNull(Indicadores.precoMedioCentavos(0, 0.0, 1.0))
    }

    // --- Manutenção (regra 14) ---

    @Test
    fun manutencaoProximaAteSeteDias() {
        val hoje = dia(23)
        assertTrue(Indicadores.manutencaoProxima(dia(30), hoje))  // hoje + 7
        assertTrue(Indicadores.manutencaoProxima(dia(10), hoje))  // atrasada
        assertFalse(Indicadores.manutencaoProxima(dia(1, 12), hoje)) // hoje + 8
        assertFalse(Indicadores.manutencaoProxima(null, hoje))
    }

    @Test
    fun diasParaManutencao() {
        val hoje = dia(23)
        assertEquals(0L, Indicadores.diasParaManutencao(dia(23), hoje))
        assertEquals(3L, Indicadores.diasParaManutencao(dia(26), hoje))
        assertEquals(-2L, Indicadores.diasParaManutencao(dia(21), hoje))
        assertEquals(8L, Indicadores.diasParaManutencao(dia(1, 12), hoje)) // atravessa o mês
    }

    @Test
    fun manutencaoMarcadaParaHojeNaoEstaAtrasada() {
        assertFalse(Indicadores.algumaManutencaoAtrasada(listOf(dia(23)), dia(23)))
    }

    @Test
    fun manutencaoDeOntemEstaAtrasada() {
        assertTrue(Indicadores.algumaManutencaoAtrasada(listOf(dia(22)), dia(23)))
    }

    @Test
    fun umaAtrasadaEntreFuturasBastaParaOAviso() {
        assertTrue(Indicadores.algumaManutencaoAtrasada(listOf(dia(26), dia(1), dia(30)), dia(23)))
    }

    @Test
    fun manutencoesFuturasOuSemDataNaoEstaoAtrasadas() {
        assertFalse(Indicadores.algumaManutencaoAtrasada(listOf(dia(26), null, dia(1, 12)), dia(23)))
    }

    @Test
    fun listaVaziaNaoTemAtraso() {
        assertFalse(Indicadores.algumaManutencaoAtrasada(emptyList(), dia(23)))
    }

    // --- Cenário de exemplo da seção 10.1 ---

    @Test
    fun cenarioDeExemploDaEspecificacao() {
        val fatorMaco = 1.0
        val areaHortaM2 = ConversaoArea.paraM2(1.0, UnidadeArea.TAREFA)

        val colheitas = listOf(
            RegistroColheita(alface, dia(5), ConversaoQuantidade.paraBase(120.0, fatorMaco)),
            RegistroColheita(alface, dia(19), ConversaoQuantidade.paraBase(80.0, fatorMaco)),
        )
        val vendas = listOf(RegistroVenda(alface, dia(20), 150.0, 30_000))
        val gastos = listOf(
            RegistroGasto(alface, dia(2), CategoriaGasto.INSUMOS, 6_000),
            RegistroGasto(null, dia(10), CategoriaGasto.ENERGIA, 9_000),
        )

        val producao = Indicadores.producaoNoPeriodo(colheitas, alface, novembro)
        assertEquals(200.0, ConversaoQuantidade.daBase(producao, fatorMaco), delta)

        val produtividade = Indicadores.produtividade(producao, areaHortaM2, fatorMaco)!!
        assertEquals(200.0, produtividade.porTarefa, delta)
        assertEquals(459.1, produtividade.porHectare, 0.05)

        val receita = Indicadores.receitaDaCultura(vendas, alface, novembro)
        assertEquals(30_000, receita)

        val diretos = Indicadores.gastosDiretosDaCultura(gastos, alface, novembro)
        assertEquals(24_000, Indicadores.resultadoCultura(receita, diretos))

        val resultadoPropriedade = Indicadores.resultadoPropriedade(
            Indicadores.receitaTotal(vendas, novembro),
            Indicadores.gastosDiretosTotais(gastos, novembro),
            Indicadores.gastosGerais(gastos, novembro),
        )
        assertEquals(15_000, resultadoPropriedade)

        val vendido = Indicadores.quantidadeVendida(vendas, alface, novembro)
        assertEquals(200L, Indicadores.precoMedioCentavos(receita, vendido, fatorMaco))
    }
}
