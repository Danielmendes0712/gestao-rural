package br.edu.ifba.gestaorural.data.repository

import android.database.sqlite.SQLiteConstraintException
import br.edu.ifba.gestaorural.data.local.AppDatabase
import br.edu.ifba.gestaorural.data.local.entity.Equipamento
import br.edu.ifba.gestaorural.domain.calculo.Indicadores
import br.edu.ifba.gestaorural.domain.calculo.RegrasCadastro
import br.edu.ifba.gestaorural.domain.model.TipoLancamento
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import java.time.LocalDate

/** Equipamento com o total gasto e o histórico de gastos (seção 8.5). */
data class EquipamentoDetalhe(
    val equipamento: Equipamento,
    val totalGastoCentavos: Long,
    val gastos: List<ItemLancamento>,
)

@OptIn(ExperimentalCoroutinesApi::class)
class EquipamentoRepository(banco: AppDatabase) {

    private val dao = banco.equipamentoDao()
    private val gastoDao = banco.gastoDao()
    private val culturaDao = banco.culturaDao()

    fun observarDaPropriedade(propriedadeId: Long): Flow<List<Equipamento>> = dao.observarDaPropriedade(propriedadeId)

    suspend fun buscar(id: Long): Equipamento? = dao.buscarPorId(id)

    fun observarDetalhe(id: Long): Flow<EquipamentoDetalhe?> = dao.observarPorId(id).flatMapLatest { equipamento ->
        if (equipamento == null) {
            flowOf(null)
        } else {
            combine(
                gastoDao.observarDoEquipamento(id),
                gastoDao.observarTotalDoEquipamento(id),
                culturaDao.observarTodas(equipamento.propriedadeId),
            ) { gastos, total, culturas ->
                val nomes = culturas.associate { it.id to it.nome }
                EquipamentoDetalhe(
                    equipamento = equipamento,
                    totalGastoCentavos = total,
                    gastos = gastos.map { g ->
                        ItemLancamento(
                            tipo = TipoLancamento.GASTO, id = g.id, data = g.data,
                            culturaNome = g.culturaId?.let(nomes::get), valorCentavos = g.valorCentavos,
                            categoria = g.categoria, descricao = g.descricao,
                        )
                    },
                )
            }
        }
    }

    /** Equipamentos com manutenção até hoje + 7 dias, inclusive as atrasadas (regra 14), mais urgentes primeiro. */
    fun observarManutencaoProxima(hoje: LocalDate): Flow<List<Equipamento>> =
        dao.observarComManutencaoAte(hoje.plusDays(Indicadores.DIAS_AVISO_MANUTENCAO))

    suspend fun salvar(equipamento: Equipamento): ResultadoOperacao {
        if (!RegrasCadastro.nomeValido(equipamento.nome)) return ResultadoOperacao.NomeObrigatorio
        val ajustado = equipamento.copy(nome = equipamento.nome.trim(), tipo = equipamento.tipo.trim())
        return if (ajustado.id == 0L) {
            ResultadoOperacao.Sucesso(dao.inserir(ajustado))
        } else {
            dao.atualizar(ajustado)
            ResultadoOperacao.Sucesso(ajustado.id)
        }
    }

    /** Equipamento com gastos não pode ser excluído (seção 6.3): retorna [ResultadoOperacao.EmUso]. */
    suspend fun excluir(id: Long): ResultadoOperacao {
        val equipamento = dao.buscarPorId(id) ?: return ResultadoOperacao.NaoEncontrado
        if (dao.possuiGastos(id)) return ResultadoOperacao.EmUso
        return try {
            dao.excluir(equipamento)
            ResultadoOperacao.Sucesso(id)
        } catch (e: SQLiteConstraintException) {
            ResultadoOperacao.EmUso
        }
    }
}
