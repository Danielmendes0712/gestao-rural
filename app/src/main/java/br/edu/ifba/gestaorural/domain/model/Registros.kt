package br.edu.ifba.gestaorural.domain.model

import java.time.LocalDate

/*
 * Dados mínimos que as regras de cálculo recebem.
 * Mantêm a camada domain independente das entidades do Room.
 */

data class RegistroColheita(
    val culturaId: Long,
    val data: LocalDate,
    val quantidadeBase: Double,
)

data class RegistroVenda(
    val culturaId: Long,
    val data: LocalDate,
    val quantidadeBase: Double,
    val valorTotalCentavos: Long,
)

/** [culturaId] nulo indica gasto geral da propriedade. */
data class RegistroGasto(
    val culturaId: Long?,
    val data: LocalDate,
    val categoria: CategoriaGasto,
    val valorCentavos: Long,
)
