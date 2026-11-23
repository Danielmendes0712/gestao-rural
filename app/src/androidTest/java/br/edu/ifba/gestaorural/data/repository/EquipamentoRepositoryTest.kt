package br.edu.ifba.gestaorural.data.repository

import androidx.test.ext.junit.runners.AndroidJUnit4
import br.edu.ifba.gestaorural.data.local.BancoEmMemoriaTeste
import br.edu.ifba.gestaorural.data.local.entity.Equipamento
import br.edu.ifba.gestaorural.data.local.entity.Gasto
import br.edu.ifba.gestaorural.domain.model.CategoriaGasto
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class EquipamentoRepositoryTest : BancoEmMemoriaTeste() {

    private lateinit var repositorio: EquipamentoRepository
    private val hoje = LocalDate.of(2026, 11, 23)

    @Before
    fun criarRepositorio() {
        repositorio = EquipamentoRepository(banco)
    }

    private suspend fun salvar(equipamento: Equipamento): Long =
        (repositorio.salvar(equipamento) as ResultadoOperacao.Sucesso).id

    @Test
    fun salvaComNomeAjustadoERejeitaNomeVazio() = runTest {
        val propriedadeId = criarPropriedade()
        val id = salvar(Equipamento(propriedadeId = propriedadeId, nome = "  Bomba 1 ", tipo = " bomba d'água "))
        val salvo = repositorio.buscar(id)!!
        assertEquals("Bomba 1", salvo.nome)
        assertEquals("bomba d'água", salvo.tipo)
        assertEquals(ResultadoOperacao.NomeObrigatorio, repositorio.salvar(Equipamento(propriedadeId = propriedadeId, nome = " ")))
    }

    @Test
    fun detalheTrazTotalEHistoricoDeGastos() = runTest {
        val propriedadeId = criarPropriedade()
        val culturaId = criarCultura(propriedadeId)
        val bomba = salvar(Equipamento(propriedadeId = propriedadeId, nome = "Bomba"))
        banco.gastoDao().inserir(Gasto(propriedadeId = propriedadeId, equipamentoId = bomba, data = hoje, categoria = CategoriaGasto.ENERGIA, valorCentavos = 9_000))
        banco.gastoDao().inserir(Gasto(propriedadeId = propriedadeId, equipamentoId = bomba, culturaId = culturaId, data = hoje, categoria = CategoriaGasto.MANUTENCAO, valorCentavos = 4_500))
        banco.gastoDao().inserir(Gasto(propriedadeId = propriedadeId, data = hoje, categoria = CategoriaGasto.AGUA, valorCentavos = 1_000)) // outro gasto

        val detalhe = repositorio.observarDetalhe(bomba).first()!!
        assertEquals(13_500L, detalhe.totalGastoCentavos)
        assertEquals(2, detalhe.gastos.size)
        assertEquals("Alface", detalhe.gastos.first { it.categoria == CategoriaGasto.MANUTENCAO }.culturaNome)
    }

    @Test
    fun exclusaoBloqueadaComGastoELiberadaSemGasto() = runTest {
        val propriedadeId = criarPropriedade()
        val comGasto = salvar(Equipamento(propriedadeId = propriedadeId, nome = "Bomba"))
        banco.gastoDao().inserir(Gasto(propriedadeId = propriedadeId, equipamentoId = comGasto, data = hoje, categoria = CategoriaGasto.ENERGIA, valorCentavos = 9_000))
        assertEquals(ResultadoOperacao.EmUso, repositorio.excluir(comGasto))

        val semGasto = salvar(Equipamento(propriedadeId = propriedadeId, nome = "Roçadeira"))
        assertTrue(repositorio.excluir(semGasto) is ResultadoOperacao.Sucesso)
        assertNull(repositorio.buscar(semGasto))
    }

    @Test
    fun manutencaoProximaIncluiAtrasadasEAteSeteDias() = runTest {
        val propriedadeId = criarPropriedade()
        salvar(Equipamento(propriedadeId = propriedadeId, nome = "Atrasada", proximaManutencao = hoje.minusDays(2)))
        salvar(Equipamento(propriedadeId = propriedadeId, nome = "Sete dias", proximaManutencao = hoje.plusDays(7)))
        salvar(Equipamento(propriedadeId = propriedadeId, nome = "Oito dias", proximaManutencao = hoje.plusDays(8)))
        salvar(Equipamento(propriedadeId = propriedadeId, nome = "Sem data"))

        val nomes = repositorio.observarManutencaoProxima(hoje).first().map { it.nome }
        assertEquals(listOf("Atrasada", "Sete dias"), nomes) // mais urgente primeiro
    }
}
