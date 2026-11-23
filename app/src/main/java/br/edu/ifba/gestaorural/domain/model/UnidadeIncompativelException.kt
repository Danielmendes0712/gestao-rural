package br.edu.ifba.gestaorural.domain.model

/**
 * Lançada quando se tenta usar uma unidade de tipo diferente do tipo da cultura
 * (ex.: "dúzia" numa cultura medida em massa). A tela converte em mensagem amigável.
 */
class UnidadeIncompativelException(
    val tipoCultura: TipoMedida,
    val tipoUnidade: TipoMedida,
) : IllegalArgumentException(
    "Unidade do tipo $tipoUnidade não pode ser usada numa cultura do tipo $tipoCultura"
)
