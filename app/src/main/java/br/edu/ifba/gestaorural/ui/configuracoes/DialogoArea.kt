package br.edu.ifba.gestaorural.ui.configuracoes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import br.edu.ifba.gestaorural.R
import br.edu.ifba.gestaorural.data.local.entity.Area
import br.edu.ifba.gestaorural.domain.calculo.ConversaoArea
import br.edu.ifba.gestaorural.domain.calculo.RegrasCadastro
import br.edu.ifba.gestaorural.domain.model.UnidadeArea
import br.edu.ifba.gestaorural.ui.componentes.CampoTexto
import br.edu.ifba.gestaorural.ui.componentes.DialogoConfirmacao
import br.edu.ifba.gestaorural.ui.componentes.sufixo
import br.edu.ifba.gestaorural.util.FormatacaoQuantidade

/** Cadastro e edição de área. O tamanho é digitado na unidade preferida e gravado em m². */
@Composable
fun DialogoArea(
    area: Area?,
    unidade: UnidadeArea,
    aoSalvar: (nome: String, tamanhoM2: Double?) -> Unit,
    aoExcluir: (Area) -> Unit,
    aoFechar: () -> Unit,
) {
    val textoInicial = area?.tamanhoM2?.let { FormatacaoQuantidade.formatar(ConversaoArea.deM2(it, unidade)) } ?: ""
    var nome by rememberSaveable { mutableStateOf(area?.nome ?: "") }
    var tamanho by rememberSaveable { mutableStateOf(textoInicial) }
    var erroNome by remember { mutableStateOf(false) }
    var erroTamanho by remember { mutableStateOf(false) }
    var confirmarExclusao by remember { mutableStateOf(false) }

    fun salvar() {
        val numero = if (tamanho.isBlank()) null else FormatacaoQuantidade.lerQuantidade(tamanho)
        erroNome = !RegrasCadastro.nomeValido(nome)
        erroTamanho = tamanho.isNotBlank() && !RegrasCadastro.valorPositivo(numero)
        if (erroNome || erroTamanho) return
        val m2 = if (area != null && tamanho == textoInicial) area.tamanhoM2 else numero?.let { ConversaoArea.paraM2(it, unidade) }
        aoSalvar(nome.trim(), m2)
    }

    AlertDialog(
        onDismissRequest = aoFechar,
        title = { Text(stringResource(if (area == null) R.string.area_nova else R.string.area_editar)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                CampoTexto(
                    valor = nome,
                    aoMudar = { nome = it; erroNome = false },
                    rotulo = stringResource(R.string.area_nome),
                    dica = stringResource(R.string.area_nome_dica),
                    erro = if (erroNome) stringResource(R.string.erro_informe_nome) else null,
                )
                CampoTexto(
                    valor = tamanho,
                    aoMudar = { tamanho = it; erroTamanho = false },
                    rotulo = stringResource(R.string.area_tamanho),
                    dica = stringResource(R.string.area_tamanho_dica),
                    sufixo = stringResource(unidade.sufixo()),
                    teclado = KeyboardType.Decimal,
                    erro = if (erroTamanho) stringResource(R.string.erro_numero_maior_zero) else null,
                )
                if (area != null) {
                    TextButton(
                        onClick = { confirmarExclusao = true },
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    ) { Text(stringResource(R.string.area_excluir)) }
                }
            }
        },
        confirmButton = { TextButton(onClick = ::salvar) { Text(stringResource(R.string.acao_salvar)) } },
        dismissButton = { TextButton(onClick = aoFechar) { Text(stringResource(R.string.acao_cancelar)) } },
    )

    if (confirmarExclusao && area != null) {
        DialogoConfirmacao(
            titulo = stringResource(R.string.area_excluir_titulo),
            texto = stringResource(R.string.area_excluir_texto, area.nome),
            textoConfirmar = stringResource(R.string.acao_excluir),
            aoConfirmar = {
                confirmarExclusao = false
                aoExcluir(area)
            },
            aoCancelar = { confirmarExclusao = false },
            destrutivo = true,
        )
    }
}
