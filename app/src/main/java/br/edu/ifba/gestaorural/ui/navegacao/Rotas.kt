package br.edu.ifba.gestaorural.ui.navegacao

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import br.edu.ifba.gestaorural.R
import br.edu.ifba.gestaorural.domain.model.TipoLancamento

/** Rotas de navegação do aplicativo. */
object Rotas {
    const val ARG_ID = "id"
    const val ARG_TIPO = "tipo"

    const val PRIMEIRO_ACESSO = "primeiro_acesso"
    const val INICIO = "inicio"
    const val CULTURAS = "culturas"
    const val EQUIPAMENTOS = "equipamentos"
    const val RELATORIOS = "relatorios"
    const val CONFIGURACOES = "configuracoes"
    const val PROPRIEDADE_FORMULARIO = "propriedade_formulario"
    const val CULTURA_DETALHE = "cultura/{$ARG_ID}"
    const val CULTURA_FORMULARIO = "cultura_formulario?$ARG_ID={$ARG_ID}"

    const val EQUIPAMENTO_DETALHE = "equipamento/{$ARG_ID}"
    const val EQUIPAMENTO_FORMULARIO = "equipamento_formulario?$ARG_ID={$ARG_ID}"
    const val LANCAMENTO = "lancamento/{$ARG_TIPO}?$ARG_ID={$ARG_ID}"

    fun culturaDetalhe(id: Long) = "cultura/$id"

    fun equipamentoDetalhe(id: Long) = "equipamento/$id"

    /** Sem [id] = novo equipamento. */
    fun equipamentoFormulario(id: Long? = null) =
        if (id == null) "equipamento_formulario" else "equipamento_formulario?$ARG_ID=$id"

    /** Sem [id] = novo lançamento. */
    fun lancamento(tipo: TipoLancamento, id: Long? = null) =
        if (id == null) "lancamento/${tipo.name}" else "lancamento/${tipo.name}?$ARG_ID=$id"

    /** Sem [id] = nova cultura. */
    fun culturaFormulario(id: Long? = null) =
        if (id == null) "cultura_formulario" else "cultura_formulario?$ARG_ID=$id"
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
