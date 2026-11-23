package br.edu.ifba.gestaorural.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import br.edu.ifba.gestaorural.domain.model.TipoMedida

/**
 * Unidade de medida. [culturaId] nulo = unidade geral; preenchido = unidade própria da cultura.
 * [fatorParaBase] = quantas unidades base (grama ou unidade) cabem em 1 desta unidade.
 */
@Entity(
    tableName = "unidade_medida",
    foreignKeys = [
        ForeignKey(
            entity = Cultura::class,
            parentColumns = ["id"],
            childColumns = ["culturaId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("culturaId")],
)
data class UnidadeMedida(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val culturaId: Long? = null,
    val nome: String,
    val tipoMedida: TipoMedida,
    val fatorParaBase: Double,
)
