package br.edu.ifba.gestaorural.data.local

import android.database.sqlite.SQLiteConstraintException
import androidx.test.ext.junit.runners.AndroidJUnit4
import br.edu.ifba.gestaorural.data.local.entity.Colheita
import br.edu.ifba.gestaorural.data.local.entity.Equipamento
import br.edu.ifba.gestaorural.data.local.entity.Gasto
import br.edu.ifba.gestaorural.data.local.entity.UnidadeMedida
import br.edu.ifba.gestaorural.domain.model.CategoriaGasto
import br.edu.ifba.gestaorural.domain.model.TipoMedida
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

/** Regras de exclusão (seção 6.3). */
@RunWith(AndroidJUnit4::class)
class RestricaoExclusaoTest : BancoEmMemoriaTeste() {

    private val hoje = LocalDate.of(2026, 11, 23)

    private suspend fun esperarBloqueio(acao: suspend () -> Unit) {
        try {
            acao()
            fail("A exclusão deveria ter sido bloqueada")
        } catch (e: SQLiteConstraintException) {
            // esperado
        }
    }

    @Test
    fun culturaComColheitaNaoPodeSerExcluida() = runTest {
        val culturaId = criarCultura(criarPropriedade())
        banco.colheitaDao().inserir(
            Colheita(culturaId = culturaId, unidadeId = macoDa(culturaId).id, data = hoje, quantidade = 10.0, quantidadeBase = 10.0)
        )
        val cultura = banco.culturaDao().buscarPorId(culturaId)!!
        esperarBloqueio { banco.culturaDao().excluir(cultura) }
        assertNotNull(banco.culturaDao().buscarPorId(culturaId))
    }

    @Test
    fun equipamentoComGastoNaoPodeSerExcluido() = runTest {
        val propriedadeId = criarPropriedade()
        val id = banco.equipamentoDao().inserir(Equipamento(propriedadeId = propriedadeId, nome = "Bomba"))
        banco.gastoDao().inserir(
            Gasto(propriedadeId = propriedadeId, equipamentoId = id, data = hoje, categoria = CategoriaGasto.ENERGIA, valorCentavos = 9_000)
        )
        val equipamento = banco.equipamentoDao().buscarPorId(id)!!
        esperarBloqueio { banco.equipamentoDao().excluir(equipamento) }
    }

    @Test
    fun unidadeEmUsoNaoPodeSerExcluida() = runTest {
        val culturaId = criarCultura(criarPropriedade()) // usa o maço próprio como unidade padrão
        esperarBloqueio { banco.unidadeMedidaDao().excluir(macoDa(culturaId)) }
    }

    @Test
    fun culturaSemRegistrosEExcluidaJuntoComSuasUnidades() = runTest {
        val culturaId = criarCultura(criarPropriedade(), "Banana", TipoMedida.UNIDADE, "unidade")
        val cachoId = banco.unidadeMedidaDao().inserir(
            UnidadeMedida(culturaId = culturaId, nome = "cacho", tipoMedida = TipoMedida.UNIDADE, fatorParaBase = 1.0)
        )
        // a própria unidade da cultura pode ser a padrão
        val cultura = banco.culturaDao().buscarPorId(culturaId)!!.copy(unidadePadraoId = cachoId)
        banco.culturaDao().atualizar(cultura)

        banco.culturaDao().excluir(cultura)
        assertNull(banco.culturaDao().buscarPorId(culturaId))
        assertNull(banco.unidadeMedidaDao().buscarPorId(cachoId))
        assertTrue(banco.unidadeMedidaDao().observarDaCultura(culturaId).first().isEmpty())
    }
}
