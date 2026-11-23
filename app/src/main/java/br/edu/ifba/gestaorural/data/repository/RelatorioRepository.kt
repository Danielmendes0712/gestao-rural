package br.edu.ifba.gestaorural.data.repository

import br.edu.ifba.gestaorural.data.local.AppDatabase
import br.edu.ifba.gestaorural.domain.calculo.GeradorRelatorio
import br.edu.ifba.gestaorural.domain.model.CulturaParaRelatorio
import br.edu.ifba.gestaorural.domain.model.Periodo
import br.edu.ifba.gestaorural.domain.model.RegistroColheita
import br.edu.ifba.gestaorural.domain.model.RegistroGasto
import br.edu.ifba.gestaorural.domain.model.RegistroVenda
import br.edu.ifba.gestaorural.domain.model.Relatorio
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/** Reúne os dados do período e gera os relatórios (seção 8.6). */
class RelatorioRepository(banco: AppDatabase) {

    private val culturaDao = banco.culturaDao()
    private val unidadeDao = banco.unidadeMedidaDao()
    private val areaDao = banco.areaDao()
    private val colheitaDao = banco.colheitaDao()
    private val vendaDao = banco.vendaDao()
    private val gastoDao = banco.gastoDao()

    fun observar(propriedadeId: Long, periodo: Periodo): Flow<Relatorio> {
        val culturas = combine(
            culturaDao.observarTodas(propriedadeId),
            unidadeDao.observarTodas(),
            areaDao.observarDaPropriedade(propriedadeId),
        ) { lista, unidades, areas ->
            val unidadesPorId = unidades.associateBy { it.id }
            val areasPorId = areas.associateBy { it.id }
            lista.sortedBy { it.nome.lowercase() }.mapNotNull { c ->
                val unidade = unidadesPorId[c.unidadePadraoId] ?: return@mapNotNull null
                val area = c.areaId?.let(areasPorId::get)
                CulturaParaRelatorio(
                    id = c.id,
                    nome = c.nome,
                    ativa = c.ativa,
                    unidadePadraoNome = unidade.nome,
                    fatorUnidadePadrao = unidade.fatorParaBase,
                    areaNome = area?.nome,
                    areaM2 = area?.tamanhoM2,
                )
            }
        }
        return combine(
            culturas,
            colheitaDao.observarPorPeriodo(periodo.inicio, periodo.fim),
            vendaDao.observarPorPeriodo(periodo.inicio, periodo.fim),
            gastoDao.observarPorPeriodo(periodo.inicio, periodo.fim),
        ) { listaCulturas, colheitas, vendas, gastos ->
            GeradorRelatorio.gerar(
                culturas = listaCulturas,
                colheitas = colheitas.map { RegistroColheita(it.culturaId, it.data, it.quantidadeBase) },
                vendas = vendas.map { RegistroVenda(it.culturaId, it.data, it.quantidadeBase, it.valorTotalCentavos) },
                gastos = gastos.map { RegistroGasto(it.culturaId, it.data, it.categoria, it.valorCentavos) },
                periodo = periodo,
            )
        }
    }
}
