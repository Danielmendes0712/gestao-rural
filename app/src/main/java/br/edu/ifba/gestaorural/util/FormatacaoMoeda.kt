package br.edu.ifba.gestaorural.util

import java.math.BigDecimal
import java.text.DecimalFormat
import kotlin.math.absoluteValue

/** Leitura e exibição de valores em dinheiro (RNF05, regras 12 e 13). */
object FormatacaoMoeda {

    /** "12,50" → 1250. Aceita "R$" no início. Nulo se inválido ou com mais de 2 casas. */
    fun lerCentavos(texto: String): Long? {
        val semSimbolo = texto.trim().removePrefix("R$").trim()
        val valor = NumeroBrasileiro.lerDecimal(semSimbolo) ?: return null
        if (valor.stripTrailingZeros().scale() > 2) return null
        return valor.movePointRight(2).longValueExact()
    }

    /** Valor para preencher um campo de edição: 30000 → "300,00" (sem "R$"). */
    fun formatarParaCampo(centavos: Long): String =
        DecimalFormat("#,##0.00", NumeroBrasileiro.SIMBOLOS).format(BigDecimal.valueOf(centavos, 2))

    /** 125000 → "R$ 1.250,00"; -9000 → "-R$ 90,00". */
    fun formatarCentavos(centavos: Long): String {
        val formato = DecimalFormat("#,##0.00", NumeroBrasileiro.SIMBOLOS)
        val texto = formato.format(BigDecimal.valueOf(centavos.absoluteValue, 2))
        return if (centavos < 0) "-R$ $texto" else "R$ $texto"
    }
}
