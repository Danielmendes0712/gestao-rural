package br.edu.ifba.gestaorural.data.repository

import android.database.sqlite.SQLiteConstraintException
import androidx.room.withTransaction
import br.edu.ifba.gestaorural.data.local.AppDatabase
import br.edu.ifba.gestaorural.data.local.entity.Area
import br.edu.ifba.gestaorural.data.local.entity.Colheita
import br.edu.ifba.gestaorural.data.local.entity.Cultura
import br.edu.ifba.gestaorural.data.local.entity.UnidadeMedida
import br.edu.ifba.gestaorural.domain.calculo.ConversaoQuantidade
import br.edu.ifba.gestaorural.domain.calculo.Indicadores
import br.edu.ifba.gestaorural.domain.calculo.RegrasCadastro
import br.edu.ifba.gestaorural.domain.model.Periodo
import br.edu.ifba.gestaorural.domain.model.RegistroColheita
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

/** Cultura com os dados que as telas exibem. */
data class CulturaResumo(
    val cultura: Cultura,
    val unidadePadrao: UnidadeMedida?,
    val area: Area?,
    /** Produção no período, na unidade padrão da cultura. */
    val producao: Double,
)

data class CulturaDetalhe(
    val resumo: CulturaResumo,
    val unidadesProprias: List<UnidadeMedida>,
)

@OptIn(ExperimentalCoroutinesApi::class)
class CulturaRepository(private val banco: AppDatabase) {

    private val culturaDao = banco.culturaDao()
    private val unidadeDao = banco.unidadeMedidaDao()
    private val areaDao = banco.areaDao()
    private val colheitaDao = banco.colheitaDao()

    fun observarResumos(
        propriedadeId: Long,
        periodo: Periodo,
        incluirInativas: Boolean,
    ): Flow<List<CulturaResumo>> {
        val culturas = if (incluirInativas) {
            culturaDao.observarTodas(propriedadeId)
        } else {
            culturaDao.observarAtivas(propriedadeId)
        }
        return combine(
            culturas,
            unidadeDao.observarTodas(),
            areaDao.observarDaPropriedade(propriedadeId),
            colheitaDao.observarPorPeriodo(periodo.inicio, periodo.fim),
        ) { lista, unidades, areas, colheitas ->
            val unidadesPorId = unidades.associateBy { it.id }
            val areasPorId = areas.associateBy { it.id }
            lista.map { montarResumo(it, unidadesPorId, areasPorId, colheitas, periodo) }
        }
    }

    /** Verdadeiro quando a propriedade já tem alguma cultura, ativa ou inativa. */
    fun observarPossuiCulturas(propriedadeId: Long): Flow<Boolean> =
        culturaDao.observarTodas(propriedadeId).map { it.isNotEmpty() }

    fun observarDetalhe(id: Long, periodo: Periodo): Flow<CulturaDetalhe?> =
        culturaDao.observarPorId(id).flatMapLatest { cultura ->
            if (cultura == null) {
                flowOf(null)
            } else {
                combine(
                    unidadeDao.observarTodas(),
                    areaDao.observarDaPropriedade(cultura.propriedadeId),
                    colheitaDao.observarPorPeriodo(periodo.inicio, periodo.fim),
                ) { unidades, areas, colheitas ->
                    val unidadesPorId = unidades.associateBy { it.id }
                    CulturaDetalhe(
                        resumo = montarResumo(cultura, unidadesPorId, areas.associateBy { it.id }, colheitas, periodo),
                        unidadesProprias = unidades
                            .filter { it.culturaId == cultura.id }
                            .sortedBy { it.nome.lowercase() },
                    )
                }
            }
        }

    suspend fun buscar(id: Long): Cultura? = culturaDao.buscarPorId(id)

    /** Todas as culturas (ativas primeiro), para formulários. */
    suspend fun listarDaPropriedade(propriedadeId: Long): List<Cultura> =
        culturaDao.observarTodas(propriedadeId).first()

    suspend fun possuiColheitaOuVenda(id: Long): Boolean = culturaDao.possuiColheitaOuVenda(id)

    /** Quantas unidades próprias serão removidas se a [cultura] for salva (troca de tipo). */
    suspend fun contarUnidadesARemover(cultura: Cultura): Int {
        if (cultura.id == 0L) return 0
        val atual = culturaDao.buscarPorId(cultura.id) ?: return 0
        return RegrasCadastro.unidadesARemoverNaTroca(
            atual.tipoMedida, cultura.tipoMedida, unidadeDao.contarDaCultura(cultura.id)
        )
    }

    /**
     * Cria ou atualiza a cultura.
     * Na troca do tipo de medida (só permitida sem colheita/venda), as unidades próprias
     * do tipo antigo são removidas na mesma transação.
     */
    suspend fun salvar(cultura: Cultura): ResultadoOperacao {
        if (!RegrasCadastro.nomeValido(cultura.nome)) return ResultadoOperacao.NomeObrigatorio

        return banco.withTransaction {
            val unidade = unidadeDao.buscarPorId(cultura.unidadePadraoId)
                ?: return@withTransaction ResultadoOperacao.NaoEncontrado
            val unidadeDeOutraCultura = unidade.culturaId != null && unidade.culturaId != cultura.id
            if (unidade.tipoMedida != cultura.tipoMedida || unidadeDeOutraCultura) {
                return@withTransaction ResultadoOperacao.UnidadeIncompativel
            }

            val ajustada = cultura.copy(nome = cultura.nome.trim())
            if (ajustada.id == 0L) {
                return@withTransaction ResultadoOperacao.Sucesso(culturaDao.inserir(ajustada))
            }

            val atual = culturaDao.buscarPorId(ajustada.id)
                ?: return@withTransaction ResultadoOperacao.NaoEncontrado
            val trocouTipo = atual.tipoMedida != ajustada.tipoMedida
            if (trocouTipo &&
                !RegrasCadastro.podeAlterarTipoMedida(culturaDao.possuiColheitaOuVenda(atual.id))
            ) {
                return@withTransaction ResultadoOperacao.TipoNaoPodeMudar
            }

            // Primeiro troca a unidade padrão; depois remove as unidades próprias que não servem mais.
            culturaDao.atualizar(ajustada)
            if (trocouTipo) unidadeDao.excluirDaCultura(atual.id)
            ResultadoOperacao.Sucesso(atual.id)
        }
    }

    /**
     * Salva a cultura e cria uma unidade própria dela (ex.: "maço" = 6 unidades), que passa a ser a
     * unidade padrão. Tudo na mesma transação: se algo falhar, nem a cultura nem a unidade ficam gravadas.
     * A cultura é gravada primeiro com a unidade geral recebida, porque a unidade própria precisa do id dela.
     */
    suspend fun salvarComUnidadePropria(
        cultura: Cultura,
        nomeUnidade: String,
        fatorParaBase: Double,
    ): ResultadoOperacao {
        if (!RegrasCadastro.nomeValido(nomeUnidade)) return ResultadoOperacao.NomeObrigatorio
        if (!RegrasCadastro.valorPositivo(fatorParaBase)) return ResultadoOperacao.ValorInvalido

        return banco.withTransaction {
            val salva = salvar(cultura)
            if (salva !is ResultadoOperacao.Sucesso) return@withTransaction salva
            val unidadeId = unidadeDao.inserir(
                UnidadeMedida(
                    culturaId = salva.id,
                    nome = nomeUnidade.trim(),
                    tipoMedida = cultura.tipoMedida,
                    fatorParaBase = fatorParaBase,
                )
            )
            val gravada = culturaDao.buscarPorId(salva.id) ?: return@withTransaction ResultadoOperacao.NaoEncontrado
            culturaDao.atualizar(gravada.copy(unidadePadraoId = unidadeId))
            salva
        }
    }

    suspend fun definirAtiva(id: Long, ativa: Boolean) = culturaDao.definirAtiva(id, ativa)

    /** Só exclui cultura sem colheitas, vendas e gastos; caso contrário, retorna [ResultadoOperacao.EmUso]. */
    suspend fun excluir(id: Long): ResultadoOperacao {
        val cultura = culturaDao.buscarPorId(id) ?: return ResultadoOperacao.NaoEncontrado
        if (culturaDao.possuiRegistros(id)) return ResultadoOperacao.EmUso
        return try {
            culturaDao.excluir(cultura)
            ResultadoOperacao.Sucesso(id)
        } catch (e: SQLiteConstraintException) {
            ResultadoOperacao.EmUso
        }
    }

    private fun montarResumo(
        cultura: Cultura,
        unidadesPorId: Map<Long, UnidadeMedida>,
        areasPorId: Map<Long, Area>,
        colheitas: List<Colheita>,
        periodo: Periodo,
    ): CulturaResumo {
        val unidade = unidadesPorId[cultura.unidadePadraoId]
        val registros = colheitas.map { RegistroColheita(it.culturaId, it.data, it.quantidadeBase) }
        val producaoBase = Indicadores.producaoNoPeriodo(registros, cultura.id, periodo)
        return CulturaResumo(
            cultura = cultura,
            unidadePadrao = unidade,
            area = cultura.areaId?.let(areasPorId::get),
            producao = unidade?.let { ConversaoQuantidade.daBase(producaoBase, it.fatorParaBase) } ?: 0.0,
        )
    }
}
