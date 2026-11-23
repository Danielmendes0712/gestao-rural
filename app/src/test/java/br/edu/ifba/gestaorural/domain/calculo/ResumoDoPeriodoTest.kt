package br.edu.ifba.gestaorural.domain.calculo

import br.edu.ifba.gestaorural.domain.model.CategoriaGasto
import br.edu.ifba.gestaorural.domain.model.Periodo
import br.edu.ifba.gestaorural.domain.model.RegistroGasto
import br.edu.ifba.gestaorural.domain.model.RegistroVenda
import br.edu.ifba.gestaorural.domain.model.ResumoFinanceiro
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

/** Cartões Recebido / Gasto / Resultado da tela inicial. */
class ResumoDoPeriodoTest {

    private val novembro = Periodo.mesDe(LocalDate.of(2026, 11, 1))
    private fun dia(d: Int, mes: Int = 11) = LocalDate.of(2026, mes, d)

    @Test
    fun cenarioDeExemploDaEspecificacao() {
        val vendas = listOf(RegistroVenda(1, dia(20), 150.0, 30_000))
        val gastos = listOf(
            RegistroGasto(1, dia(2), CategoriaGasto.INSUMOS, 6_000),
            RegistroGasto(null, dia(10), CategoriaGasto.ENERGIA, 9_000),
        )
        assertEquals(ResumoFinanceiro(30_000, 15_000, 15_000), Indicadores.resumoDoPeriodo(vendas, gastos, novembro))
    }

    @Test
    fun resultadoNegativoEForaDoPeriodoIgnorado() {
        val vendas = listOf(RegistroVenda(1, dia(5), 10.0, 5_000), RegistroVenda(1, dia(1, 12), 10.0, 99_000))
        val gastos = listOf(RegistroGasto(null, dia(30), CategoriaGasto.MAO_DE_OBRA, 12_000))
        assertEquals(ResumoFinanceiro(5_000, 12_000, -7_000), Indicadores.resumoDoPeriodo(vendas, gastos, novembro))
    }

    @Test
    fun mesSemLancamentosEZero() {
        assertEquals(ResumoFinanceiro(0, 0, 0), Indicadores.resumoDoPeriodo(emptyList(), emptyList(), novembro))
    }
}
