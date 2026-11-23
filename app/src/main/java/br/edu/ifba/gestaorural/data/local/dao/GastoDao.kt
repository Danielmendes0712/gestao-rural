package br.edu.ifba.gestaorural.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import br.edu.ifba.gestaorural.data.local.entity.Gasto
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface GastoDao {

    @Insert
    suspend fun inserir(gasto: Gasto): Long

    @Update
    suspend fun atualizar(gasto: Gasto)

    @Delete
    suspend fun excluir(gasto: Gasto)

    @Query("SELECT * FROM gasto WHERE id = :id")
    suspend fun buscarPorId(id: Long): Gasto?

    @Query("SELECT * FROM gasto WHERE culturaId = :culturaId ORDER BY data DESC, id DESC")
    fun observarDaCultura(culturaId: Long): Flow<List<Gasto>>

    @Query("SELECT * FROM gasto WHERE equipamentoId = :equipamentoId ORDER BY data DESC, id DESC")
    fun observarDoEquipamento(equipamentoId: Long): Flow<List<Gasto>>

    @Query("SELECT COALESCE(SUM(valorCentavos), 0) FROM gasto WHERE equipamentoId = :equipamentoId")
    fun observarTotalDoEquipamento(equipamentoId: Long): Flow<Long>

    /** Gastos entre [inicio] e [fim], inclusive. */
    @Query("SELECT * FROM gasto WHERE data BETWEEN :inicio AND :fim ORDER BY data DESC, id DESC")
    fun observarPorPeriodo(inicio: LocalDate, fim: LocalDate): Flow<List<Gasto>>

    @Query("SELECT * FROM gasto WHERE data BETWEEN :inicio AND :fim ORDER BY data DESC, id DESC")
    suspend fun listarPorPeriodo(inicio: LocalDate, fim: LocalDate): List<Gasto>
}
