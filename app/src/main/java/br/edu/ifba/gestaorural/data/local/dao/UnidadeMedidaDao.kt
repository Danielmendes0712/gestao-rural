package br.edu.ifba.gestaorural.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import br.edu.ifba.gestaorural.data.local.entity.UnidadeMedida
import br.edu.ifba.gestaorural.domain.model.TipoMedida
import kotlinx.coroutines.flow.Flow

@Dao
interface UnidadeMedidaDao {

    @Insert
    suspend fun inserir(unidade: UnidadeMedida): Long

    @Update
    suspend fun atualizar(unidade: UnidadeMedida)

    /** Falha se a unidade estiver em uso (colheita, venda ou unidade padrão de cultura). */
    @Delete
    suspend fun excluir(unidade: UnidadeMedida)

    @Query("SELECT * FROM unidade_medida WHERE id = :id")
    suspend fun buscarPorId(id: Long): UnidadeMedida?

    @Query("SELECT * FROM unidade_medida WHERE culturaId IS NULL ORDER BY tipoMedida, fatorParaBase")
    fun observarGerais(): Flow<List<UnidadeMedida>>

    @Query("SELECT * FROM unidade_medida WHERE culturaId IS NULL ORDER BY tipoMedida, fatorParaBase")
    suspend fun listarGerais(): List<UnidadeMedida>

    @Query(
        "SELECT * FROM unidade_medida WHERE culturaId IS NULL AND tipoMedida = :tipo " +
            "ORDER BY fatorParaBase"
    )
    fun observarGeraisDoTipo(tipo: TipoMedida): Flow<List<UnidadeMedida>>

    @Query("SELECT * FROM unidade_medida WHERE culturaId = :culturaId ORDER BY nome COLLATE NOCASE")
    fun observarDaCultura(culturaId: Long): Flow<List<UnidadeMedida>>

    /** Unidades que podem ser usadas na cultura: gerais e próprias, do mesmo tipo de medida. */
    @Query(
        "SELECT u.* FROM unidade_medida u " +
            "JOIN cultura c ON c.id = :culturaId " +
            "WHERE u.tipoMedida = c.tipoMedida " +
            "AND (u.culturaId IS NULL OR u.culturaId = :culturaId) " +
            "ORDER BY u.culturaId IS NOT NULL, u.fatorParaBase"
    )
    fun observarCompativeis(culturaId: Long): Flow<List<UnidadeMedida>>
}
