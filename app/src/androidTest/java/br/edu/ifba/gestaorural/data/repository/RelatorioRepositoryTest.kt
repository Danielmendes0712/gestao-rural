package br.edu.ifba.gestaorural.data.repository

import androidx.test.ext.junit.runners.AndroidJUnit4
import br.edu.ifba.gestaorural.data.local.BancoEmMemoriaTeste
import br.edu.ifba.gestaorural.data.local.entity.Area
import br.edu.ifba.gestaorural.domain.calculo.ConversaoArea
import br.edu.ifba.gestaorural.domain.model.CategoriaGasto
import br.edu.ifba.gestaorural.domain.model.FiltroPeriodo
import br.edu.ifba.gestaorural.domain.model.TipoMedida
import br.edu.ifba.gestaorural.domain.model.UnidadeArea
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class RelatorioRepositoryTest : BancoEmMemoriaTeste() {

    private val hoje = LocalDate.of(2026, 11, 23)

    /** Cenário 10.1 lançado no banco e lido pelo relatório. */
    @Test
    fun cenarioDeExemploPeloBanco() = runTest {
        val propriedadeId = criarPropriedade()
        val horta = banco.areaDao().inserir(
            Area(propriedadeId = propriedadeId, nome = "Horta", tamanhoM2 = ConversaoArea.paraM2(1.0, UnidadeArea.TAREFA))
        )
        val alface = criarCultura(propriedadeId, "Alface", TipoMedida.UNIDADE, "maço", areaId = horta)
        val lancamentos = LancamentoRepository(banco)
        val maco = unidadeGeral("maço").id
        lancamentos.salvarColheita(0, alface, maco, hoje.withDayOfMonth(5), 120.0)
        lancamentos.salvarColheita(0, alface, maco, hoje.withDayOfMonth(19), 80.0)
        lancamentos.salvarVenda(0, alface, maco, hoje.withDayOfMonth(20), 150.0, 30_000)
        lancamentos.salvarGasto(0, propriedadeId, alface, null, hoje.withDayOfMonth(2), CategoriaGasto.INSUMOS, null, 6_000)
        lancamentos.salvarGasto(0, propriedadeId, null, null, hoje.withDayOfMonth(10), CategoriaGasto.ENERGIA, null, 9_000)

        val relatorio = RelatorioRepository(banco).observar(propriedadeId, FiltroPeriodo.MES_ATUAL.periodo(hoje)).first()
        val cultura = relatorio.culturas.single()
        assertEquals("maço", cultura.unidadePadraoNome)
        assertEquals(200.0, cultura.producao, 0.0)
        assertEquals(200.0, cultura.produtividade!!.porTarefa, 1e-9)
        assertEquals(459.1, cultura.produtividade!!.porHectare, 0.05)
        assertEquals(24_000L, cultura.resultadoCentavos)
        assertEquals(200L, cultura.precoMedioCentavos)
        assertEquals(15_000L, relatorio.propriedade.resultadoCentavos)

        // No mês anterior não há movimento: tudo zerado e sem preço médio.
        val outubro = RelatorioRepository(banco).observar(propriedadeId, FiltroPeriodo.MES_ANTERIOR.periodo(hoje)).first()
        assertEquals(0.0, outubro.culturas.single().producao, 0.0)
        assertNull(outubro.culturas.single().precoMedioCentavos)
        assertEquals(0L, outubro.propriedade.resultadoCentavos)
    }

    @Test
    fun areaSemTamanhoNaoTemProdutividade() = runTest {
        val propriedadeId = criarPropriedade()
        val roca = banco.areaDao().inserir(Area(propriedadeId = propriedadeId, nome = "Roça", tamanhoM2 = null))
        val mandioca = criarCultura(propriedadeId, "Mandioca", TipoMedida.MASSA, "quilo (kg)", areaId = roca)
        LancamentoRepository(banco).salvarColheita(0, mandioca, unidadeGeral("arroba").id, hoje, 2.0)

        val cultura = RelatorioRepository(banco).observar(propriedadeId, FiltroPeriodo.MES_ATUAL.periodo(hoje)).first().culturas.single()
        assertEquals(30.0, cultura.producao, 1e-9) // 2 arrobas = 30 kg
        assertNull(cultura.produtividade)
    }
}
