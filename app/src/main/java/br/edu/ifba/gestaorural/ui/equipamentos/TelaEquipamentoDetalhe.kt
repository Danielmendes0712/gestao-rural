package br.edu.ifba.gestaorural.ui.equipamentos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import br.edu.ifba.gestaorural.R
import br.edu.ifba.gestaorural.domain.calculo.Indicadores
import br.edu.ifba.gestaorural.domain.model.TipoLancamento
import br.edu.ifba.gestaorural.ui.componentes.AcaoBarra
import br.edu.ifba.gestaorural.ui.componentes.ConfigurarBarraSuperior
import br.edu.ifba.gestaorural.ui.componentes.Espaco
import br.edu.ifba.gestaorural.ui.componentes.DialogoConfirmacao
import br.edu.ifba.gestaorural.ui.componentes.LinhaInformacao
import br.edu.ifba.gestaorural.ui.componentes.LinhaLancamento
import br.edu.ifba.gestaorural.ui.componentes.LocalMostrarMensagem
import br.edu.ifba.gestaorural.ui.componentes.TelaCarregando
import br.edu.ifba.gestaorural.ui.componentes.TituloSecao
import br.edu.ifba.gestaorural.ui.componentes.fabricaViewModel
import br.edu.ifba.gestaorural.ui.componentes.textoPrazoManutencao
import br.edu.ifba.gestaorural.ui.theme.CoresApp
import br.edu.ifba.gestaorural.util.FormatacaoData
import br.edu.ifba.gestaorural.util.FormatacaoMoeda
import java.time.LocalDate

/** Detalhe do equipamento: total gasto, histórico de gastos e próxima manutenção (seção 8.5). */
@Composable
fun TelaEquipamentoDetalhe(
    aoEditar: (Long) -> Unit,
    aoAbrirLancamento: (TipoLancamento, Long) -> Unit,
    aoVoltar: () -> Unit,
    vm: EquipamentoDetalheViewModel = viewModel(
        factory = fabricaViewModel { EquipamentoDetalheViewModel(createSavedStateHandle(), it.equipamentoRepository) }
    ),
) {
    val estado by vm.estado.collectAsStateWithLifecycle()
    val mostrar = LocalMostrarMensagem.current
    val mensagemExcluido = stringResource(R.string.msg_equipamento_excluido)
    LaunchedEffect(vm.excluido) {
        if (vm.excluido) {
            mostrar(mensagemExcluido)
            aoVoltar()
        }
    }
    val detalhe = estado.detalhe
    if (estado.carregando || detalhe == null) {
        TelaCarregando()
        return
    }
    val equipamento = detalhe.equipamento
    val hoje = LocalDate.now()
    val naoInformado = stringResource(R.string.nao_informado)

    ConfigurarBarraSuperior(
        titulo = equipamento.nome,
        acao = AcaoBarra(R.drawable.ic_editar, stringResource(R.string.acao_editar)) { aoEditar(equipamento.id) },
    )

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(Espaco.medio),
        verticalArrangement = Arrangement.spacedBy(Espaco.pequeno),
    ) {
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text(
                    stringResource(R.string.equipamento_total_gasto),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    FormatacaoMoeda.formatarCentavos(detalhe.totalGastoCentavos),
                    style = MaterialTheme.typography.displaySmall,
                )
                HorizontalDivider(Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant)
                LinhaInformacao(stringResource(R.string.equipamento_tipo), equipamento.tipo.ifBlank { naoInformado })
                LinhaInformacao(
                    stringResource(R.string.equipamento_aquisicao),
                    equipamento.dataAquisicao?.let(FormatacaoData::formatar) ?: naoInformado,
                )
                val proxima = equipamento.proximaManutencao
                val urgente = Indicadores.manutencaoProxima(proxima, hoje)
                Column(Modifier.padding(vertical = 4.dp)) {
                    Text(
                        stringResource(R.string.equipamento_proxima_manutencao),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        if (proxima == null) {
                            stringResource(R.string.equipamento_sem_manutencao)
                        } else {
                            "${FormatacaoData.formatar(proxima)} (${textoPrazoManutencao(Indicadores.diasParaManutencao(proxima, hoje))})"
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (urgente) CoresApp.atual.aviso else MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }

        TituloSecao(stringResource(R.string.equipamento_historico), Modifier.padding(top = 8.dp))
        if (detalhe.gastos.isEmpty()) {
            Text(
                stringResource(R.string.equipamento_sem_gastos),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            Card(Modifier.fillMaxWidth()) {
                detalhe.gastos.forEachIndexed { indice, item ->
                    if (indice > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    LinhaLancamento(item, mostrarCultura = true) { aoAbrirLancamento(item.tipo, item.id) }
                }
            }
        }

        Spacer(Modifier.size(16.dp))
        TextButton(
            onClick = vm::pedirExclusao,
            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
            modifier = Modifier.heightIn(min = 48.dp),
        ) {
            Icon(painterResource(R.drawable.ic_excluir), contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.size(8.dp))
            Text(stringResource(R.string.equipamento_excluir))
        }
    }

    if (vm.confirmarExclusao) {
        DialogoConfirmacao(
            titulo = stringResource(R.string.equipamento_excluir_titulo),
            texto = stringResource(R.string.equipamento_excluir_texto, equipamento.nome),
            textoConfirmar = stringResource(R.string.acao_excluir),
            aoConfirmar = vm::excluir,
            aoCancelar = vm::fecharDialogos,
            destrutivo = true,
        )
    }
    if (vm.avisarEmUso) {
        AlertDialog(
            onDismissRequest = vm::fecharDialogos,
            title = { Text(stringResource(R.string.equipamento_nao_pode_excluir_titulo)) },
            text = { Text(stringResource(R.string.equipamento_nao_pode_excluir_texto), style = MaterialTheme.typography.bodyLarge) },
            confirmButton = { TextButton(onClick = vm::fecharDialogos) { Text(stringResource(R.string.acao_entendi)) } },
        )
    }
}
