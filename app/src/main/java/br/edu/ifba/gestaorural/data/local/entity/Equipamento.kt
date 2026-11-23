package br.edu.ifba.gestaorural.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(
    tableName = "equipamento",
    foreignKeys = [
        ForeignKey(
            entity = Propriedade::class,
            parentColumns = ["id"],
            childColumns = ["propriedadeId"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [Index("propriedadeId"), Index("proximaManutencao")],
)
data class Equipamento(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val propriedadeId: Long,
    val nome: String,
    /** Ex.: "bomba d'água", "roçadeira". */
    val tipo: String = "",
    val dataAquisicao: LocalDate? = null,
    val proximaManutencao: LocalDate? = null,
)
