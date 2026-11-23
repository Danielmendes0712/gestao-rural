package br.edu.ifba.gestaorural.ui.componentes

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import br.edu.ifba.gestaorural.R

/** Botão de ação principal da tela, largo e alto (RNF03). */
@Composable
fun BotaoPrincipal(
    texto: String,
    aoClicar: () -> Unit,
    modifier: Modifier = Modifier,
    habilitado: Boolean = true,
) {
    Button(
        onClick = aoClicar,
        enabled = habilitado,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp),
    ) {
        Text(texto)
    }
}

/** Botão contornado com ícone e texto (ex.: "Adicionar área", "Editar"). */
@Composable
fun BotaoComIcone(
    texto: String,
    icone: Int,
    aoClicar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedButton(onClick = aoClicar, modifier = modifier.heightIn(min = 48.dp)) {
        Icon(painterResource(icone), contentDescription = null, modifier = Modifier.size(20.dp))
        Spacer(Modifier.size(8.dp))
        Text(texto)
    }
}

/** Botão "Adicionar ..." de largura total, usado abaixo das listas. */
@Composable
fun BotaoAdicionar(texto: String, aoClicar: () -> Unit) {
    BotaoComIcone(
        texto = texto,
        icone = R.drawable.ic_adicionar,
        aoClicar = aoClicar,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
    )
}
