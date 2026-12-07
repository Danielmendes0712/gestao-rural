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

    /** Unidade própria "maço" da cultura (1 maço = 1 unidade), criada por [criarCultura]. */
    protected suspend fun macoDa(culturaId: Long): UnidadeMedida =
        banco.unidadeMedidaDao().listarCompativeis(TipoMedida.UNIDADE, culturaId)
            .first { it.nome == MACO && it.culturaId == culturaId }

    /**
     * Cria a cultura com a unidade padrão pedida. O maço não é unidade geral desde a versão 1.2.0:
     * pedido como padrão, ele é criado como unidade própria da cultura.
     */
    protected suspend fun criarCultura(
        propriedadeId: Long,
        nome: String = "Alface",
        tipo: TipoMedida = TipoMedida.UNIDADE,
        unidadePadrao: String = MACO,
        areaId: Long? = null,
    ): Long {
        val geral = if (unidadePadrao == MACO) "unidade" else unidadePadrao
        val id = banco.culturaDao().inserir(
            Cultura(
                propriedadeId = propriedadeId,
                areaId = areaId,
                nome = nome,
                tipoMedida = tipo,
                unidadePadraoId = unidadeGeral(geral).id,
            )
        )
        if (unidadePadrao == MACO) {
            val maco = banco.unidadeMedidaDao().inserir(
                UnidadeMedida(culturaId = id, nome = MACO, tipoMedida = TipoMedida.UNIDADE, fatorParaBase = 1.0)
            )
            banco.culturaDao().atualizar(banco.culturaDao().buscarPorId(id)!!.copy(unidadePadraoId = maco))
        }
        return id
    }

    private companion object {
        const val MACO = "maço"
    }
}
