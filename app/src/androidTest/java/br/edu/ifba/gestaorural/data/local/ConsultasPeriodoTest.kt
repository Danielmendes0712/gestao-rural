package br.edu.ifba.gestaorural.data.local

import androidx.test.ext.junit.runners.AndroidJUnit4
import br.edu.ifba.gestaorural.data.local.entity.Colheita
import br.edu.ifba.gestaorural.data.local.entity.Gasto
import br.edu.ifba.gestaorural.data.local.entity.Venda
import br.edu.ifba.gestaorural.domain.model.CategoriaGasto
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

/** As consultas por período incluem o primeiro e o último dia e excluem o resto. */
@RunWith(AndroidJUnit4::class)
class ConsultasPeriodoTest : BancoEmMemoriaTeste() {

    private val inicio = LocalDate.of(2026, 11, 1)
    private val fim = LocalDate.of(2026, 11, 30)
    private val datas = listOf(
        LocalDate.of(2026, 10, 31), // fora
        inicio,                     // dentro
        LocalDate.of(2026, 11, 15), // dentro
        fim,                        // dentro
        LocalDate.of(2026, 12, 1),  // fora
    )

    @Test
    fun colheitasPorPeriodo() = runTest {
        val culturaId = criarCultura(criarPropriedade())
        val unidadeId = unidadeGeral("maço").id
        datas.forEach {
            banco.colheitaDao().inserir(Colheita(culturaId = culturaId, unidadeId = unidadeId, data = it, quantidade = 1.0, quantidadeBase = 1.0))
        }
        val resultado = banco.colheitaDao().listarPorPeriodo(inicio, fim)
        assertEquals(listOf(fim, LocalDate.of(2026, 11, 15), inicio), resultado.map { it.data })
    }

    @Test
    fun vendasPorPeriodo() = runTest {
        val culturaId = criarCultura(criarPropriedade())
        val unidadeId = unidadeGeral("maço").id
        datas.forEach {
            banco.vendaDao().inserir(Venda(culturaId = culturaId, unidadeId = unidadeId, data = it, quantidade = 1.0, quantidadeBase = 1.0, valorTotalCentavos = 100))
        }
        assertEquals(3, banco.vendaDao().listarPorPeriodo(inicio, fim).size)
    }

    @Test
    fun gastosPorPeriodo() = runTest {
        val propriedadeId = criarPropriedade()
        datas.forEach {
            banco.gastoDao().inserir(Gasto(propriedadeId = propriedadeId, data = it, categoria = CategoriaGasto.AGUA, valorCentavos = 100))
        }
        val resultado = banco.gastoDao().listarPorPeriodo(inicio, fim)
        assertEquals(3, resultado.size)
        assertEquals(300L, resultado.sumOf { it.valorCentavos })
    }
}
