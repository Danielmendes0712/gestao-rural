package br.edu.ifba.gestaorural.ui.componentes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import br.edu.ifba.gestaorural.R
import br.edu.ifba.gestaorural.data.local.entity.UnidadeMedida
import br.edu.ifba.gestaorural.domain.calculo.RegrasCadastro
import br.edu.ifba.gestaorural.domain.model.TipoMedida
import br.edu.ifba.gestaorural.util.FormatacaoQuantidade

/** Unidade sendo criada ou editada em um diálogo. */
data class EdicaoUnidade(
    /** Nulo = nova unidade. */
    val unidade: UnidadeMedida?,
    /** Preenchido para unidades próprias: o tipo é sempre o da cultura. */
    val tipoFixo: TipoMedida?,
    /** Já usada em colheita ou venda: só o nome pode mudar. */
    val conversaoBloqueada: Boolean,
)

/**
 * Diálogo de cadastro de unidade. Em vez do "fator para base", pergunta
 * "quantos kg pesa 1 ..." (peso) ou "quantas unidades tem 1 ..." (quantidade).
 */
@Composable
fun DialogoUnidade(
    edicao: EdicaoUnidade,
    aoSalvar: (nome: String, tipo: TipoMedida, fatorParaBase: Double) -> Unit,
    aoExcluir: ((UnidadeMedida) -> Unit)?,
    aoFechar: () -> Unit,
) {
    val original = edicao.unidade
    val textoInicial = original?.let {
        FormatacaoQuantidade.formatar(
            RegrasCadastro.entradaDoFator(it.fatorParaBase, it.tipoMedida), casasDecimais = 3
        )
    } ?: ""

    var nome by rememberSaveable { mutableStateOf(original?.nome ?: "") }
    var tipo by rememberSaveable { mutableStateOf(original?.tipoMedida ?: edicao.tipoFixo) }
    var valor by rememberSaveable { mutableStateOf(textoInicial) }
    var erroNome by remember { mutableStateOf(false) }
    var erroTipo by remember { mutableStateOf(false) }
    var erroValor by remember { mutableStateOf(false) }
    var confirmarExclusao by remember { mutableStateOf(false) }

    fun salvar() {
        val tipoEscolhido = tipo
        val numero = FormatacaoQuantidade.lerQuantidade(valor)
        erroNome = !RegrasCadastro.nomeValido(nome)
        erroTipo = tipoEscolhido == null
        erroValor = !edicao.conversaoBloqueada && !RegrasCadastro.valorPositivo(numero)
        if (erroNome || erroTipo || erroValor || tipoEscolhido == null) return

        // Mantém o fator exato quando a conversão não foi alterada.
        val fator = if (original != null && (edicao.conversaoBloqueada || valor == textoInicial) &&
            tipoEscolhido == original.tipoMedida
        ) {
            original.fatorParaBase
        } else {
            RegrasCadastro.fatorDaEntrada(numero!!, tipoEscolhido)
        }
        aoSalvar(nome.trim(), tipoEscolhido, fator)
    }

    AlertDialog(
        onDismissRequest = aoFechar,
        title = {
            Text(stringResource(if (original == null) R.string.unidade_nova else R.string.unidade_editar))
        },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                CampoTexto(
                    valor = nome,
                    aoMudar = { nome = it; erroNome = false },
                    rotulo = stringResource(R.string.unidade_nome),
                    dica = stringResource(R.string.unidade_nome_dica),
                    erro = if (erroNome) stringResource(R.string.erro_informe_nome) else null,
                )
                if (edicao.tipoFixo == null) {
                    Text(stringResource(R.string.unidade_mede), style = MaterialTheme.typography.titleMedium)
                    OpcoesGrandes(
                        opcoes = TipoMedida.entries,
                        selecionado = tipo,
                        titulo = { stringResource(it.rotulo()) },
                        aoSelecionar = { tipo = it; erroTipo = false },
                        habilitado = !edicao.conversaoBloqueada,
                    )
                    if (erroTipo) {
                        Text(
                            stringResource(R.string.erro_escolha_tipo),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
                tipo?.let { t ->
                    val nomeExibido = nome.trim().ifBlank { stringResource(R.string.unidade_generica) }
                    CampoTexto(
                        valor = valor,
                        aoMudar = { valor = it; erroValor = false },
                        rotulo = stringResource(
                            if (t == TipoMedida.MASSA) R.string.unidade_pergunta_kg else R.string.unidade_pergunta_unidades,
                            nomeExibido,
                        ),
                        sufixo = stringResource(
                            if (t == TipoMedida.MASSA) R.string.sufixo_kg else R.string.sufixo_unidades
                        ),
                        teclado = KeyboardType.Decimal,
                        habilitado = !edicao.conversaoBloqueada,
                        erro = if (erroValor) stringResource(R.string.erro_numero_maior_zero) else null,
                    )
                }
                if (edicao.conversaoBloqueada) {
                    Text(
                        stringResource(R.string.unidade_bloqueada),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (original != null && aoExcluir != null) {
                    TextButton(
                        onClick = { confirmarExclusao = true },
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    ) { Text(stringResource(R.string.unidade_excluir)) }
                }
            }
        },
        confirmButton = { TextButton(onClick = ::salvar) { Text(stringResource(R.string.acao_salvar)) } },
        dismissButton = { TextButton(onClick = aoFechar) { Text(stringResource(R.string.acao_cancelar)) } },
    )

    if (confirmarExclusao && original != null) {
        DialogoConfirmacao(
            titulo = stringResource(R.string.unidade_excluir_titulo),
            texto = stringResource(R.string.unidade_excluir_texto, original.nome),
            textoConfirmar = stringResource(R.string.acao_excluir),
            aoConfirmar = {
                confirmarExclusao = false
                aoExcluir?.invoke(original)
            },
            aoCancelar = { confirmarExclusao = false },
            destrutivo = true,
        )
    }
}
