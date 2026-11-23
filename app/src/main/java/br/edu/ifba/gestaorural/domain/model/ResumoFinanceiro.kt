package br.edu.ifba.gestaorural.domain.model

/** Resumo financeiro de um período (cartões da tela inicial). Valores em centavos. */
data class ResumoFinanceiro(
    val recebidoCentavos: Long,
    val gastoCentavos: Long,
    val resultadoCentavos: Long,
)
