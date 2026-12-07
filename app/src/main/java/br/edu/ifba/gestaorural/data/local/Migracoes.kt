package br.edu.ifba.gestaorural.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/** Migrações do banco local. O esquema de cada versão fica em app/schemas. */
object Migracoes {

    /**
     * Versão 1 → 2: o maço deixa de ser unidade geral, porque a quantidade de um maço muda de uma
     * cultura para outra. Cada cultura que usava o maço geral (como padrão ou em lançamentos) ganha
     * um maço próprio com o mesmo fator, e os registros passam a apontar para ele. As quantidades já
     * gravadas não mudam. Depois disso, o maço geral é removido.
     */
    val DE_1_PARA_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            val maco = buscarMacoGeral(db) ?: return
            culturasQueUsam(db, maco.id).forEach { culturaId ->
                db.execSQL(
                    "INSERT INTO unidade_medida (culturaId, nome, tipoMedida, fatorParaBase) VALUES (?, ?, ?, ?)",
                    arrayOf<Any>(culturaId, maco.nome, maco.tipoMedida, maco.fatorParaBase),
                )
                val proprio = ultimoIdInserido(db)
                val args = arrayOf<Any>(proprio, culturaId, maco.id)
                db.execSQL("UPDATE cultura SET unidadePadraoId = ? WHERE id = ? AND unidadePadraoId = ?", args)
                db.execSQL("UPDATE colheita SET unidadeId = ? WHERE culturaId = ? AND unidadeId = ?", args)
                db.execSQL("UPDATE venda SET unidadeId = ? WHERE culturaId = ? AND unidadeId = ?", args)
            }
            db.execSQL("DELETE FROM unidade_medida WHERE id = ?", arrayOf<Any>(maco.id))
        }
    }

    private data class UnidadeGeral(val id: Long, val nome: String, val tipoMedida: String, val fatorParaBase: Double)

    private fun buscarMacoGeral(db: SupportSQLiteDatabase): UnidadeGeral? =
        db.query(
            "SELECT id, nome, tipoMedida, fatorParaBase FROM unidade_medida WHERE culturaId IS NULL AND nome = ?",
            arrayOf<Any>("maço"),
        ).use { c ->
            if (c.moveToFirst()) UnidadeGeral(c.getLong(0), c.getString(1), c.getString(2), c.getDouble(3)) else null
        }

    private fun culturasQueUsam(db: SupportSQLiteDatabase, unidadeId: Long): List<Long> =
        db.query(
            "SELECT id FROM cultura WHERE unidadePadraoId = ?1 " +
                "UNION SELECT culturaId FROM colheita WHERE unidadeId = ?1 " +
                "UNION SELECT culturaId FROM venda WHERE unidadeId = ?1",
            arrayOf<Any>(unidadeId),
        ).use { c ->
            buildList { while (c.moveToNext()) add(c.getLong(0)) }
        }

    private fun ultimoIdInserido(db: SupportSQLiteDatabase): Long =
        db.query("SELECT last_insert_rowid()").use { c ->
            c.moveToFirst()
            c.getLong(0)
        }
}
