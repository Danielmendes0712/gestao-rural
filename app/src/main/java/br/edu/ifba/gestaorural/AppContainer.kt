package br.edu.ifba.gestaorural

import android.content.Context
import br.edu.ifba.gestaorural.data.local.AppDatabase
import br.edu.ifba.gestaorural.data.repository.AreaRepository
import br.edu.ifba.gestaorural.data.repository.CulturaRepository
import br.edu.ifba.gestaorural.data.repository.EquipamentoRepository
import br.edu.ifba.gestaorural.data.repository.LancamentoRepository
import br.edu.ifba.gestaorural.data.repository.PreferenciasRepository
import br.edu.ifba.gestaorural.data.repository.PropriedadeRepository
import br.edu.ifba.gestaorural.data.repository.RelatorioRepository
import br.edu.ifba.gestaorural.data.repository.UnidadeMedidaRepository

/**
 * Injeção manual de dependências.
 * Tudo é criado na primeira vez que for usado e compartilhado pelo aplicativo inteiro.
 */
class AppContainer(private val context: Context) {

    val banco: AppDatabase by lazy { AppDatabase.criar(context) }

    val propriedadeRepository by lazy { PropriedadeRepository(banco.propriedadeDao()) }
    val areaRepository by lazy { AreaRepository(banco.areaDao()) }
    val culturaRepository by lazy { CulturaRepository(banco) }
    val unidadeMedidaRepository by lazy { UnidadeMedidaRepository(banco) }
    val lancamentoRepository by lazy { LancamentoRepository(banco) }
    val equipamentoRepository by lazy { EquipamentoRepository(banco) }
    val relatorioRepository by lazy { RelatorioRepository(banco) }
    val preferenciasRepository by lazy { PreferenciasRepository(context) }
}
