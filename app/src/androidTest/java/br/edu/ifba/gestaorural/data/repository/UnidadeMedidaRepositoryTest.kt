package br.edu.ifba.gestaorural.data.repository

import androidx.test.ext.junit.runners.AndroidJUnit4
import br.edu.ifba.gestaorural.data.local.BancoEmMemoriaTeste
import br.edu.ifba.gestaorural.data.local.entity.Colheita
import br.edu.ifba.gestaorural.data.local.entity.UnidadeMedida
import br.edu.ifba.gestaorural.domain.model.TipoMedida
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class UnidadeMedidaRepositoryTest : BancoEmMemoriaTeste() {

    private lateinit var repositorio: UnidadeMedidaRepository

    @Before
    fun criarRepositorio() {
        repositorio = UnidadeMedidaRepository(banco)
    }

    @Test
    fun rejeitaFatorInvalidoENomeVazio() = runTest {
        val semFator = UnidadeMedida(nome = "caixa", tipoMedida = TipoMedida.UNIDADE, fatorParaBase = 0.0)
        assertEquals(ResultadoOperacao.ValorInvalido, repositorio.salvar(semFator))
        val semNome = UnidadeMedida(nome = " ", tipoMedida = TipoMedida.UNIDADE, fatorParaBase = 20.0)
        assertEquals(ResultadoOperacao.NomeObrigatorio, repositorio.salvar(semNome))
    }

    @Test
    fun unidadePropriaPrecisaDoTipoDaCultura() = runTest {
        val culturaId = criarCultura(criarPropriedade(), "Cacau", TipoMedida.MASSA, "quilo (kg)")
        val errada = UnidadeMedida(culturaId = culturaId, nome = "caixa", tipoMedida = TipoMedida.UNIDADE, fatorParaBase = 20.0)
        assertEquals(ResultadoOperacao.UnidadeIncompativel, repositorio.salvar(errada))
        val certa = UnidadeMedida(culturaId = culturaId, nome = "saca de cacau", tipoMedida = TipoMedida.MASSA, fatorParaBase = 50_000.0)
        assertTrue(repositorio.salvar(certa) is ResultadoOperacao.Sucesso)
        assertEquals(1, repositorio.listarParaCultura(TipoMedida.MASSA, culturaId).count { it.culturaId == culturaId })
    }

    @Test
    fun unidadeUsadaEmColheitaSoMudaONome() = runTest {
        val culturaId = criarCultura(criarPropriedade())
        val id = (repositorio.salvar(
            UnidadeMedida(culturaId = culturaId, nome = "caixa", tipoMedida = TipoMedida.UNIDADE, fatorParaBase = 20.0)
        ) as ResultadoOperacao.Sucesso).id
        banco.colheitaDao().inserir(
            Colheita(culturaId = culturaId, unidadeId = id, data = LocalDate.of(2026, 11, 23), quantidade = 2.0, quantidadeBase = 40.0)
        )
        val unidade = banco.unidadeMedidaDao().buscarPorId(id)!!

        assertEquals(ResultadoOperacao.EmUso, repositorio.salvar(unidade.copy(fatorParaBase = 25.0)))
        assertTrue(repositorio.salvar(unidade.copy(nome = "caixa grande")) is ResultadoOperacao.Sucesso)

        val salva = banco.unidadeMedidaDao().buscarPorId(id)!!
        assertEquals("caixa grande", salva.nome)
        assertEquals(20.0, salva.fatorParaBase, 0.0)
    }

    @Test
    fun exclusaoBloqueadaQuandoEmUso() = runTest {
        val alface = criarCultura(criarPropriedade()) // usa o maço próprio como padrão
        assertEquals(ResultadoOperacao.EmUso, repositorio.excluir(macoDa(alface)))

        val cento = unidadeGeral("cento")
        assertTrue(repositorio.excluir(cento) is ResultadoOperacao.Sucesso)
        assertNull(banco.unidadeMedidaDao().buscarPorId(cento.id))
    }
}
