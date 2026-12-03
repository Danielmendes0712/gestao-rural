package br.edu.ifba.gestaorural.ui.inicio

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import br.edu.ifba.gestaorural.R
import br.edu.ifba.gestaorural.data.local.entity.Equipamento
import br.edu.ifba.gestaorural.data.repository.ItemLancamento
import br.edu.ifba.gestaorural.domain.calculo.Indicadores
import br.edu.ifba.gestaorural.domain.model.ResumoFinanceiro
import br.edu.ifba.gestaorural.domain.model.TipoLancamento
import br.edu.ifba.gestaorural.ui.componentes.BotaoPrincipal
import br.edu.ifba.gestaorural.ui.componentes.Espaco
import br.edu.ifba.gestaorural.ui.componentes.EstadoVazio
import br.edu.ifba.gestaorural.ui.componentes.LinhaLancamento
import br.edu.ifba.gestaorural.ui.componentes.TelaCarregando
import br.edu.ifba.gestaorural.ui.componentes.TituloSecao
import br.edu.ifba.gestaorural.ui.componentes.fabricaViewModel
import br.edu.ifba.gestaorural.ui.componentes.icone
import br.edu.ifba.gestaorural.ui.componentes.textoPrazoManutencao
import br.edu.ifba.gestaorural.ui.theme.CoresApp
import br.edu.ifba.gestaorural.util.FormatacaoData
import br.edu.ifba.gestaorural.util.FormatacaoMoeda
import java.time.LocalDate

/** Tela inicial (seção 8.2): resumo do mês, atalhos de lançamento e lançamentos do mês. */
@Composable
fun TelaInicio(
    aoRegistrar: (TipoLancamento) -> Unit,
    aoAbrirLancamento: (TipoLancamento, Long) -> Unit,
    aoAbrirEquipamento: (Long) -> Unit,
    aoCadastrarCultura: () -> Unit,
    vm: InicioViewModel = viewModel(
        factory = fabricaViewModel {
            InicioViewModel(
                it.propriedadeRepository,
                it.culturaRepository,
                it.lancamentoRepository,
                it.equipamentoRepository,
            )
        }
    ),
) {
    val estado by vm.estado.collectAsStateWithLifecycle()
    if (estado.carregando) {
        TelaCarregando()
        return
    }
    val grupos = estado.lancamentos.groupBy { it.data }

    LazyColumn(
        contentPadding = PaddingValues(start = Espaco.medio, end = Espaco.medio, bottom = Espaco.grande),
        verticalArrangement = Arrangement.spacedBy(Espaco.medio),
    ) {
        if (estado.manutencoes.isNotEmpty()) {
            item { AvisoManutencao(estado.manutencoes, aoAbrirEquipamento) }
        }
        if (estado.primeiroUso) {
            item { CartaoPrimeirosPassos(aoCadastrarCultura) }
        }
        item {
            SeletorMes(
                texto = FormatacaoData.formatarMes(estado.mes.inicio),
                podeAvancar = estado.podeAvancar,
                aoVoltar = vm::mesAnterior,
                aoAvancar = vm::mesSeguinte,
            )
        }
        item { CartaoResumo(estado.resumo) }
        item {
            Column {
                TituloSecao(stringResource(R.string.inicio_registrar))
                Row(horizontalArrangement = Arrangement.spacedBy(Espaco.pequeno)) {
                    AtalhoLancamento(TipoLancamento.COLHEITA, R.string.tipo_colheita, R.string.registrar_colheita, aoRegistrar, Modifier.weight(1f))
                    AtalhoLancamento(TipoLancamento.VENDA, R.string.tipo_venda, R.string.registrar_venda, aoRegistrar, Modifier.weight(1f))
                    AtalhoLancamento(TipoLancamento.GASTO, R.string.tipo_gasto, R.string.registrar_gasto, aoRegistrar, Modifier.weight(1f))
                }
            }
        }
        item { TituloSecao(stringResource(R.string.inicio_lancamentos_mes)) }
        if (grupos.isEmpty()) {
            item { EstadoVazio(stringResource(R.string.inicio_sem_lancamentos), icone = R.drawable.ic_gasto) }
        }
        grupos.forEach { (data, itens) ->
            item(key = data.toString()) { GrupoDoDia(data, itens, aoAbrirLancamento) }
        }
    }
}

/** Guia de primeiro uso: some sozinho quando a primeira cultura é cadastrada. */
@Composable
private fun CartaoPrimeirosPassos(aoCadastrarCultura: () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(Espaco.medio), verticalArrangement = Arrangement.spacedBy(Espaco.pequeno)) {
            Text(stringResource(R.string.inicio_primeiros_passos), style = MaterialTheme.typography.titleMedium)
            listOf(
                R.string.inicio_passo_culturas,
                R.string.inicio_passo_registrar,
                R.string.inicio_passo_relatorios,
            ).forEach { Text(stringResource(it), style = MaterialTheme.typography.bodyLarge) }
            BotaoPrincipal(stringResource(R.string.inicio_cadastrar_cultura), aoCadastrarCultura)
        }
    }
}

@Composable
private fun SeletorMes(texto: String, podeAvancar: Boolean, aoVoltar: () -> Unit, aoAvancar: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = aoVoltar, modifier = Modifier.size(48.dp)) {
            Icon(painterResource(R.drawable.ic_mes_anterior), stringResource(R.string.inicio_mes_anterior))
        }
        Text(
            texto,
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f),
        )
        IconButton(onClick = aoAvancar, enabled = podeAvancar, modifier = Modifier.size(48.dp)) {
            Icon(painterResource(R.drawable.ic_mes_seguinte), stringResource(R.string.inicio_mes_seguinte))
        }
    }
}

/** Um cartão só: resultado em destaque; recebido e gasto abaixo. */
@Composable
private fun CartaoResumo(resumo: ResumoFinanceiro) {
    val significado = CoresApp.atual
    val resultado = resumo.resultadoCentavos
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(Espaco.medio)) {
            Text(
                stringResource(R.string.inicio_resultado_mes),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                FormatacaoMoeda.formatarCentavos(resultado),
                style = MaterialTheme.typography.displaySmall,
                // Verde se positivo, vermelho se negativo (seção 8.2).
                color = when {
                    resultado > 0 -> significado.positivo
                    resultado < 0 -> significado.negativo
                    else -> MaterialTheme.colorScheme.onSurface
                },
            )
            HorizontalDivider(
                Modifier.padding(vertical = 12.dp),
                color = MaterialTheme.colorScheme.outlineVariant,
            )
            Row {
                ValorPequeno(stringResource(R.string.inicio_recebido), resumo.recebidoCentavos, Modifier.weight(1f))
                ValorPequeno(stringResource(R.string.inicio_gasto), resumo.gastoCentavos, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun ValorPequeno(rotulo: String, centavos: Long, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(rotulo, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(FormatacaoMoeda.formatarCentavos(centavos), style = MaterialTheme.typography.titleMedium)
    }
}

/** Bloco de atalho: ícone em cima e texto embaixo. Lido como "Registrar colheita" pelo leitor de tela. */
@Composable
private fun AtalhoLancamento(
    tipo: TipoLancamento,
    rotulo: Int,
    descricao: Int,
    aoRegistrar: (TipoLancamento) -> Unit,
    modifier: Modifier = Modifier,
) {
    val textoDescricao = stringResource(descricao)
    Surface(
        onClick = { aoRegistrar(tipo) },
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = modifier
            .heightIn(min = 96.dp)
            .semantics { contentDescription = textoDescricao },
    ) {
        Column(
            Modifier.padding(vertical = Espaco.medio, horizontal = Espaco.pequeno),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Espaco.pequeno),
        ) {
            Icon(painterResource(tipo.icone()), contentDescription = null, modifier = Modifier.size(28.dp))
            Text(stringResource(rotulo), style = MaterialTheme.typography.labelLarge, maxLines = 1)
        }
    }
}

/** Lançamentos de um dia: "Hoje", "Ontem" ou a data. */
@Composable
private fun GrupoDoDia(
    data: LocalDate,
    itens: List<ItemLancamento>,
    aoAbrir: (TipoLancamento, Long) -> Unit,
) {
    val hoje = LocalDate.now()
    val titulo = when (data) {
        hoje -> stringResource(R.string.inicio_hoje)
        hoje.minusDays(1) -> stringResource(R.string.inicio_ontem)
        else -> FormatacaoData.formatar(data)
    }
    Column(verticalArrangement = Arrangement.spacedBy(Espaco.pequeno)) {
        Text(titulo, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Card(Modifier.fillMaxWidth()) {
            itens.forEachIndexed { indice, item ->
                if (indice > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                LinhaLancamento(item, mostrarCultura = true, mostrarData = false) { aoAbrir(item.tipo, item.id) }
            }
        }
    }
}

/** Aviso de manutenção próxima (RF09), em tom de alerta suave. */
@Composable
private fun AvisoManutencao(equipamentos: List<Equipamento>, aoAbrir: (Long) -> Unit) {
    val hoje = LocalDate.now()
    val significado = CoresApp.atual
    val visiveis = equipamentos.take(MAXIMO_AVISOS)
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = significado.avisoContainer,
        contentColor = significado.onAvisoContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(vertical = Espaco.pequeno)) {
            Row(
                Modifier.padding(horizontal = Espaco.medio, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(painterResource(R.drawable.ic_aviso), contentDescription = null, tint = significado.aviso)
                Spacer(Modifier.size(Espaco.pequeno))
                // O título considera todos os avisos, não só os visíveis, para não esconder um atraso.
                val atrasada = Indicadores.algumaManutencaoAtrasada(equipamentos.map { it.proximaManutencao }, hoje)
                Text(
                    stringResource(
                        if (atrasada) R.string.manutencao_aviso_titulo_atrasada else R.string.manutencao_aviso_titulo
                    ),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            visiveis.forEach { equipamento ->
                val data = equipamento.proximaManutencao ?: return@forEach
                Text(
                    stringResource(
                        R.string.manutencao_aviso_item,
                        equipamento.nome,
                        textoPrazoManutencao(Indicadores.diasParaManutencao(data, hoje)),
                        FormatacaoData.formatar(data),
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(role = Role.Button) { aoAbrir(equipamento.id) }
                        .heightIn(min = 48.dp)
                        .padding(horizontal = Espaco.medio, vertical = 12.dp),
                )
            }
            val restantes = equipamentos.size - visiveis.size
            if (restantes > 0) {
                Text(
                    pluralStringResource(R.plurals.manutencao_aviso_mais, restantes, restantes),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(horizontal = Espaco.medio, vertical = 4.dp),
                )
            }
        }
    }
}

private const val MAXIMO_AVISOS = 3

