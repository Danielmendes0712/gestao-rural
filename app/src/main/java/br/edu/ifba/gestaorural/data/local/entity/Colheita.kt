package br.edu.ifba.gestaorural.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(
    tableName = "colheita",
    foreignKeys = [
        ForeignKey(
            entity = Cultura::class,
            parentColumns = ["id"],
            childColumns = ["culturaId"],
            onDelete = ForeignKey.RESTRICT,
        ),
        ForeignKey(
            entity = UnidadeMedida::class,
            parentColumns = ["id"],
            childColumns = ["unidadeId"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [Index("culturaId"), Index("unidadeId"), Index("data")],
)
data class Colheita(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val culturaId: Long,
    val unidadeId: Long,
    val data: LocalDate,
    /** Na unidade informada. */
    val quantidade: Double,
    /** quantidade × fatorParaBase, calculada ao salvar. */
    val quantidadeBase: Double,
)
