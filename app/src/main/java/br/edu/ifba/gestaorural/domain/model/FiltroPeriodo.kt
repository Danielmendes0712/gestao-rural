package br.edu.ifba.gestaorural.domain.model

import java.time.LocalDate

/** Opções de período da tela de relatórios (seção 8.6). */
enum class FiltroPeriodo {
    MES_ATUAL,
    MES_ANTERIOR,

    /** Mês atual e os dois anteriores, do primeiro ao último dia. */
    ULTIMOS_3_MESES,

    /** De 1º de janeiro a 31 de dezembro do ano corrente. */
    ANO_ATUAL,
    PERSONALIZADO;

    /** Período correspondente ao filtro. [personalizado] só é usado em [PERSONALIZADO]. */
    fun periodo(hoje: LocalDate, personalizado: Periodo? = null): Periodo = when (this) {
        MES_ATUAL -> Periodo.mesDe(hoje)
        MES_ANTERIOR -> Periodo.mesDe(hoje).mesAnterior()
        ULTIMOS_3_MESES -> Periodo(Periodo.mesDe(hoje.minusMonths(2)).inicio, Periodo.mesDe(hoje).fim)
        ANO_ATUAL -> Periodo(hoje.withDayOfYear(1), LocalDate.of(hoje.year, 12, 31))
        PERSONALIZADO -> personalizado ?: Periodo.mesDe(hoje)
    }
}
