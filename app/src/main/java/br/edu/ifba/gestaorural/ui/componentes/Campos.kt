package br.edu.ifba.gestaorural.ui.componentes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import br.edu.ifba.gestaorural.R

/** Campo de texto de uma linha, com mensagem de erro ou dica abaixo. */
@Composable
fun CampoTexto(
    valor: String,
    aoMudar: (String) -> Unit,
    rotulo: String,
    modifier: Modifier = Modifier,
    erro: String? = null,
    dica: String? = null,
    sufixo: String? = null,
    prefixo: String? = null,
    teclado: KeyboardType = KeyboardType.Text,
    habilitado: Boolean = true,
) {
    val apoio = erro ?: dica
    OutlinedTextField(
        value = valor,
        onValueChange = aoMudar,
        label = { Text(rotulo) },
        modifier = modifier.fillMaxWidth(),
        enabled = habilitado,
        singleLine = true,
        isError = erro != null,
        supportingText = apoio?.let { { Text(it) } },
        // A unidade vai na área do ícone final, sempre visível. O sufixo do Material 3 depende de uma
        // animação ligada ao foco e, no aparelho, às vezes sumia depois que o foco passava ao campo seguinte.
        trailingIcon = sufixo?.let {
            {
                Text(
                    it,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(end = 16.dp),
                )
            }
        },
        prefix = prefixo?.let { { Text(it) } },
        keyboardOptions = KeyboardOptions(
            keyboardType = teclado,
            imeAction = ImeAction.Next,
            capitalization = if (teclado == KeyboardType.Text) {
                KeyboardCapitalization.Sentences
            } else {
                KeyboardCapitalization.None
            },
        ),
    )
}

/** Campo que abre uma lista de opções ao ser tocado. */
@Composable
fun <T> Seletor(
    rotulo: String,
    opcoes: List<T>,
    selecionado: T?,
    textoDe: @Composable (T) -> String,
    aoSelecionar: (T) -> Unit,
    modifier: Modifier = Modifier,
    erro: String? = null,
    dica: String? = null,
    habilitado: Boolean = true,
    textoVazio: String = "",
) {
    var aberto by remember { mutableStateOf(false) }
    val apoio = erro ?: dica
    Box(modifier.fillMaxWidth()) {
        val textoAtual = if (selecionado != null) textoDe(selecionado) else textoVazio
        OutlinedTextField(
            value = textoAtual,
            onValueChange = {},
            readOnly = true,
            enabled = habilitado,
            label = { Text(rotulo) },
            isError = erro != null,
            supportingText = apoio?.let { { Text(it) } },
            trailingIcon = { Icon(painterResource(R.drawable.ic_expandir), contentDescription = null) },
            modifier = Modifier
                .fillMaxWidth()
                .clearAndSetSemantics {},
        )
        // Camada transparente que captura o toque em todo o campo e é anunciada como botão
        // pelo leitor de tela ("Cultura: Alface").
        val descricao = listOfNotNull(rotulo, textoAtual.ifBlank { null }, erro).joinToString(": ")
        Box(
            Modifier
                .matchParentSize()
                .clickable(enabled = habilitado, role = Role.Button) { aberto = true }
                .semantics { contentDescription = descricao }
        )
        DropdownMenu(expanded = aberto, onDismissRequest = { aberto = false }) {
            opcoes.forEach { opcao ->
                DropdownMenuItem(
                    text = { Text(textoDe(opcao), style = MaterialTheme.typography.bodyLarge) },
                    onClick = {
                        aoSelecionar(opcao)
                        aberto = false
                    },
                    modifier = Modifier.heightIn(min = 48.dp),
                )
            }
        }
    }
}

/** Opções grandes lado a lado (ex.: "Por peso" / "Por quantidade"). */
@Composable
fun <T> OpcoesGrandes(
    opcoes: List<T>,
    selecionado: T?,
    titulo: @Composable (T) -> String,
    aoSelecionar: (T) -> Unit,
    modifier: Modifier = Modifier,
    descricao: (@Composable (T) -> String)? = null,
    habilitado: Boolean = true,
) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        opcoes.forEach { opcao ->
            val marcado = opcao == selecionado
            val cores = MaterialTheme.colorScheme
            Surface(
                selected = marcado,
                onClick = { aoSelecionar(opcao) },
                enabled = habilitado,
                shape = MaterialTheme.shapes.medium,
                color = if (marcado) cores.primaryContainer else cores.surfaceContainerLow,
                contentColor = if (marcado) cores.onPrimaryContainer else cores.onSurface,
                border = BorderStroke(if (marcado) 2.dp else 1.dp, if (marcado) cores.primary else cores.outlineVariant),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 64.dp),
            ) {
                Column(
                    Modifier
                        .heightIn(min = 64.dp)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(titulo(opcao), style = MaterialTheme.typography.titleMedium)
                    descricao?.let {
                        Text(it(opcao), style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}
