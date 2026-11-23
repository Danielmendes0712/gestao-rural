package br.edu.ifba.gestaorural.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import br.edu.ifba.gestaorural.data.local.entity.Cultura
import kotlinx.coroutines.flow.Flow

@Dao
interface CulturaDao {

    @Insert
    suspend fun inserir(cultura: Cultura): Long

    @Update
    suspend fun atualizar(cultura: Cultura)

    /** Falha (SQLiteConstraintException) se a cultura tiver colheitas, vendas ou gastos. */
    @Delete
    suspend fun excluir(cultura: Cultura)

    @Query("SELECT * FROM cultura WHERE id = :id")
    suspend fun buscarPorId(id: Long): Cultura?

    @Query("SELECT * FROM cultura WHERE id = :id")
    fun observarPorId(id: Long): Flow<Cultura?>

    @Query(
        "SELECT * FROM cultura WHERE propriedadeId = :propriedadeId AND ativa = 1 " +
            "ORDER BY nome COLLATE NOCASE"
    )
    fun observarAtivas(propriedadeId: Long): Flow<List<Cultura>>

    @Query("SELECT * FROM cultura WHERE propriedadeId = :propriedadeId ORDER BY ativa DESC, nome COLLATE NOCASE")
    fun observarTodas(propriedadeId: Long): Flow<List<Cultura>>

    @Query("UPDATE cultura SET ativa = :ativa WHERE id = :id")
    suspend fun definirAtiva(id: Long, ativa: Boolean)

    /** Usado para impedir a troca do tipo de medida depois de haver colheita ou venda. */
    @Query(
        "SELECT EXISTS(SELECT 1 FROM colheita WHERE culturaId = :id) " +
            "OR EXISTS(SELECT 1 FROM venda WHERE culturaId = :id)"
    )
    suspend fun possuiColheitaOuVenda(id: Long): Boolean

    /** Usado para decidir entre excluir e oferecer inativar. */
    @Query(
        "SELECT EXISTS(SELECT 1 FROM colheita WHERE culturaId = :id) " +
            "OR EXISTS(SELECT 1 FROM venda WHERE culturaId = :id) " +
            "OR EXISTS(SELECT 1 FROM gasto WHERE culturaId = :id)"
    )
    suspend fun possuiRegistros(id: Long): Boolean
}
