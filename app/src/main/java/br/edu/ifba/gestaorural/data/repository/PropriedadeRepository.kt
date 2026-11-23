package br.edu.ifba.gestaorural.data.repository

import br.edu.ifba.gestaorural.data.local.dao.PropriedadeDao
import br.edu.ifba.gestaorural.data.local.entity.Propriedade
import br.edu.ifba.gestaorural.domain.calculo.RegrasCadastro
import kotlinx.coroutines.flow.Flow

class PropriedadeRepository(private val dao: PropriedadeDao) {

    fun observarPrincipal(): Flow<Propriedade?> = dao.observarPrincipal()

    suspend fun buscarPrincipal(): Propriedade? = dao.buscarPrincipal()

    /** Cria ou atualiza a propriedade. O aplicativo mantém uma única propriedade. */
    suspend fun salvar(propriedade: Propriedade): ResultadoOperacao {
        if (!RegrasCadastro.nomeValido(propriedade.nome)) return ResultadoOperacao.NomeObrigatorio
        if (!RegrasCadastro.valorOpcionalValido(propriedade.areaTotalM2)) return ResultadoOperacao.ValorInvalido

        val existente = dao.buscarPrincipal()
        val id = if (propriedade.id == 0L) existente?.id ?: 0L else propriedade.id
        val ajustada = propriedade.copy(id = id, nome = propriedade.nome.trim())

        return if (id == 0L) {
            ResultadoOperacao.Sucesso(dao.inserir(ajustada))
        } else {
            dao.atualizar(ajustada)
            ResultadoOperacao.Sucesso(id)
        }
    }
}
