package br.edu.ifba.gestaorural.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import br.edu.ifba.gestaorural.data.local.entity.Colheita
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface ColheitaDao {

    @Insert
    suspend fun inserir(colheita: Colheita): Long

    @Update
    suspend fun atualizar(colheita: Colheita)

    @Delete
    suspend fun excluir(colheita: Colheita)

    @Query("SELECT * FROM colheita WHERE id = :id")
    suspend fun buscarPorId(id: Long): Colheita?

    @Query("SELECT * FROM colheita WHERE culturaId = :culturaId ORDER BY data DESC, id DESC")
    fun observarDaCultura(culturaId: Long): Flow<List<Colheita>>

    /** Colheitas entre [inicio] e [fim], inclusive. */
    @Query("SELECT * FROM colheita WHERE data BETWEEN :inicio AND :fim ORDER BY data DESC, id DESC")
    fun observarPorPeriodo(inicio: LocalDate, fim: LocalDate): Flow<List<Colheita>>

    @Query("SELECT * FROM colheita WHERE data BETWEEN :inicio AND :fim ORDER BY data DESC, id DESC")
    suspend fun listarPorPeriodo(inicio: LocalDate, fim: LocalDate): List<Colheita>
}
