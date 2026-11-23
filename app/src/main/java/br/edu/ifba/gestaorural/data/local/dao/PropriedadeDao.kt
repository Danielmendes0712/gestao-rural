package br.edu.ifba.gestaorural.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import br.edu.ifba.gestaorural.data.local.entity.Propriedade
import kotlinx.coroutines.flow.Flow

@Dao
interface PropriedadeDao {

    @Insert
    suspend fun inserir(propriedade: Propriedade): Long

    @Update
    suspend fun atualizar(propriedade: Propriedade)

    /** O aplicativo trabalha com uma única propriedade (a primeira cadastrada). */
    @Query("SELECT * FROM propriedade ORDER BY id LIMIT 1")
    fun observarPrincipal(): Flow<Propriedade?>

    @Query("SELECT * FROM propriedade ORDER BY id LIMIT 1")
    suspend fun buscarPrincipal(): Propriedade?

    @Query("SELECT COUNT(*) FROM propriedade")
    suspend fun contar(): Int
}
