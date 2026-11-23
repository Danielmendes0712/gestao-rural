package br.edu.ifba.gestaorural.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import br.edu.ifba.gestaorural.domain.model.UnidadeArea

@Entity(tableName = "propriedade")
data class Propriedade(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nome: String,
    /** Sempre em m². */
    val areaTotalM2: Double? = null,
    val unidadeAreaPreferida: UnidadeArea = UnidadeArea.TAREFA,
)
