package br.edu.ifba.gestaorural.domain.model

import java.time.LocalDate

/** Intervalo de datas usado nos relatórios. Inclui o primeiro e o último dia. */
data class Periodo(val inicio: LocalDate, val fim: LocalDate) {

    init {
        require(!fim.isBefore(inicio)) { "A data final não pode ser anterior à inicial" }
    }

    fun contem(data: LocalDate): Boolean = !data.isBefore(inicio) && !data.isAfter(fim)

    /** Mês anterior ao mês de [inicio] (usado pelo seletor de mês). */
    fun mesAnterior(): Periodo = mesDe(inicio.minusMonths(1))

    /** Mês seguinte ao mês de [inicio]. */
    fun mesSeguinte(): Periodo = mesDe(inicio.plusMonths(1))

    companion object {
        /** Do primeiro ao último dia do mês da [data]. */
        fun mesDe(data: LocalDate): Periodo =
            Periodo(data.withDayOfMonth(1), data.withDayOfMonth(data.lengthOfMonth()))
    }
}
