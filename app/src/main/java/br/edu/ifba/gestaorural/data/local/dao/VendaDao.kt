package br.edu.ifba.gestaorural.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import br.edu.ifba.gestaorural.data.local.entity.Venda
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface VendaDao {

    @Insert
    suspend fun inserir(venda: Venda): Long

    @Update
    suspend fun atualizar(venda: Venda)

    @Delete
    suspend fun excluir(venda: Venda)

    @Query("SELECT * FROM venda WHERE id = :id")
    suspend fun buscarPorId(id: Long): Venda?

    @Query("SELECT * FROM venda WHERE culturaId = :culturaId ORDER BY data DESC, id DESC")
    fun observarDaCultura(culturaId: Long): Flow<List<Venda>>

    /** Vendas entre [inicio] e [fim], inclusive. */
    @Query("SELECT * FROM venda WHERE data BETWEEN :inicio AND :fim ORDER BY data DESC, id DESC")
    fun observarPorPeriodo(inicio: LocalDate, fim: LocalDate): Flow<List<Venda>>

    @Query("SELECT * FROM venda WHERE data BETWEEN :inicio AND :fim ORDER BY data DESC, id DESC")
    suspend fun listarPorPeriodo(inicio: LocalDate, fim: LocalDate): List<Venda>
}
