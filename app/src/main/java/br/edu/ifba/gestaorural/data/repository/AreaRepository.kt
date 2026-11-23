package br.edu.ifba.gestaorural.data.repository

import br.edu.ifba.gestaorural.data.local.dao.AreaDao
import br.edu.ifba.gestaorural.data.local.entity.Area
import br.edu.ifba.gestaorural.domain.calculo.RegrasCadastro
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class AreaRepository(private val dao: AreaDao) {

    fun observarDaPropriedade(propriedadeId: Long): Flow<List<Area>> =
        dao.observarDaPropriedade(propriedadeId)

    suspend fun listarDaPropriedade(propriedadeId: Long): List<Area> =
        dao.observarDaPropriedade(propriedadeId).first()

    suspend fun salvar(area: Area): ResultadoOperacao {
        if (!RegrasCadastro.nomeValido(area.nome)) return ResultadoOperacao.NomeObrigatorio
        if (!RegrasCadastro.valorOpcionalValido(area.tamanhoM2)) return ResultadoOperacao.ValorInvalido
        val ajustada = area.copy(nome = area.nome.trim())
        return if (ajustada.id == 0L) {
            ResultadoOperacao.Sucesso(dao.inserir(ajustada))
        } else {
            dao.atualizar(ajustada)
            ResultadoOperacao.Sucesso(ajustada.id)
        }
    }

    /** As culturas da área excluída ficam sem área (SET_NULL). */
    suspend fun excluir(area: Area): ResultadoOperacao {
        dao.excluir(area)
        return ResultadoOperacao.Sucesso(area.id)
    }
}
