package br.edu.ifba.gestaorural.ui.equipamentos

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import br.edu.ifba.gestaorural.R
import br.edu.ifba.gestaorural.ui.componentes.BotaoPrincipal
import br.edu.ifba.gestaorural.ui.componentes.CampoDataOpcional
import br.edu.ifba.gestaorural.ui.componentes.CampoTexto
import br.edu.ifba.gestaorural.ui.componentes.EspacoFormulario
import br.edu.ifba.gestaorural.ui.componentes.LocalMostrarMensagem
import br.edu.ifba.gestaorural.ui.componentes.TelaCarregando
import br.edu.ifba.gestaorural.ui.componentes.fabricaViewModel

@Composable
fun TelaEquipamentoFormulario(
    aoConcluir: () -> Unit,
    vm: EquipamentoFormularioViewModel = viewModel(
        factory = fabricaViewModel {
            EquipamentoFormularioViewModel(createSavedStateHandle(), it.propriedadeRepository, it.equipamentoRepository)
        }
    ),
) {
    val mostrar = LocalMostrarMensagem.current
    val mensagem = stringResource(R.string.msg_equipamento_salvo)
    LaunchedEffect(vm.salvo) {
        if (vm.salvo) {
            mostrar(mensagem)
            aoConcluir()
        }
    }
    if (vm.carregando) {
        TelaCarregando()
        return
    }
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = EspacoFormulario,
    ) {
        CampoTexto(
            valor = vm.nome,
            aoMudar = vm::aoMudarNome,
            rotulo = stringResource(R.string.equipamento_nome),
            dica = stringResource(R.string.equipamento_nome_dica),
            erro = vm.erroNome?.let { stringResource(it) },
        )
        CampoTexto(
            valor = vm.tipo,
            aoMudar = vm::aoMudarTipo,
            rotulo = stringResource(R.string.equipamento_tipo),
            dica = stringResource(R.string.equipamento_tipo_dica),
        )
        CampoDataOpcional(
            data = vm.dataAquisicao,
            aoMudar = vm::aoMudarAquisicao,
            rotulo = stringResource(R.string.equipamento_aquisicao),
            permitirFuturo = false,
            dica = stringResource(R.string.campo_opcional),
        )
        CampoDataOpcional(
            data = vm.proximaManutencao,
            aoMudar = vm::aoMudarProximaManutencao,
            rotulo = stringResource(R.string.equipamento_proxima_manutencao),
            permitirFuturo = true,
            dica = stringResource(R.string.equipamento_proxima_manutencao_dica),
        )
        BotaoPrincipal(texto = stringResource(R.string.acao_salvar), aoClicar = vm::salvar)
    }
}
