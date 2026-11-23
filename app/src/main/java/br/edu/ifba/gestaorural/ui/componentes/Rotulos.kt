package br.edu.ifba.gestaorural.ui.componentes

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import br.edu.ifba.gestaorural.R
import br.edu.ifba.gestaorural.data.local.entity.UnidadeMedida
import br.edu.ifba.gestaorural.domain.calculo.ConversaoArea
import br.edu.ifba.gestaorural.domain.calculo.RegrasCadastro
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

/** Ex.: "200 maço". */
fun textoQuantidade(valor: Double, unidade: UnidadeMedida?): String =
    listOfNotNull(FormatacaoQuantidade.formatar(valor), unidade?.nome).joinToString(" ")
