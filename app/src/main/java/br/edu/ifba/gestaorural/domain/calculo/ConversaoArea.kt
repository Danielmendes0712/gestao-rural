package br.edu.ifba.gestaorural.domain.calculo

import br.edu.ifba.gestaorural.domain.model.UnidadeArea

/** Conversão de áreas (regra 3 e tabela 6.5 da especificação). */
object ConversaoArea {

    const val M2_POR_HECTARE = 10_000.0

    /**
     * Tamanho da tarefa em m². 4.356 m² é o valor usual na Bahia;
     * para outra região, basta alterar esta constante.
     */
    const val M2_POR_TAREFA = 4_356.0

    fun fatorParaM2(unidade: UnidadeArea): Double = when (unidade) {
        UnidadeArea.METRO_QUADRADO -> 1.0
        UnidadeArea.HECTARE -> M2_POR_HECTARE
        UnidadeArea.TAREFA -> M2_POR_TAREFA
    }

    /** areaM2 = valor × fator */
    fun paraM2(valor: Double, unidade: UnidadeArea): Double = valor * fatorParaM2(unidade)

    fun deM2(areaM2: Double, unidade: UnidadeArea): Double = areaM2 / fatorParaM2(unidade)
}
