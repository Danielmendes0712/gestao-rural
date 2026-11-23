package br.edu.ifba.gestaorural.util

import java.math.BigDecimal
import java.text.DecimalFormatSymbols
import java.util.Locale

/** Leitura de números digitados no formato brasileiro (vírgula decimal, ponto de milhar). */
internal object NumeroBrasileiro {

    val LOCALE: Locale = Locale.forLanguageTag("pt-BR")
    val SIMBOLOS: DecimalFormatSymbols = DecimalFormatSymbols(LOCALE)

    private val comMilhar = Regex("""^\d{1,3}(\.\d{3})+(,\d+)?$""")
    private val semMilhar = Regex("""^\d+(,\d+)?$""")
    private val pontoDecimal = Regex("""^\d+\.\d{1,2}$""")

    /**
     * Aceita "12", "12,5", "1.250,50" e também "12.50" (ponto como decimal,
     * comum em teclados numéricos). Retorna nulo para texto inválido ou negativo.
     */
    fun lerDecimal(texto: String): BigDecimal? {
        val t = texto.trim()
        val normalizado = when {
            semMilhar.matches(t) -> t.replace(",", ".")
            comMilhar.matches(t) -> t.replace(".", "").replace(",", ".")
            pontoDecimal.matches(t) -> t
            else -> return null
        }
        return normalizado.toBigDecimalOrNull()
    }
}
