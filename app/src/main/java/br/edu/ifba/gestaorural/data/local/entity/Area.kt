package br.edu.ifba.gestaorural.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** Área interna da propriedade (ex.: "Horta"). Excluída junto com a propriedade. */
@Entity(
    tableName = "area",
    foreignKeys = [
        ForeignKey(
            entity = Propriedade::class,
            parentColumns = ["id"],
            childColumns = ["propriedadeId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("propriedadeId")],
)
data class Area(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val propriedadeId: Long,
    val nome: String,
    /** Sempre em m². */
    val tamanhoM2: Double? = null,
)
