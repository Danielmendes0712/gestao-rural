package br.edu.ifba.gestaorural.data.local

import androidx.test.ext.junit.runners.AndroidJUnit4
import br.edu.ifba.gestaorural.domain.model.TipoMedida
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SeedDadosTest : BancoEmMemoriaTeste() {

    @Test
    fun insereAsOitoUnidadesGerais() = runTest {
        val unidades = banco.unidadeMedidaDao().listarGerais()
        assertEquals(8, unidades.size)
        assertTrue(unidades.all { it.culturaId == null })
    }

    @Test
    fun fatoresConferemComAEspecificacao() = runTest {
        val porNome = banco.unidadeMedidaDao().listarGerais().associateBy { it.nome }
        val esperado = mapOf(
            "grama" to (TipoMedida.MASSA to 1.0),
            "quilo (kg)" to (TipoMedida.MASSA to 1_000.0),
            "arroba" to (TipoMedida.MASSA to 15_000.0),
            "saca (60 kg)" to (TipoMedida.MASSA to 60_000.0),
            "tonelada" to (TipoMedida.MASSA to 1_000_000.0),
            "unidade" to (TipoMedida.UNIDADE to 1.0),
            "dúzia" to (TipoMedida.UNIDADE to 12.0),
            "cento" to (TipoMedida.UNIDADE to 100.0),
        )
        esperado.forEach { (nome, tipoEFator) ->
            val unidade = porNome.getValue(nome)
            assertEquals(nome, tipoEFator.first, unidade.tipoMedida)
            assertEquals(nome, tipoEFator.second, unidade.fatorParaBase, 0.0)
        }
    }

    /** Um maço tem quantidades diferentes conforme a cultura; por isso ele não é unidade geral. */
    @Test
    fun macoNaoEUnidadeGeral() = runTest {
        val nomes = banco.unidadeMedidaDao().listarGerais().map { it.nome }
        assertFalse("maço" in nomes)
    }
}
