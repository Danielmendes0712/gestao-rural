package br.edu.ifba.gestaorural.data.local

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Migração 1 → 2: o maço deixa de ser unidade geral. Cada cultura que usava o maço geral ganha um
 * maço próprio com o mesmo fator (1 unidade), e os lançamentos passam a apontar para ele, sem mudar
 * nenhuma quantidade já registrada.
 *
 * O banco da versão 1 é criado com o SQL do esquema exportado (app/schemas/.../1.json). Ao abrir esse
 * arquivo na versão 2, o próprio Room executa a migração e confere se o esquema final é o esperado.
 * (O MigrationTestHelper do room-testing não foi usado: ele exige uma versão da kotlinx-serialization
 * diferente da que o aplicativo usa.)
 */
@RunWith(AndroidJUnit4::class)
class MigracaoTest {

    private val contexto: Context = InstrumentationRegistry.getInstrumentation().targetContext

    @After
    fun apagarBanco() {
        contexto.deleteDatabase(BANCO)
    }

    @Test
    fun macoGeralViraMacoProprioDaCulturaSemAlterarLancamentos() {
        criarBancoVersao1 { v1 ->
            inserirUnidadesDaVersao1(v1)
            v1.execSQL("INSERT INTO propriedade (id, nome, unidadeAreaPreferida) VALUES (1, 'Sítio', 'TAREFA')")
            v1.execSQL(
                "INSERT INTO cultura (id, propriedadeId, nome, tipoMedida, unidadePadraoId, ativa) " +
                    "VALUES (1, 1, 'Alface', 'UNIDADE', $MACO_GERAL, 1), (2, 1, 'Banana', 'UNIDADE', $UNIDADE_GERAL, 1)"
            )
            v1.execSQL(
                "INSERT INTO colheita (culturaId, unidadeId, data, quantidade, quantidadeBase) " +
                    "VALUES (1, $MACO_GERAL, 20415, 120.0, 120.0), (2, $UNIDADE_GERAL, 20415, 30.0, 30.0)"
            )
            v1.execSQL(
                "INSERT INTO venda (culturaId, unidadeId, data, quantidade, quantidadeBase, valorTotalCentavos) " +
                    "VALUES (1, $MACO_GERAL, 20416, 150.0, 150.0, 30000)"
            )
        }

        abrirMigrado { v2 ->
            assertEquals(0L, contar(v2, "SELECT COUNT(*) FROM unidade_medida WHERE culturaId IS NULL AND nome = 'maço'"))

            val macoAlface = contar(v2, "SELECT id FROM unidade_medida WHERE culturaId = 1 AND nome = 'maço'")
            assertNotEquals(MACO_GERAL, macoAlface)
            assertEquals(1L, contar(v2, "SELECT COUNT(*) FROM unidade_medida WHERE id = $macoAlface AND fatorParaBase = 1.0"))
            assertEquals(macoAlface, contar(v2, "SELECT unidadePadraoId FROM cultura WHERE id = 1"))
            assertEquals(macoAlface, contar(v2, "SELECT unidadeId FROM colheita WHERE culturaId = 1"))
            assertEquals(macoAlface, contar(v2, "SELECT unidadeId FROM venda WHERE culturaId = 1"))
            assertEquals(120L, contar(v2, "SELECT quantidadeBase FROM colheita WHERE culturaId = 1"))
            assertEquals(150L, contar(v2, "SELECT quantidade FROM venda WHERE culturaId = 1"))

            // A Banana não usava maço: nada muda nela, e ela não ganha unidade própria.
            assertEquals(UNIDADE_GERAL, contar(v2, "SELECT unidadePadraoId FROM cultura WHERE id = 2"))
            assertEquals(0L, contar(v2, "SELECT COUNT(*) FROM unidade_medida WHERE culturaId = 2"))
            assertEquals(8L, contar(v2, "SELECT COUNT(*) FROM unidade_medida WHERE culturaId IS NULL"))
        }
    }

    @Test
    fun bancoSemUsoDoMacoApenasPerdeOMacoGeral() {
        criarBancoVersao1 { inserirUnidadesDaVersao1(it) }

        abrirMigrado { v2 ->
            assertEquals(8L, contar(v2, "SELECT COUNT(*) FROM unidade_medida"))
            assertFalse(contar(v2, "SELECT COUNT(*) FROM unidade_medida WHERE nome = 'maço'") > 0)
        }
    }

    /** Cria o arquivo do banco exatamente como a versão 1 do aplicativo criava, sem passar pelo Room. */
    private fun criarBancoVersao1(preencher: (SQLiteDatabase) -> Unit) {
        contexto.deleteDatabase(BANCO)
        val esquema = InstrumentationRegistry.getInstrumentation().context.assets
            .open("br.edu.ifba.gestaorural.data.local.AppDatabase/1.json")
            .bufferedReader().use { JSONObject(it.readText()).getJSONObject("database") }
        val db = contexto.openOrCreateDatabase(BANCO, Context.MODE_PRIVATE, null)
        try {
            val entidades = esquema.getJSONArray("entities")
            for (i in 0 until entidades.length()) {
                val e = entidades.getJSONObject(i)
                val tabela = e.getString("tableName")
                db.execSQL(e.getString("createSql").replace("\${TABLE_NAME}", tabela))
                val indices = e.optJSONArray("indices") ?: continue
                for (j in 0 until indices.length()) {
                    db.execSQL(indices.getJSONObject(j).getString("createSql").replace("\${TABLE_NAME}", tabela))
                }
            }
            val preparo = esquema.getJSONArray("setupQueries")
            for (i in 0 until preparo.length()) db.execSQL(preparo.getString(i))
            db.version = 1
            preencher(db)
        } finally {
            db.close()
        }
    }

    /** Abre o arquivo com o Room na versão atual (2): a migração roda e o esquema é validado. */
    private fun abrirMigrado(verificar: (SupportSQLiteDatabase) -> Unit) {
        val banco = Room.databaseBuilder(contexto, AppDatabase::class.java, BANCO)
            .addMigrations(Migracoes.DE_1_PARA_2)
            .build()
        try {
            verificar(banco.openHelper.writableDatabase)
        } finally {
            banco.close()
        }
    }

    /** As nove unidades gerais que a versão 1 do banco criava, com o maço no id 9. */
    private fun inserirUnidadesDaVersao1(db: SQLiteDatabase) {
        db.execSQL(
            "INSERT INTO unidade_medida (id, culturaId, nome, tipoMedida, fatorParaBase) VALUES " +
                "(1, NULL, 'grama', 'MASSA', 1.0), (2, NULL, 'quilo (kg)', 'MASSA', 1000.0), " +
                "(3, NULL, 'arroba', 'MASSA', 15000.0), (4, NULL, 'saca (60 kg)', 'MASSA', 60000.0), " +
                "(5, NULL, 'tonelada', 'MASSA', 1000000.0), ($UNIDADE_GERAL, NULL, 'unidade', 'UNIDADE', 1.0), " +
                "(7, NULL, 'dúzia', 'UNIDADE', 12.0), (8, NULL, 'cento', 'UNIDADE', 100.0), " +
                "($MACO_GERAL, NULL, 'maço', 'UNIDADE', 1.0)"
        )
    }

    private fun contar(db: SupportSQLiteDatabase, sql: String): Long =
        db.query(sql).use { cursor ->
            cursor.moveToFirst()
            cursor.getLong(0)
        }

    private companion object {
        const val BANCO = "migracao-teste.db"
        const val UNIDADE_GERAL = 6L
        const val MACO_GERAL = 9L
    }
}
