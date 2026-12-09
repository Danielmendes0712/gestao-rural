package br.edu.ifba.gestaorural.util

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import kotlin.math.abs

/** Leitura e exibição de quantidades (ex.: "2,5" kg). */
object FormatacaoQuantidade {

    /** "2,5" → 2.5; "1.000" → 1000.0. Nulo se inválido. */
    fun lerQuantidade(texto: String): Double? = NumeroBrasileiro.lerDecimal(texto)?.toDouble()

    /** 1234.5 → "1.234,5"; 200.0 → "200". Até [casasDecimais] casas, sem zeros à direita. */
    fun formatar(valor: Double, casasDecimais: Int = 2): String {
        val padrao = if (casasDecimais > 0) "#,##0." + "#".repeat(casasDecimais) else "#,##0"
        return DecimalFormat(padrao, NumeroBrasileiro.SIMBOLOS).format(valor)
    }

    /** 80.0 + "maço" → "80 maços"; 1.0 + "maço" → "1 maço". Sem unidade, só o número. */
    fun formatarComUnidade(valor: Double, unidade: String?, casasDecimais: Int = 2): String =
        listOfNotNull(formatar(valor, casasDecimais), unidade?.let { concordar(it, valor, casasDecimais) })
            .joinToString(" ")

    /**
     * Unidade exibida ao lado do campo de quantidade, concordando com o que já foi digitado
     * ("50" → "maços"). Enquanto o campo está vazio ou inválido, fica o nome cadastrado.
     */
    fun sufixoDoCampo(unidade: String, textoQuantidade: String): String =
        lerQuantidade(textoQuantidade)?.let { concordar(unidade, it, CASAS_DO_CAMPO) } ?: unidade

    /**
     * Põe o nome da unidade no plural quando a quantidade pede.
     * O singular vale de 1 até menos de 2 ("1,5 quilo"), como na norma do português.
     * A decisão usa o número já arredondado para não exibir "2 maço" quando o valor é 1,999.
     */
    fun concordar(unidade: String, valor: Double, casasDecimais: Int = 2): String {
        val exibido = BigDecimal.valueOf(abs(valor)).setScale(casasDecimais, RoundingMode.HALF_EVEN)
        val singular = exibido >= BigDecimal.ONE && exibido < BigDecimal(2)
        return if (singular) unidade else pluralizar(unidade)
    }

    /** Só a primeira palavra muda: "quilo (kg)" → "quilos (kg)"; "saco de 20 kg" → "sacos de 20 kg". */
    fun pluralizar(unidade: String): String {
        val fim = unidade.indexOfFirst { it == ' ' || it == '(' }.let { if (it < 0) unidade.length else it }
        return pluralDaPalavra(unidade.substring(0, fim)) + unidade.substring(fim)
    }

    // Siglas ("kg", "g") e terminações sem regra simples ficam como estão: melhor sem plural que errado.
    private fun pluralDaPalavra(palavra: String): String {
        val minuscula = palavra.lowercase()
        if (minuscula.length < 2) return palavra
        val (corte, sufixo) = when {
            minuscula.endsWith("ão") -> 2 to "ões"
            minuscula.last() in VOGAIS -> 0 to "s"
            minuscula.last() == 'r' || minuscula.last() == 'z' -> 0 to "es"
            minuscula.last() == 'm' -> 1 to "ns"
            minuscula.endsWith("il") -> 1 to "s"
            minuscula.last() == 'l' -> 1 to "is"
            else -> return palavra
        }
        val maiuscula = palavra == palavra.uppercase()
        return palavra.dropLast(corte) + if (maiuscula) sufixo.uppercase() else sufixo
    }

    private const val VOGAIS = "aeiouáéíóúâêôã"

    // O formulário aceita até três casas, as mesmas usadas ao reabrir um lançamento para edição.
    private const val CASAS_DO_CAMPO = 3
}
