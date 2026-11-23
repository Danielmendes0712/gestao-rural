package br.edu.ifba.gestaorural.data.local

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import br.edu.ifba.gestaorural.data.local.entity.Cultura
import br.edu.ifba.gestaorural.data.local.entity.Propriedade
import br.edu.ifba.gestaorural.data.local.entity.UnidadeMedida
import br.edu.ifba.gestaorural.domain.model.TipoMedida
import org.junit.After
import org.junit.Before

/** Base dos testes instrumentados: cria um banco Room em memória (com seed) a cada teste. */
abstract class BancoEmMemoriaTeste {

    protected lateinit var banco: AppDatabase

    @Before
    fun criarBanco() {
        banco = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java,
        )
            .addCallback(SeedDados.callback)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun fecharBanco() {
        banco.close()
    }

    protected suspend fun criarPropriedade(nome: String = "Sítio Teste"): Long =
        banco.propriedadeDao().inserir(Propriedade(nome = nome))

    protected suspend fun unidadeGeral(nome: String): UnidadeMedida =
        banco.unidadeMedidaDao().listarGerais().first { it.nome == nome }

    protected suspend fun criarCultura(
        propriedadeId: Long,
        nome: String = "Alface",
        tipo: TipoMedida = TipoMedida.UNIDADE,
        unidadePadrao: String = "maço",
        areaId: Long? = null,
    ): Long = banco.culturaDao().inserir(
        Cultura(
            propriedadeId = propriedadeId,
            areaId = areaId,
            nome = nome,
            tipoMedida = tipo,
            unidadePadraoId = unidadeGeral(unidadePadrao).id,
        )
    )
}
