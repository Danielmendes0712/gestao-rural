package br.edu.ifba.gestaorural.ui.culturas

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import br.edu.ifba.gestaorural.R
import br.edu.ifba.gestaorural.data.local.entity.Area
import br.edu.ifba.gestaorural.domain.model.TipoMedida
import br.edu.ifba.gestaorural.ui.componentes.BotaoAdicionar
import br.edu.ifba.gestaorural.ui.componentes.DialogoUnidade
import br.edu.ifba.gestaorural.ui.componentes.EdicaoUnidade
import br.edu.ifba.gestaorural.ui.componentes.LayoutFormulario
import br.edu.ifba.gestaorural.ui.componentes.CampoTexto
import br.edu.ifba.gestaorural.ui.componentes.DialogoConfirmacao
import br.edu.ifba.gestaorural.ui.componentes.LocalMostrarMensagem
import br.edu.ifba.gestaorural.ui.componentes.OpcoesGrandes
import br.edu.ifba.gestaorural.ui.componentes.Seletor
import br.edu.ifba.gestaorural.ui.componentes.TelaCarregando
import br.edu.ifba.gestaorural.ui.componentes.exemplos
import br.edu.ifba.gestaorural.ui.componentes.fabricaViewModel
import br.edu.ifba.gestaorural.ui.componentes.rotulo

@Composable
fun TelaCulturaFormulario(
    aoConcluir: () -> Unit,
    vm: CulturaFormularioViewModel = viewModel(
        factory = fabricaViewModel {
            CulturaFormularioViewModel(
                createSavedStateHandle(),
                it.propriedadeRepository,
                it.culturaRepository,
                it.unidadeMedidaRepository,
                it.areaRepository,
            )
        }
    ),
) {
    val mostrar = LocalMostrarMensagem.current
    val mensagemSalvo = stringResource(R.string.msg_cultura_salva)
    LaunchedEffect(vm.salvo) {
        if (vm.salvo) {
            mostrar(mensagemSalvo)
            aoConcluir()
        }
    }
    if (vm.carregando) {
        TelaCarregando()
        return
    }

    LayoutFormulario(textoBotao = stringResource(R.string.acao_salvar), aoConfirmar = { vm.salvar() }) {
        CampoTexto(
            valor = vm.nome,
            aoMudar = vm::aoMudarNome,
            rotulo = stringResource(R.string.cultura_nome),
            dica = stringResource(R.string.cultura_nome_dica),
            erro = vm.erroNome?.let { stringResource(it) },
        )

        Text(stringResource(R.string.cultura_tipo_pergunta), style = MaterialTheme.typography.titleMedium)
        OpcoesGrandes(
            opcoes = TipoMedida.entries,
            selecionado = vm.tipo,
            titulo = { stringResource(it.rotulo()) },
            descricao = { stringResource(it.exemplos()) },
            aoSelecionar = vm::aoMudarTipo,
            habilitado = !vm.tipoBloqueado,
        )
        if (vm.tipoBloqueado) {
            Text(
                stringResource(R.string.cultura_tipo_bloqueado),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        vm.erroTipo?.let {
            Text(stringResource(it), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
        }

        if (vm.tipo != null) {
            Seletor(
                rotulo = stringResource(R.string.cultura_unidade_padrao),
                opcoes = vm.unidadesDisponiveis,
                selecionado = vm.unidadePadrao,
                textoDe = { it.nome },
                aoSelecionar = vm::aoMudarUnidade,
                dica = stringResource(R.string.cultura_unidade_padrao_dica),
                erro = vm.erroUnidade?.let { stringResource(it) },
            )
            BotaoAdicionar(texto = stringResource(R.string.cultura_criar_unidade), aoClicar = vm::abrirNovaUnidade)
        }

        val semArea = stringResource(R.string.cultura_sem_area)
        Seletor<Area?>(
            rotulo = stringResource(R.string.cultura_area),
            opcoes = listOf<Area?>(null) + vm.areas,
            selecionado = vm.area,
            textoDe = { it?.nome ?: semArea },
            aoSelecionar = vm::aoMudarArea,
            dica = stringResource(
                if (vm.areas.isEmpty()) R.string.cultura_area_dica_vazia else R.string.cultura_area_dica
            ),
            textoVazio = semArea,
        )

        vm.erroGeral?.let {
            Text(stringResource(it), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyLarge)
        }
    }

    if (vm.criandoUnidade) {
        DialogoUnidade(
            edicao = EdicaoUnidade(unidade = null, tipoFixo = vm.tipo, conversaoBloqueada = false),
            aoSalvar = vm::aoCriarUnidade,
            aoExcluir = null,
            aoFechar = vm::fecharNovaUnidade,
        )
    }

    vm.confirmarRemocao?.let { quantidade ->
        DialogoConfirmacao(
            titulo = stringResource(R.string.cultura_trocar_tipo_titulo),
            texto = pluralStringResource(R.plurals.cultura_trocar_tipo_texto, quantidade, quantidade),
            textoConfirmar = stringResource(R.string.cultura_trocar_tipo_confirmar),
            aoConfirmar = { vm.salvar(confirmado = true) },
            aoCancelar = vm::cancelarConfirmacao,
            destrutivo = true,
        )
    }
}
