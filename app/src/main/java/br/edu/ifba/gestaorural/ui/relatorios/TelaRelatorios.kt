package br.edu.ifba.gestaorural.ui.relatorios

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import br.edu.ifba.gestaorural.R
import br.edu.ifba.gestaorural.domain.model.FiltroPeriodo
import br.edu.ifba.gestaorural.domain.model.RelatorioCultura
import br.edu.ifba.gestaorural.domain.model.RelatorioPropriedade
import br.edu.ifba.gestaorural.ui.componentes.CampoData
import br.edu.ifba.gestaorural.ui.componentes.EstadoVazio
import br.edu.ifba.gestaorural.ui.componentes.TelaCarregando
import br.edu.ifba.gestaorural.ui.componentes.TituloSecao
import br.edu.ifba.gestaorural.ui.componentes.fabricaViewModel
import br.edu.ifba.gestaorural.ui.componentes.icone
import br.edu.ifba.gestaorural.ui.componentes.rotulo
import br.edu.ifba.gestaorural.ui.theme.CoresApp
import br.edu.ifba.gestaorural.util.FormatacaoData
import br.edu.ifba.gestaorural.util.FormatacaoMoeda
import br.edu.ifba.gestaorural.util.FormatacaoQuantidade

@Composable
fun TelaRelatorios(
    vm: RelatoriosViewModel = viewModel(
        factory = fabricaViewModel { RelatoriosViewModel(it.propriedadeRepository, it.relatorioRepository) }
    ),
) {
    val estado by vm.estado.collectAsStateWithLifecycle()
    val relatorio = estado.relatorio
    if (estado.carregando || relatorio == null) {
        TelaCarregando()
        return
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FiltroPeriodo.entries.forEach { filtro ->
                    FilterChip(
                        selected = filtro == estado.filtro,
                        onClick = { vm.escolherFiltro(filtro) },
                        label = { Text(stringResource(filtro.rotulo())) },
                    )
                }
            }
        }
        if (estado.filtro == FiltroPeriodo.PERSONALIZADO) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CampoData(
                        data = estado.personalizado.inicio,
                        aoMudar = vm::aoMudarInicio,
                        rotulo = stringResource(R.string.filtro_de),
                        modifier = Modifier.weight(1f),
                    )
                    CampoData(
                        data = estado.personalizado.fim,
                        aoMudar = vm::aoMudarFim,
                        rotulo = stringResource(R.string.filtro_ate),
                        modifier = Modifier.weight(1f),
                    )
                }
                if (estado.erroDatas) {
                    Text(
                        stringResource(R.string.filtro_erro_datas),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }
        item {
            Text(
                stringResource(
                    R.string.relatorio_periodo,
                    FormatacaoData.formatar(relatorio.periodo.inicio),
                    FormatacaoData.formatar(relatorio.periodo.fim),
                ),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        item { TituloSecao(stringResource(R.string.relatorio_propriedade)) }
        item { CartaoPropriedade(relatorio.propriedade) }

        item { TituloSecao(stringResource(R.string.relatorio_por_cultura), Modifier.padding(top = 8.dp)) }
        if (relatorio.culturas.isEmpty()) {
            item { EstadoVazio(stringResource(R.string.relatorio_sem_culturas), icone = R.drawable.ic_relatorios) }
        }
        items(relatorio.culturas, key = { it.culturaId }) { CartaoCultura(it) }
    }
}

@Composable
private fun CartaoPropriedade(r: RelatorioPropriedade) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            LinhaValor(stringResource(R.string.relatorio_receita_total), FormatacaoMoeda.formatarCentavos(r.receitaCentavos))
            HorizontalDivider(Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.outlineVariant)

            Text(stringResource(R.string.relatorio_gastos_por_categoria), style = MaterialTheme.typography.titleMedium)
            if (r.gastosPorCategoria.isEmpty()) {
                Text(stringResource(R.string.relatorio_sem_gastos), style = MaterialTheme.typography.bodyLarge)
            }
            r.gastosPorCategoria.forEach { (categoria, valor) ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Icon(painterResource(categoria.icone()), contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.size(8.dp))
                    Text(stringResource(categoria.rotulo()), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    Text(FormatacaoMoeda.formatarCentavos(valor), style = MaterialTheme.typography.bodyLarge)
                }
            }
            HorizontalDivider(Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.outlineVariant)

            LinhaValor(stringResource(R.string.relatorio_gastos_diretos_culturas), FormatacaoMoeda.formatarCentavos(r.gastosDiretosCentavos))
            LinhaValor(stringResource(R.string.relatorio_gastos_gerais), FormatacaoMoeda.formatarCentavos(r.gastosGeraisCentavos))
            LinhaValor(stringResource(R.string.relatorio_gasto_total), FormatacaoMoeda.formatarCentavos(r.gastoTotalCentavos))
            HorizontalDivider(Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.outlineVariant)
            LinhaValor(
                stringResource(R.string.relatorio_resultado),
                FormatacaoMoeda.formatarCentavos(r.resultadoCentavos),
                cor = corResultado(r.resultadoCentavos),
                destaque = true,
            )
        }
    }
}

@Composable
private fun CartaoCultura(r: RelatorioCultura) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(r.nome, style = MaterialTheme.typography.titleMedium)
            if (!r.ativa) {
                Text(stringResource(R.string.cultura_inativa), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelLarge)
            }
            LinhaValor(stringResource(R.string.relatorio_producao), quantidade(r.producao, r.unidadePadraoNome))

            Text(
                stringResource(R.string.relatorio_produtividade),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                r.produtividade?.let {
                    stringResource(
                        R.string.relatorio_produtividade_valor,
                        FormatacaoQuantidade.formatar(it.porTarefa, casasDecimais = 1),
                        r.unidadePadraoNome,
                        FormatacaoQuantidade.formatar(it.porHectare, casasDecimais = 1),
                    )
                } ?: stringResource(R.string.relatorio_sem_area),
                style = MaterialTheme.typography.bodyLarge,
                color = if (r.produtividade == null) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
            )
            HorizontalDivider(Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.outlineVariant)

            LinhaValor(stringResource(R.string.relatorio_receita), FormatacaoMoeda.formatarCentavos(r.receitaCentavos))
            LinhaValor(stringResource(R.string.relatorio_gastos_diretos), FormatacaoMoeda.formatarCentavos(r.gastosDiretosCentavos))
            LinhaValor(
                stringResource(R.string.relatorio_resultado),
                FormatacaoMoeda.formatarCentavos(r.resultadoCentavos),
                cor = corResultado(r.resultadoCentavos),
                destaque = true,
            )
            LinhaValor(
                stringResource(R.string.relatorio_preco_medio),
                r.precoMedioCentavos?.let {
                    stringResource(R.string.relatorio_preco_medio_valor, FormatacaoMoeda.formatarCentavos(it), r.unidadePadraoNome)
                } ?: stringResource(R.string.relatorio_sem_vendas),
            )
        }
    }
}

/** Rótulo à esquerda e valor à direita. */
@Composable
private fun LinhaValor(rotulo: String, valor: String, cor: Color = Color.Unspecified, destaque: Boolean = false) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            rotulo,
            style = if (destaque) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f),
        )
        Text(
            valor,
            style = if (destaque) MaterialTheme.typography.titleLarge else MaterialTheme.typography.bodyLarge,
            color = cor,
        )
    }
}

@Composable
private fun corResultado(centavos: Long): Color = when {
    centavos > 0 -> CoresApp.atual.positivo
    centavos < 0 -> CoresApp.atual.negativo
    else -> Color.Unspecified
}

private fun quantidade(valor: Double, unidade: String) = "${FormatacaoQuantidade.formatar(valor)} $unidade"
