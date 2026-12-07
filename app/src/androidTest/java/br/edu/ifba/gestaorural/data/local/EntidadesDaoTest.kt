package br.edu.ifba.gestaorural.data.local

import androidx.test.ext.junit.runners.AndroidJUnit4
import br.edu.ifba.gestaorural.data.local.entity.Area
import br.edu.ifba.gestaorural.data.local.entity.Colheita
import br.edu.ifba.gestaorural.data.local.entity.Equipamento
import br.edu.ifba.gestaorural.data.local.entity.Gasto
import br.edu.ifba.gestaorural.data.local.entity.Propriedade
import br.edu.ifba.gestaorural.data.local.entity.UnidadeMedida
import br.edu.ifba.gestaorural.data.local.entity.Venda
import br.edu.ifba.gestaorural.domain.model.CategoriaGasto
import br.edu.ifba.gestaorural.domain.model.TipoMedida
import br.edu.ifba.gestaorural.domain.model.UnidadeArea
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

/** Inserção e consulta de cada entidade. */
@RunWith(AndroidJUnit4::class)
class EntidadesDaoTest : BancoEmMemoriaTeste() {

    private val hoje = LocalDate.of(2026, 11, 23)

    @Test
    fun propriedade() = runTest {
        val dao = banco.propriedadeDao()
        assertEquals(0, dao.contar())
        val id = dao.inserir(Propriedade(nome = "Sítio Boa Vista", areaTotalM2 = 25_000.0, unidadeAreaPreferida = UnidadeArea.HECTARE))
        val salva = dao.buscarPrincipal()!!
        assertEquals(id, salva.id)
        assertEquals("Sítio Boa Vista", salva.nome)
        assertEquals(25_000.0, salva.areaTotalM2!!, 0.0)
        assertEquals(UnidadeArea.HECTARE, salva.unidadeAreaPreferida)
        dao.atualizar(salva.copy(nome = "Sítio Novo"))
        assertEquals("Sítio Novo", dao.observarPrincipal().first()!!.nome)
    }

    @Test
    fun area() = runTest {
        val propriedadeId = criarPropriedade()
        val id = banco.areaDao().inserir(Area(propriedadeId = propriedadeId, nome = "Horta", tamanhoM2 = 4_356.0))
        assertEquals("Horta", banco.areaDao().buscarPorId(id)!!.nome)
        assertEquals(1, banco.areaDao().observarDaPropriedade(propriedadeId).first().size)
    }

    @Test
    fun culturaComInativacao() = runTest {
        val propriedadeId = criarPropriedade()
        val id = criarCultura(propriedadeId, "Alface")
        criarCultura(propriedadeId, "Mandioca", TipoMedida.MASSA, "quilo (kg)")
        val dao = banco.culturaDao()
        assertEquals(TipoMedida.UNIDADE, dao.buscarPorId(id)!!.tipoMedida)
        assertEquals(2, dao.observarAtivas(propriedadeId).first().size)

        dao.definirAtiva(id, false)
        assertEquals(listOf("Mandioca"), dao.observarAtivas(propriedadeId).first().map { it.nome })
        assertEquals(2, dao.observarTodas(propriedadeId).first().size)
    }

    @Test
    fun unidadesCompativeisComACultura() = runTest {
        val propriedadeId = criarPropriedade()
        val bananaId = criarCultura(propriedadeId, "Banana", TipoMedida.UNIDADE, "unidade")
        val mandiocaId = criarCultura(propriedadeId, "Mandioca", TipoMedida.MASSA, "quilo (kg)")
        val dao = banco.unidadeMedidaDao()
        dao.inserir(UnidadeMedida(culturaId = bananaId, nome = "cacho", tipoMedida = TipoMedida.UNIDADE, fatorParaBase = 1.0))
        dao.inserir(UnidadeMedida(culturaId = mandiocaId, nome = "caixa", tipoMedida = TipoMedida.MASSA, fatorParaBase = 25_000.0))

        val daBanana = dao.observarCompativeis(bananaId).first().map { it.nome }
        // 3 gerais de UNIDADE (unidade, dúzia, cento) + "cacho"; nada de massa nem a unidade própria da mandioca.
        assertEquals(4, daBanana.size)
        assertTrue("cacho" in daBanana)
        assertFalse("caixa" in daBanana)
        assertFalse("quilo (kg)" in daBanana)
        assertEquals("cacho", daBanana.last()) // próprias aparecem depois das gerais
    }

    @Test
    fun colheitaEVenda() = runTest {
        val propriedadeId = criarPropriedade()
        val culturaId = criarCultura(propriedadeId)
        val maco = macoDa(culturaId)
        val colheitaId = banco.colheitaDao().inserir(
            Colheita(culturaId = culturaId, unidadeId = maco.id, data = hoje, quantidade = 120.0, quantidadeBase = 120.0)
        )
        val vendaId = banco.vendaDao().inserir(
            Venda(culturaId = culturaId, unidadeId = maco.id, data = hoje, quantidade = 150.0, quantidadeBase = 150.0, valorTotalCentavos = 30_000)
        )
        val colheita = banco.colheitaDao().buscarPorId(colheitaId)!!
        assertEquals(hoje, colheita.data)
        assertEquals(120.0, colheita.quantidadeBase, 0.0)
        assertEquals(30_000L, banco.vendaDao().buscarPorId(vendaId)!!.valorTotalCentavos)
        assertTrue(banco.culturaDao().possuiColheitaOuVenda(culturaId))

        banco.colheitaDao().excluir(colheita)
        assertNull(banco.colheitaDao().buscarPorId(colheitaId))
    }

    @Test
    fun equipamentoEGastos() = runTest {
        val propriedadeId = criarPropriedade()
        val culturaId = criarCultura(propriedadeId)
        val bombaId = banco.equipamentoDao().inserir(
            Equipamento(propriedadeId = propriedadeId, nome = "Bomba 1", tipo = "bomba d'água", proximaManutencao = hoje.plusDays(5))
        )
        banco.equipamentoDao().inserir(
            Equipamento(propriedadeId = propriedadeId, nome = "Roçadeira", proximaManutencao = hoje.plusDays(30))
        )
        val gastoDao = banco.gastoDao()
        gastoDao.inserir(Gasto(propriedadeId = propriedadeId, equipamentoId = bombaId, data = hoje, categoria = CategoriaGasto.ENERGIA, valorCentavos = 9_000))
        gastoDao.inserir(Gasto(propriedadeId = propriedadeId, equipamentoId = bombaId, data = hoje, categoria = CategoriaGasto.MANUTENCAO, descricao = "troca do selo", valorCentavos = 4_500))
        gastoDao.inserir(Gasto(propriedadeId = propriedadeId, culturaId = culturaId, data = hoje, categoria = CategoriaGasto.INSUMOS, valorCentavos = 6_000))

        assertEquals(13_500L, gastoDao.observarTotalDoEquipamento(bombaId).first())
        assertEquals(2, gastoDao.observarDoEquipamento(bombaId).first().size)
        assertEquals(CategoriaGasto.INSUMOS, gastoDao.observarDaCultura(culturaId).first().single().categoria)
        assertTrue(banco.culturaDao().possuiRegistros(culturaId))

        val comManutencao = banco.equipamentoDao().observarComManutencaoAte(hoje.plusDays(7)).first()
        assertEquals(listOf("Bomba 1"), comManutencao.map { it.nome })
    }
}
