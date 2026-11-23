package br.edu.ifba.gestaorural.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import br.edu.ifba.gestaorural.domain.model.CategoriaGasto
import java.time.LocalDate

/** Gasto da propriedade. [culturaId] nulo = gasto geral; preenchido = gasto direto da cultura. */
@Entity(
    tableName = "gasto",
    foreignKeys = [
        ForeignKey(
            entity = Propriedade::class,
            parentColumns = ["id"],
            childColumns = ["propriedadeId"],
            onDelete = ForeignKey.RESTRICT,
        ),
        ForeignKey(
            entity = Cultura::class,
            parentColumns = ["id"],
            childColumns = ["culturaId"],
            onDelete = ForeignKey.RESTRICT,
        ),
        ForeignKey(
            entity = Equipamento::class,
            parentColumns = ["id"],
            childColumns = ["equipamentoId"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [
        Index("propriedadeId"), Index("culturaId"), Index("equipamentoId"), Index("data"),
    ],
)
data class Gasto(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val propriedadeId: Long,
    val culturaId: Long? = null,
    val equipamentoId: Long? = null,
    val data: LocalDate,
    val categoria: CategoriaGasto,
    val descricao: String? = null,
    val valorCentavos: Long,
)
