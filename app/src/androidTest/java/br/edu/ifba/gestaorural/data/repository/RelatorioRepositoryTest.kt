package br.edu.ifba.gestaorural.data.repository

import androidx.test.ext.junit.runners.AndroidJUnit4
import br.edu.ifba.gestaorural.data.local.BancoEmMemoriaTeste
import br.edu.ifba.gestaorural.data.local.entity.Area
import br.edu.ifba.gestaorural.data.local.entity.Cultura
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
        val maco = macoDa(alface).id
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

    /**
     * Três culturas, cada uma com unidades diferentes, no mesmo mês. O maço da Alface vale 6 unidades
     * e o cacho da Banana, 12: a produção de cada uma é convertida para a sua própria unidade padrão.
     * A Alface, sem vendas, tem resultado negativo e não tem preço médio.
     */
    @Test
    fun variasCulturasComUnidadesDiferentes() = runTest {
        val propriedadeId = criarPropriedade()
        val culturas = CulturaRepository(banco)
        val lancamentos = LancamentoRepository(banco)
        /** Sem [fator], a unidade é geral; com ele, é criada como unidade própria da cultura. */
        suspend fun criar(nome: String, tipo: TipoMedida, unidade: String, fator: Double? = null): Long {
            val geral = if (fator == null) unidade else "unidade"
            val cultura = Cultura(
                propriedadeId = propriedadeId, nome = nome, tipoMedida = tipo, unidadePadraoId = unidadeGeral(geral).id,
            )
            val r = if (fator == null) culturas.salvar(cultura) else culturas.salvarComUnidadePropria(cultura, unidade, fator)
            return (r as ResultadoOperacao.Sucesso).id
        }
        suspend fun padrao(culturaId: Long): Long = culturas.buscar(culturaId)!!.unidadePadraoId
        val alface = criar("Alface", TipoMedida.UNIDADE, "maço", 6.0)
        val banana = criar("Banana", TipoMedida.UNIDADE, "cacho", 12.0)
        val milho = criar("Milho", TipoMedida.MASSA, "quilo (kg)")
        val unidade = unidadeGeral("unidade").id

        lancamentos.salvarColheita(0, alface, padrao(alface), hoje, 10.0)   // 60 unidades
        lancamentos.salvarColheita(0, alface, unidade, hoje, 12.0)          // 12 unidades -> 72 = 12 maços
        lancamentos.salvarColheita(0, banana, padrao(banana), hoje, 2.0)    // 24 unidades
        lancamentos.salvarColheita(0, banana, unidade, hoje, 6.0)           // 6 unidades -> 30 = 2,5 cachos
        lancamentos.salvarColheita(0, milho, unidadeGeral("arroba").id, hoje, 2.0) // 30 kg
        lancamentos.salvarColheita(0, milho, padrao(milho), hoje, 10.0)     // 10 kg -> 40 kg
        lancamentos.salvarVenda(0, banana, padrao(banana), hoje, 2.0, 4_000)
        lancamentos.salvarVenda(0, milho, padrao(milho), hoje, 40.0, 8_000)
        lancamentos.salvarGasto(0, propriedadeId, alface, null, hoje, CategoriaGasto.INSUMOS, null, 3_000)
        lancamentos.salvarGasto(0, propriedadeId, banana, null, hoje, CategoriaGasto.INSUMOS, null, 5_000)
        lancamentos.salvarGasto(0, propriedadeId, null, null, hoje, CategoriaGasto.ENERGIA, null, 1_000)

        val relatorio = RelatorioRepository(banco).observar(propriedadeId, FiltroPeriodo.MES_ATUAL.periodo(hoje)).first()
        val porNome = relatorio.culturas.associateBy { it.nome }

        porNome.getValue("Alface").let {
            assertEquals("maço", it.unidadePadraoNome)
            assertEquals(12.0, it.producao, 1e-9)
            assertEquals(-3_000L, it.resultadoCentavos)
            assertNull(it.precoMedioCentavos)
        }
        porNome.getValue("Banana").let {
            assertEquals("cacho", it.unidadePadraoNome)
            assertEquals(2.5, it.producao, 1e-9)
            assertEquals(-1_000L, it.resultadoCentavos)
            assertEquals(2_000L, it.precoMedioCentavos) // R$ 40,00 / 2 cachos
        }
        porNome.getValue("Milho").let {
            assertEquals(40.0, it.producao, 1e-9)
            assertEquals(8_000L, it.resultadoCentavos)
            assertEquals(200L, it.precoMedioCentavos) // R$ 2,00 por kg
        }
        assertEquals(12_000L, relatorio.propriedade.receitaCentavos)
        assertEquals(9_000L, relatorio.propriedade.gastoTotalCentavos)
        assertEquals(3_000L, relatorio.propriedade.resultadoCentavos)
    }
}
