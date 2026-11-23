package br.edu.ifba.gestaorural.ui.componentes

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import br.edu.ifba.gestaorural.R

/** Pergunta de confirmação antes de uma ação (ex.: excluir). */
@Composable
fun DialogoConfirmacao(
    titulo: String,
    texto: String,
    textoConfirmar: String,
    aoConfirmar: () -> Unit,
    aoCancelar: () -> Unit,
    destrutivo: Boolean = false,
) {
    AlertDialog(
        onDismissRequest = aoCancelar,
        title = { Text(titulo) },
        text = { Text(texto, style = MaterialTheme.typography.bodyLarge) },
        confirmButton = {
            TextButton(
                onClick = aoConfirmar,
                colors = if (destrutivo) {
                    ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                } else {
                    ButtonDefaults.textButtonColors()
                },
            ) { Text(textoConfirmar) }
        },
        dismissButton = {
            TextButton(onClick = aoCancelar) { Text(stringResource(R.string.acao_cancelar)) }
        },
    )
}
