package br.edu.ifba.gestaorural.data.repository

import androidx.test.ext.junit.runners.AndroidJUnit4
import br.edu.ifba.gestaorural.data.local.BancoEmMemoriaTeste
import br.edu.ifba.gestaorural.data.local.entity.Area
import br.edu.ifba.gestaorural.data.local.entity.Propriedade
import br.edu.ifba.gestaorural.domain.model.UnidadeArea
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AreaEPropriedadeRepositoryTest : BancoEmMemoriaTeste() {

    @Test
    fun excluirAreaDeixaCulturaSemArea() = runTest {
        val repositorio = AreaRepository(banco.areaDao())
        val propriedadeId = criarPropriedade()
        val areaId = (repositorio.salvar(Area(propriedadeId = propriedadeId, nome = "Horta", tamanhoM2 = 4_356.0)) as ResultadoOperacao.Sucesso).id
        val culturaId = criarCultura(propriedadeId, areaId = areaId)

        repositorio.excluir(banco.areaDao().buscarPorId(areaId)!!)

        assertNull(banco.areaDao().buscarPorId(areaId))
        assertNull(banco.culturaDao().buscarPorId(culturaId)!!.areaId)
    }

    @Test
    fun areaComTamanhoInvalidoERejeitada() = runTest {
        val repositorio = AreaRepository(banco.areaDao())
        val propriedadeId = criarPropriedade()
        assertEquals(ResultadoOperacao.ValorInvalido, repositorio.salvar(Area(propriedadeId = propriedadeId, nome = "Roça", tamanhoM2 = 0.0)))
        assertTrue(repositorio.salvar(Area(propriedadeId = propriedadeId, nome = "Roça", tamanhoM2 = null)) is ResultadoOperacao.Sucesso)
    }

    @Test
    fun propriedadeEUnicaEAtualizada() = runTest {
        val repositorio = PropriedadeRepository(banco.propriedadeDao())
        repositorio.salvar(Propriedade(nome = "Sítio A", unidadeAreaPreferida = UnidadeArea.HECTARE))
        // um segundo "novo cadastro" atualiza a mesma propriedade em vez de criar outra
        repositorio.salvar(Propriedade(nome = "Sítio B", unidadeAreaPreferida = UnidadeArea.TAREFA, areaTotalM2 = 25_000.0))

        assertEquals(1, banco.propriedadeDao().contar())
        val salva = repositorio.buscarPrincipal()!!
        assertEquals("Sítio B", salva.nome)
        assertEquals(UnidadeArea.TAREFA, salva.unidadeAreaPreferida)
        assertEquals(ResultadoOperacao.NomeObrigatorio, repositorio.salvar(salva.copy(nome = "")))
    }
}
