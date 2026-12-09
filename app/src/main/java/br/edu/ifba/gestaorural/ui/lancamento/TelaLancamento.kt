package br.edu.ifba.gestaorural.ui.lancamento

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer

import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import br.edu.ifba.gestaorural.R
import br.edu.ifba.gestaorural.data.repository.ResultadoOperacao
import br.edu.ifba.gestaorural.data.local.entity.Cultura
import br.edu.ifba.gestaorural.data.local.entity.Equipamento
import br.edu.ifba.gestaorural.domain.model.CategoriaGasto
import br.edu.ifba.gestaorural.domain.model.TipoLancamento
import br.edu.ifba.gestaorural.ui.componentes.AcaoBarra
import br.edu.ifba.gestaorural.ui.componentes.BotaoComIcone
import br.edu.ifba.gestaorural.ui.componentes.ConfigurarBarraSuperior
import br.edu.ifba.gestaorural.ui.componentes.LayoutFormulario
import br.edu.ifba.gestaorural.ui.componentes.CampoData
import br.edu.ifba.gestaorural.ui.componentes.CampoTexto
import br.edu.ifba.gestaorural.ui.componentes.DialogoConfirmacao
import br.edu.ifba.gestaorural.ui.componentes.EstadoVazio
import br.edu.ifba.gestaorural.ui.componentes.LocalMostrarMensagem
import br.edu.ifba.gestaorural.ui.componentes.LocalMostrarMensagemComAcao
import br.edu.ifba.gestaorural.ui.componentes.Seletor
import br.edu.ifba.gestaorural.ui.componentes.TelaCarregando
import br.edu.ifba.gestaorural.ui.componentes.fabricaViewModel
import br.edu.ifba.gestaorural.ui.componentes.icone
import br.edu.ifba.gestaorural.ui.componentes.rotulo
import br.edu.ifba.gestaorural.ui.componentes.textoUnidadeNaLista
import br.edu.ifba.gestaorural.util.FormatacaoMoeda

@Composable
fun TelaLancamento(
    aoConcluir: () -> Unit,
    aoCadastrarCultura: () -> Unit,
    vm: LancamentoViewModel = viewModel(
        factory = fabricaViewModel {
            LancamentoViewModel(
                createSavedStateHandle(),
                it.propriedadeRepository,
                it.culturaRepository,
                it.unidadeMedidaRepository,
                it.lancamentoRepository,
            )
        }
    ),
) {
    val mostrar = LocalMostrarMensagem.current
    val mostrarComAcao = LocalMostrarMensagemComAcao.current
    val mensagem = vm.concluido?.let { stringResource(it) }
    val textoDesfazer = stringResource(R.string.acao_desfazer)
    val textoRestaurado = stringResource(R.string.msg_lancamento_restaurado)
    val textoNaoRestaurado = stringResource(R.string.msg_lancamento_nao_restaurado)
    LaunchedEffect(mensagem) {
        if (mensagem != null) {
            if (vm.apagado != null) {
                mostrarComAcao(mensagem, textoDesfazer) {
                    val restaurado = vm.desfazerExclusao() is ResultadoOperacao.Sucesso
                    mostrar(if (restaurado) textoRestaurado else textoNaoRestaurado)
                }
            } else {
                mostrar(mensagem)
            }
            aoConcluir()
        }
    }
    if (vm.carregando) {
        TelaCarregando()
        return
    }
    BackHandler(enabled = vm.alterado && vm.concluido == null, onBack = vm::pedirDescarte)

    val descricaoExcluir = stringResource(R.string.lancamento_excluir)
    ConfigurarBarraSuperior(
        acao = if (vm.edicao) AcaoBarra(R.drawable.ic_excluir, descricaoExcluir, vm::pedirExclusao) else null,
    )

    LayoutFormulario(textoBotao = stringResource(R.string.acao_salvar), aoConfirmar = vm::salvar) {
        CampoData(data = vm.data, aoMudar = vm::aoMudarData, rotulo = stringResource(R.string.lancamento_data))

        when (vm.tipo) {
            TipoLancamento.COLHEITA, TipoLancamento.VENDA -> CamposColheitaOuVenda(vm, aoCadastrarCultura)
            TipoLancamento.GASTO -> CamposGasto(vm)
        }

        vm.erroGeral?.let {
            Text(stringResource(it), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyLarge)
        }
    }

    if (vm.confirmarDescarte) {
        DialogoConfirmacao(
            titulo = stringResource(R.string.lancamento_descartar_titulo),
            texto = stringResource(R.string.lancamento_descartar_texto),
            textoConfirmar = stringResource(R.string.acao_descartar),
            aoConfirmar = {
                vm.cancelarDescarte()
                aoConcluir()
            },
            aoCancelar = vm::cancelarDescarte,
            destrutivo = true,
        )
    }

    if (vm.confirmarExclusao) {
        DialogoConfirmacao(
            titulo = stringResource(R.string.lancamento_excluir_titulo),
            texto = stringResource(R.string.lancamento_excluir_texto),
            textoConfirmar = stringResource(R.string.acao_excluir),
            aoConfirmar = vm::excluir,
            aoCancelar = vm::cancelarExclusao,
            destrutivo = true,
        )
    }
}

/** Colheita e venda: cultura → unidade → quantidade → (venda) valor total. */
@Composable
private fun CamposColheitaOuVenda(vm: LancamentoViewModel, aoCadastrarCultura: () -> Unit) {
    if (vm.culturas.isEmpty()) {
        EstadoVazio(
            texto = stringResource(R.string.lancamento_sem_culturas),
            icone = R.drawable.ic_culturas,
            acao = {
                BotaoComIcone(
                    texto = stringResource(R.string.lancamento_cadastrar_cultura),
                    icone = R.drawable.ic_adicionar,
                    aoClicar = aoCadastrarCultura,
                )
            },
        )
        return
    }
    Seletor(
        rotulo = stringResource(R.string.lancamento_cultura),
        opcoes = vm.culturas,
        selecionado = vm.cultura,
        textoDe = { it.nome },
        aoSelecionar = vm::selecionarCultura,
        erro = vm.erroCultura?.let { stringResource(it) },
    )
    if (vm.cultura != null) {
        Seletor(
            rotulo = stringResource(R.string.lancamento_unidade),
            opcoes = vm.unidades,
            selecionado = vm.unidade,
            textoDe = { textoUnidadeNaLista(it) },
            aoSelecionar = vm::aoMudarUnidade,
            erro = vm.erroUnidade?.let { stringResource(it) },
        )
    }
    CampoTexto(
        valor = vm.quantidadeTexto,
        aoMudar = vm::aoMudarQuantidade,
        rotulo = stringResource(R.string.lancamento_quantidade),
        sufixo = vm.sufixoQuantidade,
        teclado = KeyboardType.Decimal,
        erro = vm.erroQuantidade?.let { stringResource(it) },
    )
    if (vm.tipo == TipoLancamento.VENDA) {
        CampoTexto(
            valor = vm.valorTexto,
            aoMudar = vm::aoMudarValor,
            rotulo = stringResource(R.string.lancamento_valor_total),
            prefixo = stringResource(R.string.lancamento_prefixo_real),
            teclado = KeyboardType.Decimal,
            erro = vm.erroValor?.let { stringResource(it) },
            dica = precoPorUnidade(vm),
        )
    }
}

/** "R$ 2,00 por maço", enquanto quantidade e valor forem válidos. */
@Composable
private fun precoPorUnidade(vm: LancamentoViewModel): String? {
    val centavos = vm.precoPorUnidadeCentavos ?: return null
    val unidade = vm.unidade ?: return null
    return stringResource(R.string.lancamento_preco_por_unidade, FormatacaoMoeda.formatarCentavos(centavos), unidade.nome)
}

/** Gasto: valor → categoria → cultura (opcional) → equipamento (opcional) → descrição (opcional). */
@Composable
private fun CamposGasto(vm: LancamentoViewModel) {
    CampoTexto(
        valor = vm.valorTexto,
        aoMudar = vm::aoMudarValor,
        rotulo = stringResource(R.string.lancamento_valor_gasto),
        prefixo = stringResource(R.string.lancamento_prefixo_real),
        teclado = KeyboardType.Decimal,
        erro = vm.erroValor?.let { stringResource(it) },
    )

    Text(stringResource(R.string.lancamento_categoria), style = MaterialTheme.typography.titleMedium)
    GradeCategorias(selecionada = vm.categoria, aoSelecionar = vm::aoMudarCategoria)
    vm.erroCategoria?.let {
        Text(stringResource(it), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
    }

    val gastoGeral = stringResource(R.string.lancamento_gasto_geral)
    Seletor<Cultura?>(
        rotulo = stringResource(R.string.lancamento_cultura_gasto),
        opcoes = listOf<Cultura?>(null) + vm.culturas,
        selecionado = vm.culturaDoGasto,
        textoDe = { it?.nome ?: gastoGeral },
        aoSelecionar = vm::aoMudarCulturaDoGasto,
        textoVazio = gastoGeral,
    )

    // O cadastro de equipamentos chega na etapa 5; o campo só aparece se houver algum.
    if (vm.equipamentos.isNotEmpty()) {
        val nenhum = stringResource(R.string.lancamento_sem_equipamento)
        Seletor<Equipamento?>(
            rotulo = stringResource(R.string.lancamento_equipamento),
            opcoes = listOf<Equipamento?>(null) + vm.equipamentos,
            selecionado = vm.equipamento,
            textoDe = { it?.nome ?: nenhum },
            aoSelecionar = vm::aoMudarEquipamento,
            dica = stringResource(R.string.campo_opcional),
            textoVazio = nenhum,
        )
    }

    CampoTexto(
        valor = vm.descricao,
        aoMudar = vm::aoMudarDescricao,
        rotulo = stringResource(R.string.lancamento_descricao),
        dica = stringResource(R.string.lancamento_descricao_dica),
    )
}

/** Categorias de gasto em botões grandes com ícone, duas por linha. */
@Composable
private fun GradeCategorias(selecionada: CategoriaGasto?, aoSelecionar: (CategoriaGasto) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        CategoriaGasto.entries.chunked(2).forEach { linha ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                linha.forEach { categoria ->
                    val marcada = categoria == selecionada
                    val cores = MaterialTheme.colorScheme
                    Surface(
                        selected = marcada,
                        onClick = { aoSelecionar(categoria) },
                        shape = MaterialTheme.shapes.medium,
                        color = if (marcada) cores.primaryContainer else cores.surfaceContainerLow,
                        contentColor = if (marcada) cores.onPrimaryContainer else cores.onSurface,
                        border = BorderStroke(if (marcada) 2.dp else 1.dp, if (marcada) cores.primary else cores.outlineVariant),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 56.dp),
                    ) {
                        Row(
                            Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(painterResource(categoria.icone()), contentDescription = null)
                            Spacer(Modifier.size(8.dp))
                            Text(stringResource(categoria.rotulo()), style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
                if (linha.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}
