package br.edu.ifba.gestaorural.util

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.format.ResolverStyle

/** Datas no formato dd/MM/aaaa (RNF05). */
object FormatacaoData {

    private val formato: DateTimeFormatter =
        DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT)

    private val formatoMes: DateTimeFormatter =
        DateTimeFormatter.ofPattern("MMMM 'de' uuuu", NumeroBrasileiro.LOCALE)

    fun formatar(data: LocalDate): String = data.format(formato)

    /** 2026-11-23 → "Novembro de 2026". */
    fun formatarMes(data: LocalDate): String =
        data.format(formatoMes).replaceFirstChar { it.titlecase(NumeroBrasileiro.LOCALE) }

    /** "23/11/2026" → LocalDate. Nulo se inválida (ex.: "31/02/2026"). */
    fun ler(texto: String): LocalDate? = try {
        LocalDate.parse(texto.trim(), formato)
    } catch (e: DateTimeParseException) {
        null
    }
}
