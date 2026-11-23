package br.edu.ifba.gestaorural.ui.configuracoes

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import br.edu.ifba.gestaorural.R
import br.edu.ifba.gestaorural.domain.model.UnidadeArea
import br.edu.ifba.gestaorural.ui.componentes.BotaoPrincipal
import br.edu.ifba.gestaorural.ui.componentes.CampoTexto
import br.edu.ifba.gestaorural.ui.componentes.EspacoFormulario
import br.edu.ifba.gestaorural.ui.componentes.LocalMostrarMensagem
import br.edu.ifba.gestaorural.ui.componentes.OpcoesGrandes
import br.edu.ifba.gestaorural.ui.componentes.TelaCarregando
import br.edu.ifba.gestaorural.ui.componentes.fabricaViewModel
import br.edu.ifba.gestaorural.ui.componentes.rotulo
import br.edu.ifba.gestaorural.ui.componentes.sufixo

/** Primeiro acesso: cadastro obrigatório da propriedade antes de usar o aplicativo (seção 8.1). */
@Composable
fun TelaPrimeiroAcesso(aoConcluir: () -> Unit) {
    FormularioPropriedade(
        cabecalho = {
            Text(stringResource(R.string.primeiro_acesso_titulo), style = MaterialTheme.typography.headlineMedium)
            Text(stringResource(R.string.primeiro_acesso_texto), style = MaterialTheme.typography.bodyLarge)
        },
        textoBotao = stringResource(R.string.primeiro_acesso_botao),
        aoConcluir = aoConcluir,
    )
}

/** Edição dos dados da propriedade (Configurações). */
@Composable
fun TelaPropriedadeFormulario(aoConcluir: () -> Unit) {
    val mostrar = LocalMostrarMensagem.current
    val mensagem = stringResource(R.string.msg_propriedade_salva)
    FormularioPropriedade(
        cabecalho = {},
        textoBotao = stringResource(R.string.acao_salvar),
        aoConcluir = {
            mostrar(mensagem)
            aoConcluir()
        },
    )
}

@Composable
private fun FormularioPropriedade(
    cabecalho: @Composable () -> Unit,
    textoBotao: String,
    aoConcluir: () -> Unit,
    vm: PropriedadeFormularioViewModel = viewModel(
        factory = fabricaViewModel { PropriedadeFormularioViewModel(it.propriedadeRepository) }
    ),
) {
    LaunchedEffect(vm.salvo) { if (vm.salvo) aoConcluir() }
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
        cabecalho()
        CampoTexto(
            valor = vm.nome,
            aoMudar = vm::aoMudarNome,
            rotulo = stringResource(R.string.propriedade_nome),
            dica = stringResource(R.string.propriedade_nome_dica),
            erro = vm.erroNome?.let { stringResource(it) },
        )

        Text(stringResource(R.string.propriedade_unidade_area), style = MaterialTheme.typography.titleMedium)
        Text(
            stringResource(R.string.propriedade_unidade_area_dica),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OpcoesGrandes(
            opcoes = UnidadeArea.entries,
            selecionado = vm.unidadeArea,
            titulo = { stringResource(it.rotulo()) },
            aoSelecionar = vm::aoMudarUnidade,
        )
        vm.erroUnidade?.let {
            Text(stringResource(it), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
        }

        vm.unidadeArea?.let { unidade ->
            CampoTexto(
                valor = vm.areaTexto,
                aoMudar = vm::aoMudarArea,
                rotulo = stringResource(R.string.propriedade_area_total),
                dica = stringResource(R.string.campo_opcional),
                sufixo = stringResource(unidade.sufixo()),
                teclado = KeyboardType.Decimal,
                erro = vm.erroArea?.let { stringResource(it) },
            )
        }

        BotaoPrincipal(texto = textoBotao, aoClicar = vm::salvar)
    }
}
