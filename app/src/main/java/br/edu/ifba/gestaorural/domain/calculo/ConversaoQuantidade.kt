package br.edu.ifba.gestaorural.domain.calculo

import br.edu.ifba.gestaorural.domain.model.TipoMedida
import br.edu.ifba.gestaorural.domain.model.UnidadeIncompativelException

/**
 * Conversão de quantidades entre unidades (regras 1 e 2 da especificação).
 * O fator de uma unidade diz quantas unidades base (grama ou unidade) cabem nela.
 */
object ConversaoQuantidade {

    /** quantidadeBase = quantidade × fatorParaBase */
    fun paraBase(quantidade: Double, fatorParaBase: Double): Double {
        validarFator(fatorParaBase)
        return quantidade * fatorParaBase
    }

    /** quantidade = quantidadeBase ÷ fatorParaBase da unidade de exibição */
    fun daBase(quantidadeBase: Double, fatorParaBase: Double): Double {
        validarFator(fatorParaBase)
        return quantidadeBase / fatorParaBase
    }

    /** Converte direto de uma unidade para outra do mesmo tipo (ex.: arroba → kg). */
    fun converter(quantidade: Double, fatorOrigem: Double, fatorDestino: Double): Double =
        daBase(paraBase(quantidade, fatorOrigem), fatorDestino)

    /** Garante que a unidade tem o mesmo tipo de medida da cultura. */
    fun validarTipo(tipoCultura: TipoMedida, tipoUnidade: TipoMedida) {
        if (tipoCultura != tipoUnidade) throw UnidadeIncompativelException(tipoCultura, tipoUnidade)
    }

    fun validarFator(fatorParaBase: Double) {
        require(fatorParaBase > 0.0) { "O fator de conversão deve ser maior que zero" }
    }
}
