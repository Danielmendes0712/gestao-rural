package br.edu.ifba.gestaorural.ui.configuracoes

import androidx.compose.foundation.clickable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.Alignment
import androidx.compose.material3.RadioButton
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import br.edu.ifba.gestaorural.R
import br.edu.ifba.gestaorural.domain.model.ModoTema
import br.edu.ifba.gestaorural.domain.model.TipoMedida
import br.edu.ifba.gestaorural.ui.componentes.BotaoAdicionar
import br.edu.ifba.gestaorural.ui.componentes.BotaoComIcone
import br.edu.ifba.gestaorural.ui.componentes.ColetarMensagens
import br.edu.ifba.gestaorural.ui.componentes.DialogoUnidade
import br.edu.ifba.gestaorural.ui.componentes.EstadoVazio
import br.edu.ifba.gestaorural.ui.componentes.LinhaInformacao
import br.edu.ifba.gestaorural.ui.componentes.TelaCarregando
import br.edu.ifba.gestaorural.ui.componentes.TituloSecao
import br.edu.ifba.gestaorural.ui.componentes.fabricaViewModel
import br.edu.ifba.gestaorural.ui.componentes.rotulo
import br.edu.ifba.gestaorural.ui.componentes.textoArea
import br.edu.ifba.gestaorural.ui.componentes.textoEquivalencia

/** Configurações: dados da propriedade, áreas e unidades gerais (seção 8.7). */
@Composable
fun TelaConfiguracoes(
    aoEditarPropriedade: () -> Unit,
    vm: ConfiguracoesViewModel = viewModel(
        factory = fabricaViewModel {
            ConfiguracoesViewModel(
                it.propriedadeRepository,
                it.areaRepository,
                it.unidadeMedidaRepository,
                it.preferenciasRepository,
            )
        }
    ),
) {
    val estado by vm.estado.collectAsStateWithLifecycle()
    val modoTema by vm.modoTema.collectAsStateWithLifecycle()
    ColetarMensagens(vm.mensagens)
    val propriedade = estado.propriedade
    if (estado.carregando || propriedade == null) {
        TelaCarregando()
        return
    }
    val unidadeArea = propriedade.unidadeAreaPreferida

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // --- Aparência ---
        TituloSecao(stringResource(R.string.config_secao_aparencia))
        Text(
            stringResource(R.string.config_aparencia_explicacao),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 8.dp),
        )
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.selectableGroup()) {
                ModoTema.entries.forEachIndexed { indice, modo ->
                    if (indice > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .selectable(
                                selected = modo == modoTema,
                                onClick = { vm.definirModoTema(modo) },
                                role = Role.RadioButton,
                            )
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = modo == modoTema, onClick = null)
                        Spacer(Modifier.size(16.dp))
                        Text(stringResource(modo.rotulo()), style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }

        // --- Propriedade ---
        TituloSecao(stringResource(R.string.config_secao_propriedade), Modifier.padding(top = 16.dp))
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                LinhaInformacao(stringResource(R.string.propriedade_nome), propriedade.nome)
                LinhaInformacao(
                    stringResource(R.string.propriedade_area_total),
                    propriedade.areaTotalM2?.let { textoArea(it, unidadeArea) }
                        ?: stringResource(R.string.nao_informado),
                )
                LinhaInformacao(stringResource(R.string.propriedade_unidade_area), stringResource(unidadeArea.rotulo()))
                BotaoComIcone(
                    texto = stringResource(R.string.acao_editar),
                    icone = R.drawable.ic_editar,
                    aoClicar = aoEditarPropriedade,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        }

        // --- Áreas ---
        TituloSecao(stringResource(R.string.config_secao_areas), Modifier.padding(top = 16.dp))
        Text(
            stringResource(R.string.config_areas_explicacao),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (estado.areas.isEmpty()) {
            EstadoVazio(stringResource(R.string.config_areas_vazio), icone = R.drawable.ic_culturas)
        } else {
            Card(Modifier.fillMaxWidth().padding(top = 8.dp)) {
                estado.areas.forEachIndexed { indice, area ->
                    if (indice > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    ListItem(
                        headlineContent = { Text(area.nome) },
                        supportingContent = {
                            Text(area.tamanhoM2?.let { textoArea(it, unidadeArea) } ?: stringResource(R.string.area_sem_tamanho))
                        },
                        trailingContent = { Icon(painterResource(R.drawable.ic_editar), stringResource(R.string.acao_editar)) },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        modifier = Modifier.clickable { vm.abrirArea(area) },
                    )
                }
            }
        }
        BotaoAdicionar(stringResource(R.string.area_adicionar)) { vm.abrirArea(null) }

        // --- Unidades gerais ---
        TituloSecao(stringResource(R.string.config_secao_unidades), Modifier.padding(top = 16.dp))
        Text(
            stringResource(R.string.config_unidades_explicacao),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        TipoMedida.entries.forEach { tipo ->
            val unidades = estado.unidadesGerais.filter { it.tipoMedida == tipo }
            if (unidades.isNotEmpty()) {
                Text(
                    stringResource(tipo.rotulo()),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 12.dp, bottom = 4.dp),
                )
                Card(Modifier.fillMaxWidth()) {
                    unidades.forEachIndexed { indice, unidade ->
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
        }
        BotaoAdicionar(stringResource(R.string.unidade_adicionar)) { vm.abrirUnidade(null) }
        Spacer(Modifier.size(24.dp))
    }

    vm.edicaoArea?.let { edicao ->
        DialogoArea(
            area = edicao.area,
            unidade = unidadeArea,
            aoSalvar = vm::salvarArea,
            aoExcluir = vm::excluirArea,
            aoFechar = vm::fecharArea,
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
