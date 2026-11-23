package br.edu.ifba.gestaorural.data.repository

import android.database.sqlite.SQLiteConstraintException
import br.edu.ifba.gestaorural.data.local.AppDatabase
import br.edu.ifba.gestaorural.data.local.entity.UnidadeMedida
import br.edu.ifba.gestaorural.domain.calculo.RegrasCadastro
import br.edu.ifba.gestaorural.domain.model.TipoMedida
import kotlinx.coroutines.flow.Flow

class UnidadeMedidaRepository(banco: AppDatabase) {

    private val dao = banco.unidadeMedidaDao()
    private val culturaDao = banco.culturaDao()

    fun observarGerais(): Flow<List<UnidadeMedida>> = dao.observarGerais()

    fun observarDaCultura(culturaId: Long): Flow<List<UnidadeMedida>> = dao.observarDaCultura(culturaId)

    fun observarTodas(): Flow<List<UnidadeMedida>> = dao.observarTodas()

    /** Unidades que uma cultura do [tipo] pode usar: gerais e, se informada, as próprias dela. */
    suspend fun listarParaCultura(tipo: TipoMedida, culturaId: Long?): List<UnidadeMedida> =
        dao.listarCompativeis(tipo, culturaId ?: SEM_CULTURA)

    suspend fun usadaEmLancamentos(id: Long): Boolean = dao.usadaEmLancamentos(id)

    suspend fun salvar(unidade: UnidadeMedida): ResultadoOperacao {
        if (!RegrasCadastro.nomeValido(unidade.nome)) return ResultadoOperacao.NomeObrigatorio
        if (!RegrasCadastro.valorPositivo(unidade.fatorParaBase)) return ResultadoOperacao.ValorInvalido

        unidade.culturaId?.let { culturaId ->
            val cultura = culturaDao.buscarPorId(culturaId) ?: return ResultadoOperacao.NaoEncontrado
            if (cultura.tipoMedida != unidade.tipoMedida) return ResultadoOperacao.UnidadeIncompativel
        }

        val ajustada = unidade.copy(nome = unidade.nome.trim())
        if (ajustada.id == 0L) return ResultadoOperacao.Sucesso(dao.inserir(ajustada))

        val atual = dao.buscarPorId(ajustada.id) ?: return ResultadoOperacao.NaoEncontrado
        val mudouConversao = atual.fatorParaBase != ajustada.fatorParaBase ||
            atual.tipoMedida != ajustada.tipoMedida
        if (mudouConversao && !RegrasCadastro.podeAlterarConversao(dao.usadaEmLancamentos(atual.id))) {
            return ResultadoOperacao.EmUso
        }
        if (atual.tipoMedida != ajustada.tipoMedida && dao.usadaComoPadrao(atual.id)) {
            return ResultadoOperacao.EmUso
        }
        dao.atualizar(ajustada.copy(culturaId = atual.culturaId))
        return ResultadoOperacao.Sucesso(atual.id)
    }

    /** Bloqueada se a unidade foi usada em lançamentos ou é a unidade padrão de alguma cultura. */
    suspend fun excluir(unidade: UnidadeMedida): ResultadoOperacao {
        if (dao.usadaEmLancamentos(unidade.id) || dao.usadaComoPadrao(unidade.id)) {
            return ResultadoOperacao.EmUso
        }
        return try {
            dao.excluir(unidade)
            ResultadoOperacao.Sucesso(unidade.id)
        } catch (e: SQLiteConstraintException) {
            ResultadoOperacao.EmUso
        }
    }

    private companion object {
        const val SEM_CULTURA = -1L
    }
}
