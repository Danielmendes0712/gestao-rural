package br.edu.ifba.gestaorural.data.repository

import androidx.test.ext.junit.runners.AndroidJUnit4
import br.edu.ifba.gestaorural.data.local.BancoEmMemoriaTeste
import br.edu.ifba.gestaorural.data.local.entity.Area
import br.edu.ifba.gestaorural.data.local.entity.UnidadeMedida
import br.edu.ifba.gestaorural.domain.calculo.ConversaoArea
import br.edu.ifba.gestaorural.domain.model.CategoriaGasto
import br.edu.ifba.gestaorural.domain.model.Periodo
import br.edu.ifba.gestaorural.domain.model.ResumoFinanceiro
import br.edu.ifba.gestaorural.domain.model.TipoLancamento
import br.edu.ifba.gestaorural.domain.model.TipoMedida
import br.edu.ifba.gestaorural.domain.model.UnidadeArea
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
class LancamentoRepositoryTest : BancoEmMemoriaTeste() {

    private lateinit var repositorio: LancamentoRepository
    private val hoje = LocalDate.of(2026, 11, 23)
    private val novembro = Periodo.mesDe(hoje)

    @Before
    fun criarRepositorio() {
        repositorio = LancamentoRepository(banco)
    }

    @Test
    fun colheitaEmArrobaEGravadaEmGramas() = runTest {
        val culturaId = criarCultura(criarPropriedade(), "Mandioca", TipoMedida.MASSA, "quilo (kg)")
        val r = repositorio.salvarColheita(0, culturaId, unidadeGeral("arroba").id, hoje, 2.0)
        val colheita = repositorio.buscarColheita((r as ResultadoOperacao.Sucesso).id)!!
        assertEquals(2.0, colheita.quantidade, 0.0)
        assertEquals(30_000.0, colheita.quantidadeBase, 0.0)
    }

    @Test
    fun unidadeIncompativelEQuantidadeZeroSaoRejeitadas() = runTest {
        val propriedadeId = criarPropriedade()
        val mandioca = criarCultura(propriedadeId, "Mandioca", TipoMedida.MASSA, "quilo (kg)")
        assertEquals(
            ResultadoOperacao.UnidadeIncompativel,
            repositorio.salvarColheita(0, mandioca, unidadeGeral("dúzia").id, hoje, 1.0),
        )
        assertEquals(
            ResultadoOperacao.QuantidadeInvalida,
            repositorio.salvarColheita(0, mandioca, unidadeGeral("arroba").id, hoje, 0.0),
        )
        // unidade própria de outra cultura também não serve
        val banana = criarCultura(propriedadeId, "Banana", TipoMedida.UNIDADE, "unidade")
        val alface = criarCultura(propriedadeId, "Alface", TipoMedida.UNIDADE, "maço")
        val cacho = banco.unidadeMedidaDao().inserir(
            UnidadeMedida(culturaId = banana, nome = "cacho", tipoMedida = TipoMedida.UNIDADE, fatorParaBase = 1.0)
        )
        assertEquals(ResultadoOperacao.UnidadeIncompativel, repositorio.salvarColheita(0, alface, cacho, hoje, 3.0))
    }

    @Test
    fun vendaSemValorERejeitada() = runTest {
        val alface = criarCultura(criarPropriedade())
        assertEquals(
            ResultadoOperacao.ValorInvalido,
            repositorio.salvarVenda(0, alface, macoDa(alface).id, hoje, 10.0, 0),
        )
    }

    /** Quantidades e valores negativos, gasto zerado e gasto de cultura inexistente não são gravados. */
    @Test
    fun valoresInvalidosSaoRejeitados() = runTest {
        val propriedadeId = criarPropriedade()
        val alface = criarCultura(propriedadeId)
        val maco = macoDa(alface).id

        assertEquals(ResultadoOperacao.QuantidadeInvalida, repositorio.salvarColheita(0, alface, maco, hoje, -5.0))
        assertEquals(ResultadoOperacao.QuantidadeInvalida, repositorio.salvarVenda(0, alface, maco, hoje, -1.0, 1_000))
        assertEquals(ResultadoOperacao.ValorInvalido, repositorio.salvarVenda(0, alface, maco, hoje, 10.0, -1_000))
        assertEquals(
            ResultadoOperacao.ValorInvalido,
            repositorio.salvarGasto(0, propriedadeId, null, null, hoje, CategoriaGasto.ENERGIA, null, 0),
        )
        assertEquals(
            ResultadoOperacao.ValorInvalido,
            repositorio.salvarGasto(0, propriedadeId, null, null, hoje, CategoriaGasto.ENERGIA, null, -500),
        )
        assertEquals(
            ResultadoOperacao.NaoEncontrado,
            repositorio.salvarGasto(0, propriedadeId, 999, null, hoje, CategoriaGasto.INSUMOS, null, 500),
        )
        assertEquals(ResumoFinanceiro(0, 0, 0), repositorio.observarResumo(novembro).first())
    }

    @Test
    fun edicaoRecalculaAQuantidadeBase() = runTest {
        val ovos = criarCultura(criarPropriedade(), "Ovos", TipoMedida.UNIDADE, "dúzia")
        val id = (repositorio.salvarVenda(0, ovos, unidadeGeral("dúzia").id, hoje, 2.0, 2_000) as ResultadoOperacao.Sucesso).id
        assertEquals(24.0, repositorio.buscarVenda(id)!!.quantidadeBase, 0.0)

        repositorio.salvarVenda(id, ovos, unidadeGeral("cento").id, hoje, 1.0, 9_000)
        val editada = repositorio.buscarVenda(id)!!
        assertEquals(100.0, editada.quantidadeBase, 0.0)
        assertEquals(9_000L, editada.valorTotalCentavos)
    }

    @Test
    fun exclusaoDeLancamento() = runTest {
        val propriedadeId = criarPropriedade()
        val id = (repositorio.salvarGasto(0, propriedadeId, null, null, hoje, CategoriaGasto.AGUA, "  ", 1_500) as ResultadoOperacao.Sucesso).id
        assertNull(repositorio.buscarGasto(id)!!.descricao) // descrição em branco vira nula
        assertTrue(repositorio.excluir(TipoLancamento.GASTO, id) is ResultadoOperacao.Sucesso)
        assertNull(repositorio.buscarGasto(id))
        assertEquals(ResultadoOperacao.NaoEncontrado, repositorio.excluir(TipoLancamento.GASTO, id))
    }

    @Test
    fun exclusaoDesfeitaDevolveOMesmoLancamentoEOResumo() = runTest {
        val propriedadeId = criarPropriedade()
        val alface = criarCultura(propriedadeId)
        val id = (repositorio.salvarVenda(0, alface, macoDa(alface).id, hoje, 150.0, 30_000) as ResultadoOperacao.Sucesso).id
        val original = repositorio.buscarVenda(id)!!
        val resumoAntes = repositorio.observarResumo(novembro).first()

        val apagado = repositorio.excluirGuardando(TipoLancamento.VENDA, id)!!
        assertNull(repositorio.buscarVenda(id))
        assertEquals(ResumoFinanceiro(0, 0, 0), repositorio.observarResumo(novembro).first())

        assertEquals(ResultadoOperacao.Sucesso(id), repositorio.restaurar(apagado))
        assertEquals(original, repositorio.buscarVenda(id))
        assertEquals(resumoAntes, repositorio.observarResumo(novembro).first())
    }

    @Test
    fun colheitaEGastoTambemPodemSerRestaurados() = runTest {
        val propriedadeId = criarPropriedade()
        val alface = criarCultura(propriedadeId)
        val colheita = (repositorio.salvarColheita(0, alface, macoDa(alface).id, hoje, 200.0) as ResultadoOperacao.Sucesso).id
        val gasto = (repositorio.salvarGasto(0, propriedadeId, null, null, hoje, CategoriaGasto.AGUA, null, 1_500) as ResultadoOperacao.Sucesso).id
        val colheitaOriginal = repositorio.buscarColheita(colheita)
        val gastoOriginal = repositorio.buscarGasto(gasto)

        repositorio.restaurar(repositorio.excluirGuardando(TipoLancamento.COLHEITA, colheita)!!)
        repositorio.restaurar(repositorio.excluirGuardando(TipoLancamento.GASTO, gasto)!!)

        assertEquals(colheitaOriginal, repositorio.buscarColheita(colheita))
        assertEquals(gastoOriginal, repositorio.buscarGasto(gasto))
    }

    @Test
    fun excluirGuardandoLancamentoInexistenteDevolveNulo() = runTest {
        assertNull(repositorio.excluirGuardando(TipoLancamento.COLHEITA, 999))
    }

    @Test
    fun restaurarFalhaSeACulturaFoiExcluidaNoMeioTempo() = runTest {
        val propriedadeId = criarPropriedade()
        val alface = criarCultura(propriedadeId)
        val id = (repositorio.salvarColheita(0, alface, macoDa(alface).id, hoje, 10.0) as ResultadoOperacao.Sucesso).id
        val apagado = repositorio.excluirGuardando(TipoLancamento.COLHEITA, id)!!
        // sem lançamentos, a cultura pode ser excluída
        assertTrue(CulturaRepository(banco).excluir(alface) is ResultadoOperacao.Sucesso)

        assertEquals(ResultadoOperacao.EmUso, repositorio.restaurar(apagado))
        assertNull(repositorio.buscarColheita(id))
    }

    /** Cenário 10.1 da especificação, passando pelo banco. */
    @Test
    fun cenarioDeExemploPeloBanco() = runTest {
        val propriedadeId = criarPropriedade()
        val horta = banco.areaDao().inserir(
            Area(propriedadeId = propriedadeId, nome = "Horta", tamanhoM2 = ConversaoArea.paraM2(1.0, UnidadeArea.TAREFA))
        )
        val alface = criarCultura(propriedadeId, "Alface", TipoMedida.UNIDADE, "maço", areaId = horta)
        val maco = macoDa(alface).id

        repositorio.salvarColheita(0, alface, maco, hoje.withDayOfMonth(5), 120.0)
        repositorio.salvarColheita(0, alface, maco, hoje.withDayOfMonth(19), 80.0)
        repositorio.salvarVenda(0, alface, maco, hoje.withDayOfMonth(20), 150.0, 30_000)
        repositorio.salvarGasto(0, propriedadeId, alface, null, hoje.withDayOfMonth(2), CategoriaGasto.INSUMOS, null, 6_000)
        repositorio.salvarGasto(0, propriedadeId, null, null, hoje.withDayOfMonth(10), CategoriaGasto.ENERGIA, null, 9_000)

        assertEquals(ResumoFinanceiro(30_000, 15_000, 15_000), repositorio.observarResumo(novembro).first())

        val lista = repositorio.observarLancamentos(propriedadeId, novembro).first()
        assertEquals(5, lista.size)
        assertEquals(hoje.withDayOfMonth(20), lista.first().data) // mais recente primeiro
        assertEquals(1, lista.count { it.tipo == TipoLancamento.GASTO && it.culturaNome == null })

        val resumoAlface = CulturaRepository(banco).observarResumos(propriedadeId, novembro, false).first().single()
        assertEquals(200.0, resumoAlface.producao, 0.0)

        val daCultura = repositorio.observarDaCultura(alface).first()
        assertEquals(2, daCultura.colheitas.size)
        assertEquals(1, daCultura.vendas.size)
        assertEquals(1, daCultura.gastos.size) // o gasto geral não entra na cultura
    }
}
