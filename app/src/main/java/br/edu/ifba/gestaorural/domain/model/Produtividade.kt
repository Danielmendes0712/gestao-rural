package br.edu.ifba.gestaorural.domain.model

/** Produtividade expressa na unidade padrão da cultura (ex.: kg por hectare, maços por tarefa). */
data class Produtividade(
    val porHectare: Double,
    val porTarefa: Double,
)
