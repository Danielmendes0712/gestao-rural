package br.edu.ifba.gestaorural.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(
    tableName = "venda",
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
data class Venda(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val culturaId: Long,
    val unidadeId: Long,
    val data: LocalDate,
    val quantidade: Double,
    val quantidadeBase: Double,
    val valorTotalCentavos: Long,
)
