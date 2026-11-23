package br.edu.ifba.gestaorural.util

import java.text.DecimalFormat

/** Leitura e exibição de quantidades (ex.: "2,5" kg). */
object FormatacaoQuantidade {

    /** "2,5" → 2.5; "1.000" → 1000.0. Nulo se inválido. */
    fun lerQuantidade(texto: String): Double? = NumeroBrasileiro.lerDecimal(texto)?.toDouble()

    /** 1234.5 → "1.234,5"; 200.0 → "200". Até [casasDecimais] casas, sem zeros à direita. */
    fun formatar(valor: Double, casasDecimais: Int = 2): String {
        val padrao = if (casasDecimais > 0) "#,##0." + "#".repeat(casasDecimais) else "#,##0"
        return DecimalFormat(padrao, NumeroBrasileiro.SIMBOLOS).format(valor)
    }
}
