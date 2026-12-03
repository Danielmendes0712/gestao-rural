package br.edu.ifba.gestaorural.domain.calculo

import br.edu.ifba.gestaorural.domain.model.CategoriaGasto
import br.edu.ifba.gestaorural.domain.model.Periodo
import br.edu.ifba.gestaorural.domain.model.Produtividade
import br.edu.ifba.gestaorural.domain.model.RegistroColheita
import br.edu.ifba.gestaorural.domain.model.RegistroGasto
import br.edu.ifba.gestaorural.domain.model.RegistroVenda
import br.edu.ifba.gestaorural.domain.model.ResumoFinanceiro
import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * Indicadores de produção e financeiros (regras 4 a 11 e 14 da especificação).
 * Valores em dinheiro são sempre centavos (Long).
 */
object Indicadores {

    /** Regra 4: soma de quantidadeBase das colheitas da cultura no período (inclusive). */
    fun producaoNoPeriodo(
        colheitas: List<RegistroColheita>,
        culturaId: Long,
        periodo: Periodo,
    ): Double = colheitas
        .filter { it.culturaId == culturaId && periodo.contem(it.data) }
        .sumOf { it.quantidadeBase }

    /**
     * Regra 5: produtividade na unidade padrão da cultura, por hectare e por tarefa.
     * Retorna nulo quando a área não foi informada.
     *
     * @param producaoBase produção na unidade base (grama ou unidade)
     * @param fatorUnidadePadrao fator da unidade padrão da cultura
     */
    fun produtividade(
        producaoBase: Double,
        areaM2: Double?,
        fatorUnidadePadrao: Double,
    ): Produtividade? {
        if (areaM2 == null || areaM2 <= 0.0) return null
        val porM2 = ConversaoQuantidade.daBase(producaoBase, fatorUnidadePadrao) / areaM2
        return Produtividade(
            porHectare = porM2 * ConversaoArea.M2_POR_HECTARE,
            porTarefa = porM2 * ConversaoArea.M2_POR_TAREFA,
        )
    }

    /** Regra 6: receita de uma cultura no período. */
    fun receitaDaCultura(vendas: List<RegistroVenda>, culturaId: Long, periodo: Periodo): Long =
        vendas
            .filter { it.culturaId == culturaId && periodo.contem(it.data) }
            .sumOf { it.valorTotalCentavos }

    /** Regra 6: receita de todas as culturas no período. */
    fun receitaTotal(vendas: List<RegistroVenda>, periodo: Periodo): Long =
        vendas.filter { periodo.contem(it.data) }.sumOf { it.valorTotalCentavos }

    /** Quantidade vendida (unidade base) de uma cultura no período. */
    fun quantidadeVendida(vendas: List<RegistroVenda>, culturaId: Long, periodo: Periodo): Double =
        vendas
            .filter { it.culturaId == culturaId && periodo.contem(it.data) }
            .sumOf { it.quantidadeBase }

    /** Regra 7: gastos com a cultura informada no período. */
    fun gastosDiretosDaCultura(gastos: List<RegistroGasto>, culturaId: Long, periodo: Periodo): Long =
        gastos
            .filter { it.culturaId == culturaId && periodo.contem(it.data) }
            .sumOf { it.valorCentavos }

    /** Soma dos gastos diretos de todas as culturas no período. */
    fun gastosDiretosTotais(gastos: List<RegistroGasto>, periodo: Periodo): Long =
        gastos
            .filter { it.culturaId != null && periodo.contem(it.data) }
            .sumOf { it.valorCentavos }

    /** Regra 8: gastos sem cultura (gerais) no período. */
    fun gastosGerais(gastos: List<RegistroGasto>, periodo: Periodo): Long =
        gastos
            .filter { it.culturaId == null && periodo.contem(it.data) }
            .sumOf { it.valorCentavos }

    /** Soma dos gastos do período por categoria; só as categorias com gasto, na ordem do enum. */
    fun gastosPorCategoria(gastos: List<RegistroGasto>, periodo: Periodo): Map<CategoriaGasto, Long> {
        val somas = gastos.filter { periodo.contem(it.data) }
            .groupBy { it.categoria }
            .mapValues { (_, lista) -> lista.sumOf { it.valorCentavos } }
        return CategoriaGasto.entries.filter { (somas[it] ?: 0) > 0 }.associateWith { somas.getValue(it) }
    }

    /** Regra 9: receita da cultura − gastos diretos da cultura. */
    fun resultadoCultura(receitaCentavos: Long, gastosDiretosCentavos: Long): Long =
        receitaCentavos - gastosDiretosCentavos

    /** Regra 10: receita total − (gastos diretos + gastos gerais). */
    fun resultadoPropriedade(
        receitaTotalCentavos: Long,
        gastosDiretosCentavos: Long,
        gastosGeraisCentavos: Long,
    ): Long = receitaTotalCentavos - (gastosDiretosCentavos + gastosGeraisCentavos)

    /**
     * Regra 11: preço médio em centavos por unidade padrão da cultura,
     * arredondado para o centavo mais próximo. Nulo quando não houve venda.
     */
    fun precoMedioCentavos(
        receitaCentavos: Long,
        quantidadeVendidaBase: Double,
        fatorUnidadePadrao: Double,
    ): Long? {
        if (quantidadeVendidaBase <= 0.0) return null
        ConversaoQuantidade.validarFator(fatorUnidadePadrao)
        val quantidadeNaUnidadePadrao = BigDecimal.valueOf(quantidadeVendidaBase)
            .divide(BigDecimal.valueOf(fatorUnidadePadrao), MathContext.DECIMAL64)
        return BigDecimal.valueOf(receitaCentavos)
            .divide(quantidadeNaUnidadePadrao, 0, RoundingMode.HALF_UP)
            .longValueExact()
    }

    /** Resumo da propriedade no período: recebido, total gasto (diretos + gerais) e resultado (regra 10). */
    fun resumoDoPeriodo(
        vendas: List<RegistroVenda>,
        gastos: List<RegistroGasto>,
        periodo: Periodo,
    ): ResumoFinanceiro {
        val recebido = receitaTotal(vendas, periodo)
        val diretos = gastosDiretosTotais(gastos, periodo)
        val gerais = gastosGerais(gastos, periodo)
        return ResumoFinanceiro(
            recebidoCentavos = recebido,
            gastoCentavos = diretos + gerais,
            resultadoCentavos = resultadoPropriedade(recebido, diretos, gerais),
        )
    }

    const val DIAS_AVISO_MANUTENCAO = 7L

    /** Dias até a manutenção: 0 = hoje, positivo = futura, negativo = atrasada. */
    fun diasParaManutencao(proximaManutencao: LocalDate, hoje: LocalDate): Long =
        ChronoUnit.DAYS.between(hoje, proximaManutencao)

    /** Regra 14: manutenção marcada para até hoje + 7 dias (inclui as atrasadas). */
    fun manutencaoProxima(proximaManutencao: LocalDate?, hoje: LocalDate): Boolean =
        proximaManutencao != null &&
            !proximaManutencao.isAfter(hoje.plusDays(DIAS_AVISO_MANUTENCAO))

    /** Verdadeiro se alguma data já passou; a de hoje ainda não conta como atrasada. */
    fun algumaManutencaoAtrasada(datas: List<LocalDate?>, hoje: LocalDate): Boolean =
        datas.any { it != null && it.isBefore(hoje) }
}
