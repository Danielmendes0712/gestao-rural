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

    @Query("SELECT * FROM unidade_medida")
    fun observarTodas(): Flow<List<UnidadeMedida>>

    /** Gerais do [tipo] e próprias da cultura [culturaId] do mesmo tipo (gerais primeiro). */
    @Query(
        "SELECT * FROM unidade_medida WHERE tipoMedida = :tipo " +
            "AND (culturaId IS NULL OR culturaId = :culturaId) " +
            "ORDER BY culturaId IS NOT NULL, fatorParaBase"
    )
    suspend fun listarCompativeis(tipo: TipoMedida, culturaId: Long): List<UnidadeMedida>

    @Query("SELECT COUNT(*) FROM unidade_medida WHERE culturaId = :culturaId")
    suspend fun contarDaCultura(culturaId: Long): Int

    @Query("DELETE FROM unidade_medida WHERE culturaId = :culturaId")
    suspend fun excluirDaCultura(culturaId: Long)

    @Query(
        "SELECT EXISTS(SELECT 1 FROM colheita WHERE unidadeId = :id) " +
            "OR EXISTS(SELECT 1 FROM venda WHERE unidadeId = :id)"
    )
    suspend fun usadaEmLancamentos(id: Long): Boolean

    @Query("SELECT EXISTS(SELECT 1 FROM cultura WHERE unidadePadraoId = :id)")
    suspend fun usadaComoPadrao(id: Long): Boolean
}
