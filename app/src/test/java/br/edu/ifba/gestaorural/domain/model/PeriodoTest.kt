package br.edu.ifba.gestaorural.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class PeriodoTest {

    @Test
    fun mesDeVaiDoPrimeiroAoUltimoDia() {
        assertEquals(
            Periodo(LocalDate.of(2026, 2, 1), LocalDate.of(2026, 2, 28)),
            Periodo.mesDe(LocalDate.of(2026, 2, 17)),
        )
        assertEquals(LocalDate.of(2028, 2, 29), Periodo.mesDe(LocalDate.of(2028, 2, 3)).fim) // bissexto
    }

    @Test
    fun contemIncluiOsLimites() {
        val novembro = Periodo.mesDe(LocalDate.of(2026, 11, 23))
        assertTrue(novembro.contem(LocalDate.of(2026, 11, 1)))
        assertTrue(novembro.contem(LocalDate.of(2026, 11, 30)))
        assertFalse(novembro.contem(LocalDate.of(2026, 12, 1)))
    }

    @Test
    fun fimAntesDoInicioERejeitado() {
        assertThrows(IllegalArgumentException::class.java) {
            Periodo(LocalDate.of(2026, 11, 2), LocalDate.of(2026, 11, 1))
        }
    }
}
