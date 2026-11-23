package br.edu.ifba.gestaorural.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import br.edu.ifba.gestaorural.data.local.entity.Area
import kotlinx.coroutines.flow.Flow

@Dao
interface AreaDao {

    @Insert
    suspend fun inserir(area: Area): Long

    @Update
    suspend fun atualizar(area: Area)

    @Delete
    suspend fun excluir(area: Area)

    @Query("SELECT * FROM area WHERE id = :id")
    suspend fun buscarPorId(id: Long): Area?

    @Query("SELECT * FROM area WHERE propriedadeId = :propriedadeId ORDER BY nome COLLATE NOCASE")
    fun observarDaPropriedade(propriedadeId: Long): Flow<List<Area>>
}
