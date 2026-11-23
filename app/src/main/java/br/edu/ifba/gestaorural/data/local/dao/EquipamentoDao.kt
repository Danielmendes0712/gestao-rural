package br.edu.ifba.gestaorural.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import br.edu.ifba.gestaorural.data.local.entity.Equipamento
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface EquipamentoDao {

    @Insert
    suspend fun inserir(equipamento: Equipamento): Long

    @Update
    suspend fun atualizar(equipamento: Equipamento)

    /** Falha (SQLiteConstraintException) se houver gastos vinculados. */
    @Delete
    suspend fun excluir(equipamento: Equipamento)

    @Query("SELECT * FROM equipamento WHERE id = :id")
    suspend fun buscarPorId(id: Long): Equipamento?

    @Query("SELECT * FROM equipamento WHERE id = :id")
    fun observarPorId(id: Long): Flow<Equipamento?>

    @Query("SELECT EXISTS(SELECT 1 FROM gasto WHERE equipamentoId = :id)")
    suspend fun possuiGastos(id: Long): Boolean

    @Query("SELECT * FROM equipamento WHERE propriedadeId = :propriedadeId ORDER BY nome COLLATE NOCASE")
    fun observarDaPropriedade(propriedadeId: Long): Flow<List<Equipamento>>

    /** Equipamentos com manutenção marcada até [limite] (inclui atrasadas). */
    @Query(
        "SELECT * FROM equipamento WHERE proximaManutencao IS NOT NULL " +
            "AND proximaManutencao <= :limite ORDER BY proximaManutencao"
    )
    fun observarComManutencaoAte(limite: LocalDate): Flow<List<Equipamento>>
}
