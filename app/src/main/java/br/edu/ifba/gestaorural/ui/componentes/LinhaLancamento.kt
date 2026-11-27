package br.edu.ifba.gestaorural.ui.componentes

import androidx.compose.foundation.clickable
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import br.edu.ifba.gestaorural.R
import br.edu.ifba.gestaorural.data.repository.ItemLancamento
import br.edu.ifba.gestaorural.domain.model.TipoLancamento
import br.edu.ifba.gestaorural.ui.theme.CoresApp
import br.edu.ifba.gestaorural.util.FormatacaoData
import br.edu.ifba.gestaorural.util.FormatacaoMoeda
import br.edu.ifba.gestaorural.util.FormatacaoQuantidade

/**
 * Linha de lançamento em listas. Tocar abre a edição.
 * @param mostrarCultura falso no detalhe da cultura, onde o nome seria repetido.
 * @param mostrarData falso quando a lista já está agrupada por data.
 */
@Composable
fun LinhaLancamento(
    item: ItemLancamento,
    mostrarCultura: Boolean,
    mostrarData: Boolean = true,
    aoClicar: () -> Unit,
) {
    val quantidade = item.quantidade?.let {
        listOfNotNull(FormatacaoQuantidade.formatar(it), item.unidadeNome).joinToString(" ")
    }

    val titulo = when (item.tipo) {
        TipoLancamento.GASTO -> {
            val categoria = stringResource(item.categoria?.rotulo() ?: R.string.tipo_gasto)
            val destino = item.culturaNome ?: stringResource(R.string.lancamento_gasto_geral_curto)
            if (mostrarCultura || item.culturaNome == null) {
                stringResource(R.string.lancamento_titulo_com_cultura, categoria, destino)
            } else {
                categoria
            }
        }
        else -> {
            val tipo = stringResource(item.tipo.rotulo())
            if (mostrarCultura && item.culturaNome != null) {
                stringResource(R.string.lancamento_titulo_com_cultura, tipo, item.culturaNome)
            } else {
                tipo
            }
        }
    }

    val detalhe = listOfNotNull(
        if (mostrarData) FormatacaoData.formatar(item.data) else null,
        if (item.tipo == TipoLancamento.VENDA) quantidade else null,
        item.descricao,
    ).joinToString(" · ")

    val significado = CoresApp.atual
    val (valor, cor) = when (item.tipo) {
        TipoLancamento.COLHEITA -> (quantidade ?: "") to MaterialTheme.colorScheme.onSurface
        TipoLancamento.VENDA -> stringResource(
            R.string.lancamento_valor_receita, FormatacaoMoeda.formatarCentavos(item.valorCentavos ?: 0)
        ) to significado.positivo
        TipoLancamento.GASTO -> stringResource(
            R.string.lancamento_valor_despesa, FormatacaoMoeda.formatarCentavos(item.valorCentavos ?: 0)
        ) to significado.negativo
    }

    ListItem(
        leadingContent = { IconeCircular(item.categoria?.icone() ?: item.tipo.icone()) },
        headlineContent = { Text(titulo) },
        supportingContent = detalhe.takeIf { it.isNotBlank() }?.let { { Text(it) } },
        trailingContent = { Text(valor, color = cor, style = MaterialTheme.typography.titleMedium) },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        modifier = Modifier.clickable(onClick = aoClicar),
    )
}
