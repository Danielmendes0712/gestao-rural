package br.edu.ifba.gestaorural.ui.inicio

import androidx.compose.foundation.clickable
import androidx.compose.material3.CardDefaults
import androidx.compose.ui.res.pluralStringResource
import br.edu.ifba.gestaorural.data.local.entity.Equipamento
import br.edu.ifba.gestaorural.domain.calculo.Indicadores
import br.edu.ifba.gestaorural.ui.componentes.textoPrazoManutencao
import java.time.LocalDate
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
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import br.edu.ifba.gestaorural.R
import br.edu.ifba.gestaorural.domain.model.TipoLancamento
import br.edu.ifba.gestaorural.ui.componentes.EstadoVazio
import br.edu.ifba.gestaorural.ui.componentes.LinhaLancamento
import br.edu.ifba.gestaorural.ui.componentes.TelaCarregando
import br.edu.ifba.gestaorural.ui.componentes.TituloSecao
import br.edu.ifba.gestaorural.ui.componentes.fabricaViewModel
import br.edu.ifba.gestaorural.ui.componentes.icone
import br.edu.ifba.gestaorural.util.FormatacaoData
import br.edu.ifba.gestaorural.util.FormatacaoMoeda

@Composable
fun TelaInicio(
    aoRegistrar: (TipoLancamento) -> Unit,
    aoAbrirLancamento: (TipoLancamento, Long) -> Unit,
    aoAbrirEquipamento: (Long) -> Unit,
    vm: InicioViewModel = viewModel(
        factory = fabricaViewModel {
            InicioViewModel(it.propriedadeRepository, it.lancamentoRepository, it.equipamentoRepository)
        }
    ),
) {
    val estado by vm.estado.collectAsStateWithLifecycle()
    if (estado.carregando) {
        TelaCarregando()
        return
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (estado.manutencoes.isNotEmpty()) {
            item { AvisoManutencao(estado.manutencoes, aoAbrirEquipamento) }
        }
        item {
            SeletorMes(
                texto = FormatacaoData.formatarMes(estado.mes.inicio),
                podeAvancar = estado.podeAvancar,
                aoVoltar = vm::mesAnterior,
                aoAvancar = vm::mesSeguinte,
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CartaoValor(
                    rotulo = stringResource(R.string.inicio_recebido),
                    centavos = estado.resumo.recebidoCentavos,
                    cor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                CartaoValor(
                    rotulo = stringResource(R.string.inicio_gasto),
                    centavos = estado.resumo.gastoCentavos,
                    cor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        item {
            val resultado = estado.resumo.resultadoCentavos
            CartaoValor(
                rotulo = stringResource(R.string.inicio_resultado),
                centavos = resultado,
                // Verde se positivo, vermelho se negativo (seção 8.2).
                cor = when {
                    resultado > 0 -> MaterialTheme.colorScheme.primary
                    resultado < 0 -> MaterialTheme.colorScheme.error
                    else -> MaterialTheme.colorScheme.onSurface
                },
                destaque = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                BotaoLancamento(stringResource(R.string.registrar_colheita), TipoLancamento.COLHEITA) {
                    aoRegistrar(TipoLancamento.COLHEITA)
                }
                BotaoLancamento(stringResource(R.string.registrar_venda), TipoLancamento.VENDA) {
                    aoRegistrar(TipoLancamento.VENDA)
                }
                BotaoLancamento(stringResource(R.string.registrar_gasto), TipoLancamento.GASTO) {
                    aoRegistrar(TipoLancamento.GASTO)
                }
            }
        }
        item { TituloSecao(stringResource(R.string.inicio_lancamentos_mes)) }
        if (estado.lancamentos.isEmpty()) {
            item { EstadoVazio(stringResource(R.string.inicio_sem_lancamentos)) }
        } else {
            item {
                Card(Modifier.fillMaxWidth()) {
                    estado.lancamentos.forEachIndexed { indice, lancamento ->
                        if (indice > 0) HorizontalDivider()
                        LinhaLancamento(lancamento, mostrarCultura = true) {
                            aoAbrirLancamento(lancamento.tipo, lancamento.id)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SeletorMes(texto: String, podeAvancar: Boolean, aoVoltar: () -> Unit, aoAvancar: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = aoVoltar, modifier = Modifier.size(56.dp)) {
            Icon(painterResource(R.drawable.ic_mes_anterior), stringResource(R.string.inicio_mes_anterior))
        }
        Text(
            texto,
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f),
        )
        IconButton(onClick = aoAvancar, enabled = podeAvancar, modifier = Modifier.size(56.dp)) {
            Icon(painterResource(R.drawable.ic_mes_seguinte), stringResource(R.string.inicio_mes_seguinte))
        }
    }
}

@Composable
private fun CartaoValor(
    rotulo: String,
    centavos: Long,
    cor: Color,
    modifier: Modifier = Modifier,
    destaque: Boolean = false,
) {
    Card(modifier) {
        Column(Modifier.padding(16.dp)) {
            Text(rotulo, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                FormatacaoMoeda.formatarCentavos(centavos),
                style = if (destaque) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.titleLarge,
                color = cor,
            )
        }
    }
}

@Composable
private fun BotaoLancamento(texto: String, tipo: TipoLancamento, aoClicar: () -> Unit) {
    Button(
        onClick = aoClicar,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp),
    ) {
        Icon(painterResource(tipo.icone()), contentDescription = null, modifier = Modifier.size(28.dp))
        Spacer(Modifier.size(12.dp))
        Text(texto, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
    }
}

/** Aviso de manutenção próxima (RF09): até 3 equipamentos, os mais urgentes primeiro. */
@Composable
private fun AvisoManutencao(equipamentos: List<Equipamento>, aoAbrir: (Long) -> Unit) {
    val hoje = LocalDate.now()
    val visiveis = equipamentos.take(MAXIMO_AVISOS)
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(vertical = 8.dp)) {
            Row(Modifier.padding(horizontal = 16.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(painterResource(R.drawable.ic_aviso), contentDescription = null)
                Spacer(Modifier.size(8.dp))
                Text(stringResource(R.string.manutencao_aviso_titulo), style = MaterialTheme.typography.titleMedium)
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
                        .clickable { aoAbrir(equipamento.id) }
                        .heightIn(min = 48.dp)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                )
            }
            val restantes = equipamentos.size - visiveis.size
            if (restantes > 0) {
                Text(
                    pluralStringResource(R.plurals.manutencao_aviso_mais, restantes, restantes),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                )
            }
        }
    }
}

private const val MAXIMO_AVISOS = 3
