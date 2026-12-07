package br.edu.ifba.gestaorural.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import br.edu.ifba.gestaorural.data.local.dao.AreaDao
import br.edu.ifba.gestaorural.data.local.dao.ColheitaDao
import br.edu.ifba.gestaorural.data.local.dao.CulturaDao
import br.edu.ifba.gestaorural.data.local.dao.EquipamentoDao
import br.edu.ifba.gestaorural.data.local.dao.GastoDao
import br.edu.ifba.gestaorural.data.local.dao.PropriedadeDao
import br.edu.ifba.gestaorural.data.local.dao.UnidadeMedidaDao
import br.edu.ifba.gestaorural.data.local.dao.VendaDao
import br.edu.ifba.gestaorural.data.local.entity.Area
import br.edu.ifba.gestaorural.data.local.entity.Colheita
import br.edu.ifba.gestaorural.data.local.entity.Cultura
import br.edu.ifba.gestaorural.data.local.entity.Equipamento
import br.edu.ifba.gestaorural.data.local.entity.Gasto
import br.edu.ifba.gestaorural.data.local.entity.Propriedade
import br.edu.ifba.gestaorural.data.local.entity.UnidadeMedida
import br.edu.ifba.gestaorural.data.local.entity.Venda

@Database(
    entities = [
        Propriedade::class, Area::class, Cultura::class, UnidadeMedida::class,
        Colheita::class, Venda::class, Equipamento::class, Gasto::class,
    ],
    version = 2,
    exportSchema = true,
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun propriedadeDao(): PropriedadeDao
    abstract fun areaDao(): AreaDao
    abstract fun culturaDao(): CulturaDao
    abstract fun unidadeMedidaDao(): UnidadeMedidaDao
    abstract fun colheitaDao(): ColheitaDao
    abstract fun vendaDao(): VendaDao
    abstract fun equipamentoDao(): EquipamentoDao
    abstract fun gastoDao(): GastoDao

    companion object {
        const val NOME_ARQUIVO = "gestao_rural.db"

        fun criar(context: Context): AppDatabase =
            Room.databaseBuilder(context, AppDatabase::class.java, NOME_ARQUIVO)
                .addCallback(SeedDados.callback)
                .addMigrations(Migracoes.DE_1_PARA_2)
                .build()
    }
}
