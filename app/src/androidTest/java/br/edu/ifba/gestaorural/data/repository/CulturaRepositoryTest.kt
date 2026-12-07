package br.edu.ifba.gestaorural.data.repository

import androidx.test.ext.junit.runners.AndroidJUnit4
import br.edu.ifba.gestaorural.data.local.BancoEmMemoriaTeste
import br.edu.ifba.gestaorural.data.local.entity.Colheita
import br.edu.ifba.gestaorural.data.local.entity.Gasto
import br.edu.ifba.gestaorural.data.local.entity.UnidadeMedida
import br.edu.ifba.gestaorural.domain.model.CategoriaGasto
import br.edu.ifba.gestaorural.domain.model.Periodo
import br.edu.ifba.gestaorural.domain.model.TipoMedida
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class CulturaRepositoryTest : BancoEmMemoriaTeste() {

    private lateinit var repositorio: CulturaRepository
    private val hoje = LocalDate.of(2026, 11, 23)
    private val novembro = Periodo.mesDe(hoje)

    @Before
    fun criarRepositorio() {
        repositorio = CulturaRepository(banco)
    }

    @Test
    fun rejeitaUnidadePadraoDeOutroTipo() = runTest {
        val propriedadeId = criarPropriedade()
        val cultura = novaCultura(propriedadeId, TipoMedida.MASSA, unidadeGeral("dúzia").id)
        assertEquals(ResultadoOperacao.UnidadeIncompativel, repositorio.salvar(cultura))
    }

    @Test
    fun rejeitaNomeVazio() = runTest {
        val propriedadeId = criarPropriedade()
        val cultura = novaCultura(propriedadeId, TipoMedida.UNIDADE, unidadeGeral("unidade").id).copy(nome = "  ")
        assertEquals(ResultadoOperacao.NomeObrigatorio, repositorio.salvar(cultura))
    }

    @Test
    fun trocaDeTipoComColheitaEBloqueada() = runTest {
        val propriedadeId = criarPropriedade()
        val id = criarCultura(propriedadeId, "Alface", TipoMedida.UNIDADE, "maço")
        colher(id, macoDa(id).id, 10.0)

        val trocada = repositorio.buscar(id)!!.copy(tipoMedida = TipoMedida.MASSA, unidadePadraoId = unidadeGeral("quilo (kg)").id)
        assertEquals(ResultadoOperacao.TipoNaoPodeMudar, repositorio.salvar(trocada))
        assertEquals(TipoMedida.UNIDADE, repositorio.buscar(id)!!.tipoMedida)
    }

    @Test
    fun trocaDeTipoSemColheitaRemoveUnidadesProprias() = runTest {
        val propriedadeId = criarPropriedade()
        val id = criarCultura(propriedadeId, "Banana", TipoMedida.UNIDADE, "unidade")
        val cachoId = banco.unidadeMedidaDao().inserir(
            UnidadeMedida(culturaId = id, nome = "cacho", tipoMedida = TipoMedida.UNIDADE, fatorParaBase = 1.0)
        )
        // a unidade própria é a padrão antes da troca
        repositorio.salvar(repositorio.buscar(id)!!.copy(unidadePadraoId = cachoId))

        val trocada = repositorio.buscar(id)!!.copy(tipoMedida = TipoMedida.MASSA, unidadePadraoId = unidadeGeral("quilo (kg)").id)
        assertEquals(1, repositorio.contarUnidadesARemover(trocada))
        assertTrue(repositorio.salvar(trocada) is ResultadoOperacao.Sucesso)

        assertEquals(TipoMedida.MASSA, repositorio.buscar(id)!!.tipoMedida)
        assertNull(banco.unidadeMedidaDao().buscarPorId(cachoId))
    }

    @Test
    fun edicaoSemTrocaDeTipoNaoRemoveNada() = runTest {
        val propriedadeId = criarPropriedade()
        val id = criarCultura(propriedadeId, "Banana", TipoMedida.UNIDADE, "unidade")
        banco.unidadeMedidaDao().inserir(
            UnidadeMedida(culturaId = id, nome = "cacho", tipoMedida = TipoMedida.UNIDADE, fatorParaBase = 1.0)
        )
        val renomeada = repositorio.buscar(id)!!.copy(nome = "Banana prata")
        assertEquals(0, repositorio.contarUnidadesARemover(renomeada))
        repositorio.salvar(renomeada)
        assertEquals("Banana prata", repositorio.buscar(id)!!.nome)
        assertEquals(1, banco.unidadeMedidaDao().contarDaCultura(id))
    }

    @Test
    fun exclusaoComRegistrosDevolveEmUso() = runTest {
        val propriedadeId = criarPropriedade()
        val id = criarCultura(propriedadeId)
        banco.gastoDao().inserir(
            Gasto(propriedadeId = propriedadeId, culturaId = id, data = hoje, categoria = CategoriaGasto.INSUMOS, valorCentavos = 6_000)
        )
        assertEquals(ResultadoOperacao.EmUso, repositorio.excluir(id))

        val semRegistros = criarCultura(propriedadeId, "Couve")
        assertTrue(repositorio.excluir(semRegistros) is ResultadoOperacao.Sucesso)
        assertNull(repositorio.buscar(semRegistros))
    }

    @Test
    fun inativarEReativar() = runTest {
        val propriedadeId = criarPropriedade()
        val id = criarCultura(propriedadeId)
        repositorio.definirAtiva(id, false)
        assertTrue(repositorio.observarResumos(propriedadeId, novembro, incluirInativas = false).first().isEmpty())
        assertEquals(1, repositorio.observarResumos(propriedadeId, novembro, incluirInativas = true).first().size)
        repositorio.definirAtiva(id, true)
        assertTrue(repositorio.buscar(id)!!.ativa)
    }

    @Test
    fun producaoDoMesNaUnidadePadrao() = runTest {
        val propriedadeId = criarPropriedade()
        val id = criarCultura(propriedadeId, "Mandioca", TipoMedida.MASSA, "quilo (kg)")
        val arroba = unidadeGeral("arroba")
        colher(id, arroba.id, 2.0, quantidadeBase = 30_000.0)               // 2 arrobas = 30 kg
        colher(id, arroba.id, 1.0, quantidadeBase = 15_000.0, data = hoje.minusMonths(1)) // fora do mês

        val resumo = repositorio.observarResumos(propriedadeId, novembro, incluirInativas = false).first().single()
        assertEquals(30.0, resumo.producao, 1e-9)
        assertEquals("quilo (kg)", resumo.unidadePadrao!!.nome)
        assertFalse(resumo.cultura.nome.isBlank())
    }

    /** Maço, caixa ou cacho variam conforme a cultura: a unidade própria nasce junto com a cultura. */
    @Test
    fun culturaNovaComUnidadePropriaComoPadrao() = runTest {
        val propriedadeId = criarPropriedade()
        val cultura = novaCultura(propriedadeId, TipoMedida.UNIDADE, unidadeGeral("unidade").id).copy(nome = "Coentro")

        val resultado = repositorio.salvarComUnidadePropria(cultura, nomeUnidade = " maço ", fatorParaBase = 6.0)

        val id = (resultado as ResultadoOperacao.Sucesso).id
        val salva = repositorio.buscar(id)!!
        val padrao = banco.unidadeMedidaDao().buscarPorId(salva.unidadePadraoId)!!
        assertEquals("maço", padrao.nome)
        assertEquals(id, padrao.culturaId)
        assertEquals(6.0, padrao.fatorParaBase, 0.0)
    }

    @Test
    fun unidadePropriaInvalidaNaoCriaACultura() = runTest {
        val propriedadeId = criarPropriedade()
        val cultura = novaCultura(propriedadeId, TipoMedida.UNIDADE, unidadeGeral("unidade").id).copy(nome = "Coentro")

        assertEquals(ResultadoOperacao.ValorInvalido, repositorio.salvarComUnidadePropria(cultura, "maço", 0.0))
        assertEquals(ResultadoOperacao.ValorInvalido, repositorio.salvarComUnidadePropria(cultura, "maço", -2.0))
        assertEquals(ResultadoOperacao.NomeObrigatorio, repositorio.salvarComUnidadePropria(cultura, "  ", 6.0))
        assertTrue(repositorio.listarDaPropriedade(propriedadeId).isEmpty())
    }

    @Test
    fun culturaExistentePassaAUsarUnidadePropriaNova() = runTest {
        val propriedadeId = criarPropriedade()
        val id = criarCultura(propriedadeId, "Banana", TipoMedida.UNIDADE, "unidade")

        repositorio.salvarComUnidadePropria(repositorio.buscar(id)!!, "cacho", 12.0)

        val padrao = banco.unidadeMedidaDao().buscarPorId(repositorio.buscar(id)!!.unidadePadraoId)!!
        assertEquals("cacho", padrao.nome)
        assertEquals(id, padrao.culturaId)
    }

    private fun novaCultura(propriedadeId: Long, tipo: TipoMedida, unidadeId: Long) =
        br.edu.ifba.gestaorural.data.local.entity.Cultura(
            propriedadeId = propriedadeId, nome = "Teste", tipoMedida = tipo, unidadePadraoId = unidadeId,
        )

    private suspend fun colher(
        culturaId: Long,
        unidadeId: Long,
        quantidade: Double,
        quantidadeBase: Double = quantidade,
        data: LocalDate = hoje,
    ) {
        banco.colheitaDao().inserir(
            Colheita(culturaId = culturaId, unidadeId = unidadeId, data = data, quantidade = quantidade, quantidadeBase = quantidadeBase)
        )
    }

    @Test
    fun propriedadeSemCulturasEstaNoPrimeiroUso() = runTest {
        assertFalse(repositorio.observarPossuiCulturas(criarPropriedade()).first())
    }

    @Test
    fun propriedadeComCulturaInativaJaPossuiCulturas() = runTest {
        val propriedadeId = criarPropriedade()
        val alface = criarCultura(propriedadeId)
        assertTrue(repositorio.observarPossuiCulturas(propriedadeId).first())
        repositorio.definirAtiva(alface, false)
        assertTrue(repositorio.observarPossuiCulturas(propriedadeId).first())
    }

    @Test
    fun culturaDeOutraPropriedadeNaoConta() = runTest {
        criarCultura(criarPropriedade("Sítio A"))
        assertFalse(repositorio.observarPossuiCulturas(criarPropriedade("Sítio B")).first())
    }
}
