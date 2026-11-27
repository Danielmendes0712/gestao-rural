package br.edu.ifba.gestaorural.ui.culturas

import androidx.compose.foundation.layout.Arrangement
import br.edu.ifba.gestaorural.ui.componentes.IconeCircular
import br.edu.ifba.gestaorural.ui.componentes.Espaco
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.onClick
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import br.edu.ifba.gestaorural.R
import br.edu.ifba.gestaorural.data.repository.CulturaResumo
import br.edu.ifba.gestaorural.ui.componentes.EstadoVazio
import br.edu.ifba.gestaorural.ui.componentes.TelaCarregando
import br.edu.ifba.gestaorural.ui.componentes.fabricaViewModel
import br.edu.ifba.gestaorural.ui.componentes.textoQuantidade

@Composable
fun TelaCulturas(
    aoAbrirCultura: (Long) -> Unit,
    aoNovaCultura: () -> Unit,
    vm: CulturasViewModel = viewModel(
        factory = fabricaViewModel { CulturasViewModel(it.propriedadeRepository, it.culturaRepository) }
    ),
) {
    val estado by vm.estado.collectAsStateWithLifecycle()
    if (estado.carregando) {
        TelaCarregando()
        return
    }
    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                FilterChip(
                    selected = estado.mostrarInativas,
                    onClick = vm::alternarInativas,
                    label = { Text(stringResource(R.string.culturas_mostrar_inativas)) },
                )
            }
            if (estado.culturas.isEmpty()) {
                item { EstadoVazio(stringResource(R.string.culturas_vazio), icone = R.drawable.ic_culturas) }
            }
            items(estado.culturas, key = { it.cultura.id }) { resumo ->
                CartaoCultura(resumo, aoClicar = { aoAbrirCultura(resumo.cultura.id) })
            }
        }
        ExtendedFloatingActionButton(
            onClick = aoNovaCultura,
            icon = { Icon(painterResource(R.drawable.ic_adicionar), contentDescription = null) },
            text = { Text(stringResource(R.string.cultura_nova)) },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
        )
    }
}

@Composable
private fun CartaoCultura(resumo: CulturaResumo, aoClicar: () -> Unit) {
    val descricao = stringResource(R.string.cultura_ver_detalhes, resumo.cultura.nome)
    Card(
        onClick = aoClicar,
        // O leitor de tela anuncia a ação: "toque duas vezes para ver detalhes de Alface".
        modifier = Modifier
            .fillMaxWidth()
            .semantics { onClick(label = descricao) { aoClicar(); true } },
    ) {
        Row(Modifier.padding(Espaco.medio), verticalAlignment = Alignment.CenterVertically) {
            IconeCircular(R.drawable.ic_culturas)
            Spacer(Modifier.size(Espaco.medio))
            Column(Modifier.weight(1f)) {
                Text(resumo.cultura.nome, style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(R.string.cultura_producao_mes, textoQuantidade(resumo.producao, resumo.unidadePadrao)),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                resumo.area?.let {
                    Text(
                        stringResource(R.string.cultura_na_area, it.nome),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (!resumo.cultura.ativa) {
                    Text(
                        stringResource(R.string.cultura_inativa),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
            Icon(
                painterResource(R.drawable.ic_seta_direita),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
