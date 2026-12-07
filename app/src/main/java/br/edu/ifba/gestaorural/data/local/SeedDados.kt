package br.edu.ifba.gestaorural.data.local

import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import br.edu.ifba.gestaorural.domain.model.TipoMedida

/** Dados iniciais inseridos na criação do banco (seção 6.4 da especificação). */
object SeedDados {

    data class UnidadeInicial(val nome: String, val tipo: TipoMedida, val fatorParaBase: Double)

    val UNIDADES_GERAIS = listOf(
        UnidadeInicial("grama", TipoMedida.MASSA, 1.0),
        UnidadeInicial("quilo (kg)", TipoMedida.MASSA, 1_000.0),
        UnidadeInicial("arroba", TipoMedida.MASSA, 15_000.0),
        UnidadeInicial("saca (60 kg)", TipoMedida.MASSA, 60_000.0),
        UnidadeInicial("tonelada", TipoMedida.MASSA, 1_000_000.0),
        UnidadeInicial("unidade", TipoMedida.UNIDADE, 1.0),
        UnidadeInicial("dúzia", TipoMedida.UNIDADE, 12.0),
        UnidadeInicial("cento", TipoMedida.UNIDADE, 100.0),
    )
    // O maço não é unidade geral: quantas unidades ele tem muda de uma cultura para outra,
    // então o produtor o cria como unidade própria da cultura (versão 1.2.0, banco versão 2).

    /** Callback registrado no construtor do banco; roda uma única vez, quando o banco é criado. */
    val callback = object : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            inserirUnidadesGerais(db)
        }
    }

    fun inserirUnidadesGerais(db: SupportSQLiteDatabase) {
        UNIDADES_GERAIS.forEach { unidade ->
            db.execSQL(
                "INSERT INTO unidade_medida (culturaId, nome, tipoMedida, fatorParaBase) " +
                    "VALUES (NULL, ?, ?, ?)",
                arrayOf<Any>(unidade.nome, unidade.tipo.name, unidade.fatorParaBase),
            )
        }
    }
}
