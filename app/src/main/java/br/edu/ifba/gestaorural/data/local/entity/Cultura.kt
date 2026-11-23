package br.edu.ifba.gestaorural.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import br.edu.ifba.gestaorural.domain.model.TipoMedida

/**
 * Cultura cultivada na propriedade.
 *
 * A unidade padrão usa NO_ACTION (checada ao fim do comando) em vez de RESTRICT: assim,
 * ao excluir uma cultura sem registros, as unidades próprias dela podem ser removidas
 * em cascata junto, mas uma unidade em uso continua sem poder ser excluída sozinha.
 */
@Entity(
    tableName = "cultura",
    foreignKeys = [
        ForeignKey(
            entity = Propriedade::class,
            parentColumns = ["id"],
            childColumns = ["propriedadeId"],
            onDelete = ForeignKey.RESTRICT,
        ),
        ForeignKey(
            entity = Area::class,
            parentColumns = ["id"],
            childColumns = ["areaId"],
            onDelete = ForeignKey.SET_NULL,
        ),
        ForeignKey(
            entity = UnidadeMedida::class,
            parentColumns = ["id"],
            childColumns = ["unidadePadraoId"],
            onDelete = ForeignKey.NO_ACTION,
        ),
    ],
    indices = [Index("propriedadeId"), Index("areaId"), Index("unidadePadraoId")],
)
data class Cultura(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val propriedadeId: Long,
    val areaId: Long? = null,
    val nome: String,
    val tipoMedida: TipoMedida,
    val unidadePadraoId: Long,
    val ativa: Boolean = true,
)
