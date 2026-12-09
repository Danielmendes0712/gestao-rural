package br.edu.ifba.gestaorural.ui.componentes

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import br.edu.ifba.gestaorural.R
import br.edu.ifba.gestaorural.data.local.entity.UnidadeMedida
import br.edu.ifba.gestaorural.domain.calculo.ConversaoArea
import br.edu.ifba.gestaorural.domain.calculo.RegrasCadastro
import br.edu.ifba.gestaorural.domain.model.CategoriaGasto
import br.edu.ifba.gestaorural.domain.model.FiltroPeriodo
import br.edu.ifba.gestaorural.domain.model.ModoTema
import br.edu.ifba.gestaorural.domain.model.TipoLancamento
import br.edu.ifba.gestaorural.domain.model.TipoMedida
import br.edu.ifba.gestaorural.domain.model.UnidadeArea
import br.edu.ifba.gestaorural.util.FormatacaoQuantidade

/* Textos exibidos para enums e valores com unidade. */

@StringRes
fun TipoMedida.rotulo(): Int = when (this) {
    TipoMedida.MASSA -> R.string.tipo_massa
    TipoMedida.UNIDADE -> R.string.tipo_unidade
}

@StringRes
fun TipoMedida.exemplos(): Int = when (this) {
    TipoMedida.MASSA -> R.string.tipo_massa_exemplos
    TipoMedida.UNIDADE -> R.string.tipo_unidade_exemplos
}

@StringRes
fun UnidadeArea.rotulo(): Int = when (this) {
    UnidadeArea.METRO_QUADRADO -> R.string.area_unidade_m2
    UnidadeArea.HECTARE -> R.string.area_unidade_hectare
    UnidadeArea.TAREFA -> R.string.area_unidade_tarefa
}

@StringRes
fun UnidadeArea.sufixo(): Int = when (this) {
    UnidadeArea.METRO_QUADRADO -> R.string.area_sufixo_m2
    UnidadeArea.HECTARE -> R.string.area_sufixo_hectare
    UnidadeArea.TAREFA -> R.string.area_sufixo_tarefa
}

/** Área gravada em m², exibida na unidade escolhida. Ex.: "1 tarefa", "2,5 hectares". */
@Composable
fun textoArea(areaM2: Double, unidade: UnidadeArea): String {
    val valor = ConversaoArea.deM2(areaM2, unidade)
    val numero = FormatacaoQuantidade.formatar(valor)
    val singular = valor == 1.0
    return when (unidade) {
        UnidadeArea.METRO_QUADRADO -> stringResource(R.string.area_valor_m2, numero)
        UnidadeArea.HECTARE -> stringResource(
            if (singular) R.string.area_valor_hectare_um else R.string.area_valor_hectare, numero
        )
        UnidadeArea.TAREFA -> stringResource(
            if (singular) R.string.area_valor_tarefa_um else R.string.area_valor_tarefa, numero
        )
    }
}

/** Ex.: "1 arroba = 15 kg", "1 dúzia = 12 unidades". */
@Composable
fun textoEquivalencia(unidade: UnidadeMedida): String {
    val valor = RegrasCadastro.entradaDoFator(unidade.fatorParaBase, unidade.tipoMedida)
    val numero = FormatacaoQuantidade.formatar(valor, casasDecimais = 3)
    return when (unidade.tipoMedida) {
        TipoMedida.MASSA -> stringResource(R.string.unidade_equivale_kg, unidade.nome, numero)
        TipoMedida.UNIDADE -> stringResource(
            if (valor == 1.0) R.string.unidade_equivale_uma_unidade else R.string.unidade_equivale_unidades,
            unidade.nome,
            numero,
        )
    }
}

/**
 * Nome da unidade nas listas de lançamento. A unidade própria da cultura mostra quanto vale
 * ("maço (6 unidades)"), porque o mesmo nome muda de valor entre culturas; as gerais ficam só com o nome.
 */
@Composable
fun textoUnidadeNaLista(unidade: UnidadeMedida): String {
    if (unidade.culturaId == null) return unidade.nome
    val valor = RegrasCadastro.entradaDoFator(unidade.fatorParaBase, unidade.tipoMedida)
    val numero = FormatacaoQuantidade.formatar(valor, casasDecimais = 3)
    val equivalencia = when (unidade.tipoMedida) {
        TipoMedida.MASSA -> stringResource(R.string.unidade_equivalencia_kg, numero)
        TipoMedida.UNIDADE -> stringResource(
            if (valor == 1.0) R.string.unidade_equivalencia_uma_unidade else R.string.unidade_equivalencia_unidades,
            numero,
        )
    }
    return stringResource(R.string.unidade_com_equivalencia, unidade.nome, equivalencia)
}

/** Ex.: "200 maços". */
fun textoQuantidade(valor: Double, unidade: UnidadeMedida?): String =
    FormatacaoQuantidade.formatarComUnidade(valor, unidade?.nome)

@StringRes
fun TipoLancamento.rotulo(): Int = when (this) {
    TipoLancamento.COLHEITA -> R.string.tipo_colheita
    TipoLancamento.VENDA -> R.string.tipo_venda
    TipoLancamento.GASTO -> R.string.tipo_gasto
}

@DrawableRes
fun TipoLancamento.icone(): Int = when (this) {
    TipoLancamento.COLHEITA -> R.drawable.ic_colheita
    TipoLancamento.VENDA -> R.drawable.ic_venda
    TipoLancamento.GASTO -> R.drawable.ic_gasto
}

@StringRes
fun CategoriaGasto.rotulo(): Int = when (this) {
    CategoriaGasto.INSUMOS -> R.string.categoria_insumos
    CategoriaGasto.AGUA -> R.string.categoria_agua
    CategoriaGasto.ENERGIA -> R.string.categoria_energia
    CategoriaGasto.MAO_DE_OBRA -> R.string.categoria_mao_de_obra
    CategoriaGasto.FERRAMENTAS -> R.string.categoria_ferramentas
    CategoriaGasto.MANUTENCAO -> R.string.categoria_manutencao
    CategoriaGasto.COMBUSTIVEL -> R.string.categoria_combustivel
    CategoriaGasto.OUTROS -> R.string.categoria_outros
}

@DrawableRes
fun CategoriaGasto.icone(): Int = when (this) {
    CategoriaGasto.INSUMOS -> R.drawable.ic_culturas
    CategoriaGasto.AGUA -> R.drawable.ic_agua
    CategoriaGasto.ENERGIA -> R.drawable.ic_energia
    CategoriaGasto.MAO_DE_OBRA -> R.drawable.ic_mao_de_obra
    CategoriaGasto.FERRAMENTAS -> R.drawable.ic_equipamentos
    CategoriaGasto.MANUTENCAO -> R.drawable.ic_configuracoes
    CategoriaGasto.COMBUSTIVEL -> R.drawable.ic_combustivel
    CategoriaGasto.OUTROS -> R.drawable.ic_outros
}

/** Prazo da manutenção: "hoje", "amanhã", "em 3 dias", "atrasada há 2 dias". */
@Composable
fun textoPrazoManutencao(dias: Long): String = when {
    dias == 0L -> stringResource(R.string.manutencao_hoje)
    dias == 1L -> stringResource(R.string.manutencao_amanha)
    dias > 1L -> pluralStringResource(R.plurals.manutencao_em_dias, dias.toInt(), dias.toInt())
    else -> pluralStringResource(R.plurals.manutencao_atrasada, (-dias).toInt(), (-dias).toInt())
}

@StringRes
fun FiltroPeriodo.rotulo(): Int = when (this) {
    FiltroPeriodo.MES_ATUAL -> R.string.filtro_mes_atual
    FiltroPeriodo.MES_ANTERIOR -> R.string.filtro_mes_anterior
    FiltroPeriodo.ULTIMOS_3_MESES -> R.string.filtro_ultimos_3_meses
    FiltroPeriodo.ANO_ATUAL -> R.string.filtro_ano_atual
    FiltroPeriodo.PERSONALIZADO -> R.string.filtro_personalizado
}

@StringRes
fun ModoTema.rotulo(): Int = when (this) {
    ModoTema.AUTOMATICO -> R.string.tema_automatico
    ModoTema.CLARO -> R.string.tema_claro
    ModoTema.ESCURO -> R.string.tema_escuro
}
