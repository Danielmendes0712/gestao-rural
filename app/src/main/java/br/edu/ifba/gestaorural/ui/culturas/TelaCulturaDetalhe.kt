package br.edu.ifba.gestaorural.ui.culturas

import androidx.compose.foundation.clickable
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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import br.edu.ifba.gestaorural.R
import br.edu.ifba.gestaorural.data.repository.ItemLancamento
import br.edu.ifba.gestaorural.domain.model.TipoLancamento
import br.edu.ifba.gestaorural.ui.componentes.AcaoBarra
import br.edu.ifba.gestaorural.ui.componentes.BotaoAdicionar
import br.edu.ifba.gestaorural.ui.componentes.BotaoComIcone
import br.edu.ifba.gestaorural.ui.componentes.ColetarMensagens
import br.edu.ifba.gestaorural.ui.componentes.ConfigurarBarraSuperior
import br.edu.ifba.gestaorural.ui.componentes.Espaco
import br.edu.ifba.gestaorural.ui.componentes.DialogoConfirmacao
import br.edu.ifba.gestaorural.ui.componentes.DialogoUnidade
import br.edu.ifba.gestaorural.ui.componentes.EstadoVazio
import br.edu.ifba.gestaorural.ui.componentes.LinhaInformacao
import br.edu.ifba.gestaorural.ui.componentes.LinhaLancamento
import br.edu.ifba.gestaorural.ui.componentes.LocalMostrarMensagem
import br.edu.ifba.gestaorural.ui.componentes.TelaCarregando
import br.edu.ifba.gestaorural.ui.componentes.TituloSecao
import br.edu.ifba.gestaorural.ui.componentes.fabricaViewModel
import br.edu.ifba.gestaorural.ui.componentes.rotulo
import br.edu.ifba.gestaorural.ui.componentes.textoArea
import br.edu.ifba.gestaorural.ui.componentes.textoEquivalencia
import br.edu.ifba.gestaorural.ui.componentes.textoQuantidade

@Composable
fun TelaCulturaDetalhe(
    aoEditar: (Long) -> Unit,
    aoAbrirLancamento: (TipoLancamento, Long) -> Unit,
    aoVoltar: () -> Unit,
    vm: CulturaDetalheViewModel = viewModel(
        factory = fabricaViewModel {
            CulturaDetalheViewModel(
                createSavedStateHandle(),
                it.propriedadeRepository,
                it.culturaRepository,
                it.unidadeMedidaRepository,
                it.lancamentoRepository,
            )
        }
    ),
) {
    val estado by vm.estado.collectAsStateWithLifecycle()
    ColetarMensagens(vm.mensagens)
    val mostrar = LocalMostrarMensagem.current
    val mensagemExcluida = stringResource(R.string.msg_cultura_excluida)
    LaunchedEffect(vm.excluida) {
        if (vm.excluida) {
            mostrar(mensagemExcluida)
            aoVoltar()
        }
    }

    val detalhe = estado.detalhe
    if (estado.carregando || detalhe == null) {
        TelaCarregando()
        return
    }
    val cultura = detalhe.resumo.cultura
    val unidadeArea = estado.propriedade?.unidadeAreaPreferida

    ConfigurarBarraSuperior(
        titulo = cultura.nome,
        acao = AcaoBarra(R.drawable.ic_editar, stringResource(R.string.acao_editar)) { aoEditar(cultura.id) },
    )

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(Espaco.medio),
        verticalArrangement = Arrangement.spacedBy(Espaco.pequeno),
    ) {
        if (!cultura.ativa) {
            Text(
                stringResource(R.string.cultura_inativa_explicacao),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.error,
            )
        }

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(horizontal = Espaco.medio, vertical = 10.dp)) {
                LinhaInformacao(
                    stringResource(R.string.cultura_producao_mes_rotulo),
                    textoQuantidade(detalhe.resumo.producao, detalhe.resumo.unidadePadrao),
                )
                LinhaInformacao(stringResource(R.string.cultura_tipo), stringResource(cultura.tipoMedida.rotulo()))
                LinhaInformacao(
                    stringResource(R.string.cultura_unidade_padrao),
                    detalhe.resumo.unidadePadrao?.nome ?: "",
                )
                val area = detalhe.resumo.area
                LinhaInformacao(
                    stringResource(R.string.cultura_area),
                    when {
                        area == null -> stringResource(R.string.cultura_sem_area)
                        area.tamanhoM2 != null && unidadeArea != null ->
                            "${area.nome} (${textoArea(area.tamanhoM2, unidadeArea)})"
                        else -> area.nome
                    },
                )
            }
        }

        BotaoComIcone(
            texto = stringResource(if (cultura.ativa) R.string.cultura_inativar else R.string.cultura_reativar),
            icone = R.drawable.ic_culturas,
            aoClicar = vm::alternarAtiva,
        )

        SecaoLancamentos(
            titulo = stringResource(R.string.cultura_ultimas_colheitas),
            vazio = stringResource(R.string.cultura_sem_colheitas),
            itens = estado.lancamentos.colheitas,
            aoAbrir = aoAbrirLancamento,
        )
        SecaoLancamentos(
            titulo = stringResource(R.string.cultura_ultimas_vendas),
            vazio = stringResource(R.string.cultura_sem_vendas),
            itens = estado.lancamentos.vendas,
            aoAbrir = aoAbrirLancamento,
        )
        SecaoLancamentos(
            titulo = stringResource(R.string.cultura_ultimos_gastos),
            vazio = stringResource(R.string.cultura_sem_gastos),
            itens = estado.lancamentos.gastos,
            aoAbrir = aoAbrirLancamento,
        )

        TituloSecao(stringResource(R.string.cultura_unidades_proprias), Modifier.padding(top = 8.dp))
        Text(
            stringResource(R.string.cultura_unidades_proprias_explicacao),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (detalhe.unidadesProprias.isEmpty()) {
            EstadoVazio(stringResource(R.string.cultura_unidades_proprias_vazio), icone = R.drawable.ic_outros)
        } else {
            Card(Modifier.fillMaxWidth()) {
                detalhe.unidadesProprias.forEachIndexed { indice, unidade ->
                    if (indice > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    ListItem(
                        headlineContent = { Text(unidade.nome) },
                        supportingContent = { Text(textoEquivalencia(unidade)) },
                        trailingContent = { Icon(painterResource(R.drawable.ic_editar), stringResource(R.string.acao_editar)) },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        modifier = Modifier.clickable { vm.abrirUnidade(unidade) },
                    )
                }
            }
        }
        BotaoAdicionar(stringResource(R.string.unidade_adicionar)) { vm.abrirUnidade(null) }

        Spacer(Modifier.size(16.dp))
        TextButton(
            onClick = vm::pedirExclusao,
            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
            modifier = Modifier.heightIn(min = 48.dp),
        ) {
            Icon(painterResource(R.drawable.ic_excluir), contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.size(8.dp))
            Text(stringResource(R.string.cultura_excluir))
        }
    }

    if (vm.confirmarExclusao) {
        DialogoConfirmacao(
            titulo = stringResource(R.string.cultura_excluir_titulo),
            texto = stringResource(R.string.cultura_excluir_texto, cultura.nome),
            textoConfirmar = stringResource(R.string.acao_excluir),
            aoConfirmar = vm::excluir,
            aoCancelar = vm::cancelarExclusao,
            destrutivo = true,
        )
    }
    if (vm.oferecerInativar) {
        DialogoConfirmacao(
            titulo = stringResource(R.string.cultura_nao_pode_excluir_titulo),
            texto = stringResource(R.string.cultura_nao_pode_excluir_texto),
            textoConfirmar = stringResource(R.string.cultura_inativar),
            aoConfirmar = vm::inativarNoLugarDeExcluir,
            aoCancelar = vm::cancelarExclusao,
        )
    }
    vm.edicaoUnidade?.let { edicao ->
        DialogoUnidade(
            edicao = edicao,
            aoSalvar = vm::salvarUnidade,
            aoExcluir = vm::excluirUnidade,
            aoFechar = vm::fecharUnidade,
        )
    }
}

@Composable
private fun SecaoLancamentos(
    titulo: String,
    vazio: String,
    itens: List<ItemLancamento>,
    aoAbrir: (TipoLancamento, Long) -> Unit,
) {
    TituloSecao(titulo, Modifier.padding(top = 8.dp))
    if (itens.isEmpty()) {
        Text(vazio, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
    } else {
        Card(Modifier.fillMaxWidth()) {
            itens.forEachIndexed { indice, item ->
                if (indice > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                LinhaLancamento(item, mostrarCultura = false) { aoAbrir(item.tipo, item.id) }
            }
        }
    }
}
