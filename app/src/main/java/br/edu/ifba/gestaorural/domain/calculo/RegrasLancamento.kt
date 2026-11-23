package br.edu.ifba.gestaorural.domain.calculo

import br.edu.ifba.gestaorural.domain.model.TipoMedida

/** Regras dos lançamentos de colheita, venda e gasto. */
object RegrasLancamento {

    fun quantidadeValida(quantidade: Double?): Boolean = quantidade != null && quantidade > 0.0

    fun valorValido(centavos: Long?): Boolean = centavos != null && centavos > 0

    /**
     * Uma unidade serve para a cultura quando tem o mesmo tipo de medida e é
     * geral ([unidadeCulturaId] nulo) ou própria desta cultura.
     */
    fun unidadeServeParaCultura(
        culturaId: Long,
        tipoCultura: TipoMedida,
        unidadeCulturaId: Long?,
        tipoUnidade: TipoMedida,
    ): Boolean = tipoCultura == tipoUnidade && (unidadeCulturaId == null || unidadeCulturaId == culturaId)

    /**
     * Quantidade na unidade base, gravada junto com o lançamento.
     * Lança [br.edu.ifba.gestaorural.domain.model.UnidadeIncompativelException] se os tipos forem diferentes.
     */
    fun quantidadeBase(
        quantidade: Double,
        fatorParaBase: Double,
        tipoCultura: TipoMedida,
        tipoUnidade: TipoMedida,
    ): Double {
        require(quantidadeValida(quantidade)) { "A quantidade deve ser maior que zero" }
        ConversaoQuantidade.validarTipo(tipoCultura, tipoUnidade)
        return ConversaoQuantidade.paraBase(quantidade, fatorParaBase)
    }
}
