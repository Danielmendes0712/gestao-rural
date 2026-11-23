package br.edu.ifba.gestaorural.ui.componentes

import androidx.compose.foundation.clickable
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import br.edu.ifba.gestaorural.R
import br.edu.ifba.gestaorural.data.repository.ItemLancamento
import br.edu.ifba.gestaorural.domain.model.TipoLancamento
import br.edu.ifba.gestaorural.util.FormatacaoData
import br.edu.ifba.gestaorural.util.FormatacaoMoeda
import br.edu.ifba.gestaorural.util.FormatacaoQuantidade

/**
 * Linha de lançamento em listas. Tocar abre a edição.
 * @param mostrarCultura falso no detalhe da cultura, onde o nome seria repetido.
 */
@Composable
fun LinhaLancamento(item: ItemLancamento, mostrarCultura: Boolean, aoClicar: () -> Unit) {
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
        FormatacaoData.formatar(item.data),
        if (item.tipo == TipoLancamento.VENDA) quantidade else null,
        item.descricao,
    ).joinToString(" · ")

    val (valor, cor) = when (item.tipo) {
        TipoLancamento.COLHEITA -> (quantidade ?: "") to MaterialTheme.colorScheme.onSurface
        TipoLancamento.VENDA -> stringResource(
            R.string.lancamento_valor_receita, FormatacaoMoeda.formatarCentavos(item.valorCentavos ?: 0)
        ) to MaterialTheme.colorScheme.primary
        TipoLancamento.GASTO -> stringResource(
            R.string.lancamento_valor_despesa, FormatacaoMoeda.formatarCentavos(item.valorCentavos ?: 0)
        ) to MaterialTheme.colorScheme.error
    }

    ListItem(
        leadingContent = {
            Icon(
                painterResource(item.categoria?.icone() ?: item.tipo.icone()),
                contentDescription = stringResource(item.tipo.rotulo()),
            )
        },
        headlineContent = { Text(titulo) },
        supportingContent = { Text(detalhe) },
        trailingContent = { Text(valor, color = cor, style = MaterialTheme.typography.titleMedium) },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        modifier = Modifier.clickable(onClick = aoClicar),
    )
}
