package br.edu.ifba.gestaorural.ui.navegacao

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import br.edu.ifba.gestaorural.R

/** Rotas de navegação do aplicativo. */
object Rotas {
    const val INICIO = "inicio"
    const val CULTURAS = "culturas"
    const val EQUIPAMENTOS = "equipamentos"
    const val RELATORIOS = "relatorios"
    const val CONFIGURACOES = "configuracoes"
}

/** Itens da barra de navegação inferior. */
enum class ItemBarraInferior(
    val rota: String,
    @StringRes val titulo: Int,
    @DrawableRes val icone: Int,
) {
    INICIO(Rotas.INICIO, R.string.menu_inicio, R.drawable.ic_inicio),
    CULTURAS(Rotas.CULTURAS, R.string.menu_culturas, R.drawable.ic_culturas),
    EQUIPAMENTOS(Rotas.EQUIPAMENTOS, R.string.menu_equipamentos, R.drawable.ic_equipamentos),
    RELATORIOS(Rotas.RELATORIOS, R.string.menu_relatorios, R.drawable.ic_relatorios),
}
