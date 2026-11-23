package br.edu.ifba.gestaorural.domain.calculo

import br.edu.ifba.gestaorural.domain.model.CulturaParaRelatorio
import br.edu.ifba.gestaorural.domain.model.Periodo
import br.edu.ifba.gestaorural.domain.model.RegistroColheita
import br.edu.ifba.gestaorural.domain.model.RegistroGasto
import br.edu.ifba.gestaorural.domain.model.RegistroVenda
import br.edu.ifba.gestaorural.domain.model.Relatorio
import br.edu.ifba.gestaorural.domain.model.RelatorioCultura
import br.edu.ifba.gestaorural.domain.model.RelatorioPropriedade

/** Monta os relatórios da seção 8.6 a partir das regras de [Indicadores]. */
object GeradorRelatorio {

    /**
     * Entram as culturas ativas e as inativas que tiveram colheita, venda ou gasto no período,
     * na ordem recebida.
     */
    fun gerar(
        culturas: List<CulturaParaRelatorio>,
        colheitas: List<RegistroColheita>,
        vendas: List<RegistroVenda>,
        gastos: List<RegistroGasto>,
        periodo: Periodo,
    ): Relatorio {
        val comMovimento = buildSet {
            colheitas.filter { periodo.contem(it.data) }.forEach { add(it.culturaId) }
            vendas.filter { periodo.contem(it.data) }.forEach { add(it.culturaId) }
            gastos.filter { periodo.contem(it.data) }.forEach { g -> g.culturaId?.let { add(it) } }
        }
        val relatoriosCulturas = culturas
            .filter { it.ativa || it.id in comMovimento }
            .map { relatorioDaCultura(it, colheitas, vendas, gastos, periodo) }
        return Relatorio(periodo, relatorioDaPropriedade(vendas, gastos, periodo), relatoriosCulturas)
    }

    fun relatorioDaCultura(
        cultura: CulturaParaRelatorio,
        colheitas: List<RegistroColheita>,
        vendas: List<RegistroVenda>,
        gastos: List<RegistroGasto>,
        periodo: Periodo,
    ): RelatorioCultura {
        val fator = cultura.fatorUnidadePadrao
        val producaoBase = Indicadores.producaoNoPeriodo(colheitas, cultura.id, periodo)
        val receita = Indicadores.receitaDaCultura(vendas, cultura.id, periodo)
        val diretos = Indicadores.gastosDiretosDaCultura(gastos, cultura.id, periodo)
        val vendidoBase = Indicadores.quantidadeVendida(vendas, cultura.id, periodo)
        return RelatorioCultura(
            culturaId = cultura.id,
            nome = cultura.nome,
            ativa = cultura.ativa,
            unidadePadraoNome = cultura.unidadePadraoNome,
            areaNome = cultura.areaNome,
            producao = ConversaoQuantidade.daBase(producaoBase, fator),
            produtividade = Indicadores.produtividade(producaoBase, cultura.areaM2, fator),
            receitaCentavos = receita,
            gastosDiretosCentavos = diretos,
            resultadoCentavos = Indicadores.resultadoCultura(receita, diretos),
            quantidadeVendida = ConversaoQuantidade.daBase(vendidoBase, fator),
            precoMedioCentavos = Indicadores.precoMedioCentavos(receita, vendidoBase, fator),
        )
    }

    fun relatorioDaPropriedade(
        vendas: List<RegistroVenda>,
        gastos: List<RegistroGasto>,
        periodo: Periodo,
    ): RelatorioPropriedade {
        val receita = Indicadores.receitaTotal(vendas, periodo)
        val diretos = Indicadores.gastosDiretosTotais(gastos, periodo)
        val gerais = Indicadores.gastosGerais(gastos, periodo)
        return RelatorioPropriedade(
            receitaCentavos = receita,
            gastosPorCategoria = Indicadores.gastosPorCategoria(gastos, periodo),
            gastosDiretosCentavos = diretos,
            gastosGeraisCentavos = gerais,
            gastoTotalCentavos = diretos + gerais,
            resultadoCentavos = Indicadores.resultadoPropriedade(receita, diretos, gerais),
        )
    }
}
