package br.edu.ifba.gestaorural.data.repository

import android.database.sqlite.SQLiteConstraintException
import br.edu.ifba.gestaorural.data.local.AppDatabase
import br.edu.ifba.gestaorural.data.local.entity.Colheita
import br.edu.ifba.gestaorural.data.local.entity.Cultura
import br.edu.ifba.gestaorural.data.local.entity.Equipamento
import br.edu.ifba.gestaorural.data.local.entity.Gasto
import br.edu.ifba.gestaorural.data.local.entity.UnidadeMedida
import br.edu.ifba.gestaorural.data.local.entity.Venda
import br.edu.ifba.gestaorural.domain.calculo.Indicadores
import br.edu.ifba.gestaorural.domain.calculo.RegrasLancamento
import br.edu.ifba.gestaorural.domain.model.CategoriaGasto
import br.edu.ifba.gestaorural.domain.model.Periodo
import br.edu.ifba.gestaorural.domain.model.RegistroGasto
import br.edu.ifba.gestaorural.domain.model.RegistroVenda
import br.edu.ifba.gestaorural.domain.model.ResumoFinanceiro
import br.edu.ifba.gestaorural.domain.model.TipoLancamento
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import java.time.LocalDate

/** Lançamento apagado, guardado para que o produtor possa desfazer a exclusão. */
sealed interface LancamentoApagado {
    data class DeColheita(val colheita: Colheita) : LancamentoApagado
    data class DeVenda(val venda: Venda) : LancamentoApagado
    data class DeGasto(val gasto: Gasto) : LancamentoApagado
}

/** Um lançamento pronto para ser exibido em listas (Início e detalhe da cultura). */
data class ItemLancamento(
    val tipo: TipoLancamento,
    val id: Long,
    val data: LocalDate,
    /** Nulo em gasto geral. */
    val culturaNome: String?,
    val quantidade: Double? = null,
    val unidadeNome: String? = null,
    val valorCentavos: Long? = null,
    val categoria: CategoriaGasto? = null,
    val descricao: String? = null,
)

/** Últimos lançamentos de uma cultura, separados por tipo. */
data class LancamentosDaCultura(
    val colheitas: List<ItemLancamento>,
    val vendas: List<ItemLancamento>,
    val gastos: List<ItemLancamento>,
)

/** Colheitas, vendas e gastos: cadastro, edição, exclusão e consultas para as telas. */
class LancamentoRepository(banco: AppDatabase) {

    private val colheitaDao = banco.colheitaDao()
    private val vendaDao = banco.vendaDao()
    private val gastoDao = banco.gastoDao()
    private val culturaDao = banco.culturaDao()
    private val unidadeDao = banco.unidadeMedidaDao()
    private val equipamentoDao = banco.equipamentoDao()

    // --- Consultas ---

    /** Recebido, gasto e resultado do período (cartões do Início). */
    fun observarResumo(periodo: Periodo): Flow<ResumoFinanceiro> = combine(
        vendaDao.observarPorPeriodo(periodo.inicio, periodo.fim),
        gastoDao.observarPorPeriodo(periodo.inicio, periodo.fim),
    ) { vendas, gastos ->
        Indicadores.resumoDoPeriodo(vendas.map(::registroVenda), gastos.map(::registroGasto), periodo)
    }

    /** Todos os lançamentos do período, do mais recente para o mais antigo. */
    fun observarLancamentos(propriedadeId: Long, periodo: Periodo): Flow<List<ItemLancamento>> = combine(
        colheitaDao.observarPorPeriodo(periodo.inicio, periodo.fim),
        vendaDao.observarPorPeriodo(periodo.inicio, periodo.fim),
        gastoDao.observarPorPeriodo(periodo.inicio, periodo.fim),
        culturaDao.observarTodas(propriedadeId),
        unidadeDao.observarTodas(),
    ) { colheitas, vendas, gastos, culturas, unidades ->
        val nomes = culturas.associate { it.id to it.nome }
        val unidadesPorId = unidades.associateBy { it.id }
        (colheitas.map { item(it, nomes, unidadesPorId) } +
            vendas.map { item(it, nomes, unidadesPorId) } +
            gastos.map { item(it, nomes) })
            .sortedWith(compareByDescending<ItemLancamento> { it.data }.thenByDescending { it.id })
    }

    /** Últimos [limite] lançamentos de cada tipo da cultura. */
    fun observarDaCultura(culturaId: Long, limite: Int = 5): Flow<LancamentosDaCultura> = combine(
        colheitaDao.observarDaCultura(culturaId),
        vendaDao.observarDaCultura(culturaId),
        gastoDao.observarDaCultura(culturaId),
        culturaDao.observarPorId(culturaId),
        unidadeDao.observarTodas(),
    ) { colheitas, vendas, gastos, cultura, unidades ->
        val nomes = cultura?.let { mapOf(it.id to it.nome) } ?: emptyMap()
        val unidadesPorId = unidades.associateBy { it.id }
        LancamentosDaCultura(
            colheitas = colheitas.take(limite).map { item(it, nomes, unidadesPorId) },
            vendas = vendas.take(limite).map { item(it, nomes, unidadesPorId) },
            gastos = gastos.take(limite).map { item(it, nomes) },
        )
    }

    suspend fun listarEquipamentos(propriedadeId: Long): List<Equipamento> =
        equipamentoDao.observarDaPropriedade(propriedadeId).first()

    suspend fun buscarColheita(id: Long): Colheita? = colheitaDao.buscarPorId(id)
    suspend fun buscarVenda(id: Long): Venda? = vendaDao.buscarPorId(id)
    suspend fun buscarGasto(id: Long): Gasto? = gastoDao.buscarPorId(id)

    // --- Gravação ---

    /** Cria ([id] = 0) ou atualiza uma colheita, recalculando a quantidade base. */
    suspend fun salvarColheita(
        id: Long,
        culturaId: Long,
        unidadeId: Long,
        data: LocalDate,
        quantidade: Double,
    ): ResultadoOperacao {
        val base = when (val conversao = converter(culturaId, unidadeId, quantidade)) {
            is Conversao.Ok -> conversao.base
            is Conversao.Erro -> return conversao.resultado
        }
        val colheita = Colheita(id, culturaId, unidadeId, data, quantidade, base)
        return gravar(id, { colheitaDao.inserir(colheita) }, { colheitaDao.atualizar(colheita) })
    }

    /** Cria ([id] = 0) ou atualiza uma venda, recalculando a quantidade base. */
    suspend fun salvarVenda(
        id: Long,
        culturaId: Long,
        unidadeId: Long,
        data: LocalDate,
        quantidade: Double,
        valorTotalCentavos: Long,
    ): ResultadoOperacao {
        if (!RegrasLancamento.valorValido(valorTotalCentavos)) return ResultadoOperacao.ValorInvalido
        val base = when (val conversao = converter(culturaId, unidadeId, quantidade)) {
            is Conversao.Ok -> conversao.base
            is Conversao.Erro -> return conversao.resultado
        }
        val venda = Venda(id, culturaId, unidadeId, data, quantidade, base, valorTotalCentavos)
        return gravar(id, { vendaDao.inserir(venda) }, { vendaDao.atualizar(venda) })
    }

    /** Cria ([id] = 0) ou atualiza um gasto. [culturaId] nulo = gasto geral. */
    suspend fun salvarGasto(
        id: Long,
        propriedadeId: Long,
        culturaId: Long?,
        equipamentoId: Long?,
        data: LocalDate,
        categoria: CategoriaGasto,
        descricao: String?,
        valorCentavos: Long,
    ): ResultadoOperacao {
        if (!RegrasLancamento.valorValido(valorCentavos)) return ResultadoOperacao.ValorInvalido
        if (culturaId != null && culturaDao.buscarPorId(culturaId) == null) return ResultadoOperacao.NaoEncontrado
        val gasto = Gasto(
            id = id,
            propriedadeId = propriedadeId,
            culturaId = culturaId,
            equipamentoId = equipamentoId,
            data = data,
            categoria = categoria,
            descricao = descricao?.trim()?.ifBlank { null },
            valorCentavos = valorCentavos,
        )
        return gravar(id, { gastoDao.inserir(gasto) }, { gastoDao.atualizar(gasto) })
    }

    suspend fun excluir(tipo: TipoLancamento, id: Long): ResultadoOperacao =
        if (excluirGuardando(tipo, id) == null) ResultadoOperacao.NaoEncontrado else ResultadoOperacao.Sucesso(id)

    /** Exclui e devolve o registro apagado, para o "Desfazer". Nulo se não existir. */
    suspend fun excluirGuardando(tipo: TipoLancamento, id: Long): LancamentoApagado? = when (tipo) {
        TipoLancamento.COLHEITA -> colheitaDao.buscarPorId(id)?.also { colheitaDao.excluir(it) }
            ?.let { LancamentoApagado.DeColheita(it) }
        TipoLancamento.VENDA -> vendaDao.buscarPorId(id)?.also { vendaDao.excluir(it) }
            ?.let { LancamentoApagado.DeVenda(it) }
        TipoLancamento.GASTO -> gastoDao.buscarPorId(id)?.also { gastoDao.excluir(it) }
            ?.let { LancamentoApagado.DeGasto(it) }
    }

    /**
     * Grava de volta um lançamento apagado, com o mesmo id.
     * Falha (EmUso) se a cultura ou o equipamento dele foi excluído nesse meio-tempo.
     */
    suspend fun restaurar(apagado: LancamentoApagado): ResultadoOperacao = try {
        val id = when (apagado) {
            is LancamentoApagado.DeColheita -> colheitaDao.inserir(apagado.colheita)
            is LancamentoApagado.DeVenda -> vendaDao.inserir(apagado.venda)
            is LancamentoApagado.DeGasto -> gastoDao.inserir(apagado.gasto)
        }
        ResultadoOperacao.Sucesso(id)
    } catch (e: SQLiteConstraintException) {
        ResultadoOperacao.EmUso
    }

    // --- Auxiliares ---

    private sealed interface Conversao {
        data class Ok(val base: Double) : Conversao
        data class Erro(val resultado: ResultadoOperacao) : Conversao
    }

    /** Valida quantidade, cultura e unidade e calcula a quantidade base. */
    private suspend fun converter(culturaId: Long, unidadeId: Long, quantidade: Double): Conversao {
        if (!RegrasLancamento.quantidadeValida(quantidade)) return Conversao.Erro(ResultadoOperacao.QuantidadeInvalida)
        val cultura: Cultura = culturaDao.buscarPorId(culturaId) ?: return Conversao.Erro(ResultadoOperacao.NaoEncontrado)
        val unidade: UnidadeMedida = unidadeDao.buscarPorId(unidadeId) ?: return Conversao.Erro(ResultadoOperacao.NaoEncontrado)
        if (!RegrasLancamento.unidadeServeParaCultura(cultura.id, cultura.tipoMedida, unidade.culturaId, unidade.tipoMedida)) {
            return Conversao.Erro(ResultadoOperacao.UnidadeIncompativel)
        }
        val base = RegrasLancamento.quantidadeBase(quantidade, unidade.fatorParaBase, cultura.tipoMedida, unidade.tipoMedida)
        return Conversao.Ok(base)
    }

    private suspend fun gravar(id: Long, inserir: suspend () -> Long, atualizar: suspend () -> Unit): ResultadoOperacao =
        if (id == 0L) {
            ResultadoOperacao.Sucesso(inserir())
        } else {
            atualizar()
            ResultadoOperacao.Sucesso(id)
        }

    private fun registroVenda(v: Venda) = RegistroVenda(v.culturaId, v.data, v.quantidadeBase, v.valorTotalCentavos)

    private fun registroGasto(g: Gasto) = RegistroGasto(g.culturaId, g.data, g.categoria, g.valorCentavos)

    private fun item(c: Colheita, nomes: Map<Long, String>, unidades: Map<Long, UnidadeMedida>) = ItemLancamento(
        tipo = TipoLancamento.COLHEITA, id = c.id, data = c.data, culturaNome = nomes[c.culturaId],
        quantidade = c.quantidade, unidadeNome = unidades[c.unidadeId]?.nome,
    )

    private fun item(v: Venda, nomes: Map<Long, String>, unidades: Map<Long, UnidadeMedida>) = ItemLancamento(
        tipo = TipoLancamento.VENDA, id = v.id, data = v.data, culturaNome = nomes[v.culturaId],
        quantidade = v.quantidade, unidadeNome = unidades[v.unidadeId]?.nome, valorCentavos = v.valorTotalCentavos,
    )

    private fun item(g: Gasto, nomes: Map<Long, String>) = ItemLancamento(
        tipo = TipoLancamento.GASTO, id = g.id, data = g.data, culturaNome = g.culturaId?.let(nomes::get),
        valorCentavos = g.valorCentavos, categoria = g.categoria, descricao = g.descricao,
    )
}
