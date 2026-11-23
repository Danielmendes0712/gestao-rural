package br.edu.ifba.gestaorural.data.repository

/** Resultado de salvar ou excluir um cadastro. A tela converte cada caso em mensagem. */
sealed interface ResultadoOperacao {
    data class Sucesso(val id: Long = 0) : ResultadoOperacao
    data object NomeObrigatorio : ResultadoOperacao
    data object ValorInvalido : ResultadoOperacao
    data object QuantidadeInvalida : ResultadoOperacao
    data object UnidadeIncompativel : ResultadoOperacao
    data object TipoNaoPodeMudar : ResultadoOperacao
    /** Registro com vínculos (lançamentos, cultura usando a unidade etc.). */
    data object EmUso : ResultadoOperacao
    data object NaoEncontrado : ResultadoOperacao
}
