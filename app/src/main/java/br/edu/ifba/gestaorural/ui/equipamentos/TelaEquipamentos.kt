package br.edu.ifba.gestaorural.ui.equipamentos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.ExtendedFloatingActionButton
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
import br.edu.ifba.gestaorural.data.local.entity.Equipamento
import br.edu.ifba.gestaorural.domain.calculo.Indicadores
import br.edu.ifba.gestaorural.ui.componentes.EstadoVazio
import br.edu.ifba.gestaorural.ui.theme.CoresApp
import br.edu.ifba.gestaorural.ui.componentes.IconeCircular
import br.edu.ifba.gestaorural.ui.componentes.Espaco
import br.edu.ifba.gestaorural.ui.componentes.TelaCarregando
import br.edu.ifba.gestaorural.ui.componentes.fabricaViewModel
import br.edu.ifba.gestaorural.ui.componentes.textoPrazoManutencao
import br.edu.ifba.gestaorural.util.FormatacaoData
import java.time.LocalDate

/** Lista de equipamentos (seção 8.5). */
@Composable
fun TelaEquipamentos(
    aoAbrirEquipamento: (Long) -> Unit,
    aoNovoEquipamento: () -> Unit,
    vm: EquipamentosViewModel = viewModel(
        factory = fabricaViewModel { EquipamentosViewModel(it.propriedadeRepository, it.equipamentoRepository) }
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
            if (estado.equipamentos.isEmpty()) {
                item { EstadoVazio(stringResource(R.string.equipamentos_vazio), icone = R.drawable.ic_equipamentos) }
            }
            items(estado.equipamentos, key = { it.id }) { equipamento ->
                CartaoEquipamento(equipamento) { aoAbrirEquipamento(equipamento.id) }
            }
        }
        ExtendedFloatingActionButton(
            onClick = aoNovoEquipamento,
            icon = { Icon(painterResource(R.drawable.ic_adicionar), contentDescription = null) },
            text = { Text(stringResource(R.string.equipamento_novo)) },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
        )
    }
}

@Composable
private fun CartaoEquipamento(equipamento: Equipamento, aoClicar: () -> Unit) {
    val hoje = LocalDate.now()
    val proxima = equipamento.proximaManutencao
    val urgente = Indicadores.manutencaoProxima(proxima, hoje)
    Card(onClick = aoClicar, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(Espaco.medio), verticalAlignment = Alignment.CenterVertically) {
            IconeCircular(R.drawable.ic_equipamentos)
            Spacer(Modifier.size(Espaco.medio))
            Column(Modifier.weight(1f)) {
                Text(equipamento.nome, style = MaterialTheme.typography.titleMedium)
                if (equipamento.tipo.isNotBlank()) {
                    Text(
                        equipamento.tipo,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (proxima != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (urgente) {
                            Icon(
                                painterResource(R.drawable.ic_aviso),
                                contentDescription = null,
                                tint = CoresApp.atual.aviso,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.size(4.dp))
                        }
                        Text(
                            stringResource(
                                R.string.equipamento_manutencao_lista,
                                textoPrazoManutencao(Indicadores.diasParaManutencao(proxima, hoje)),
                                FormatacaoData.formatar(proxima),
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (urgente) CoresApp.atual.aviso else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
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
