package br.edu.ifba.gestaorural.ui.inicio

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import br.edu.ifba.gestaorural.R
import br.edu.ifba.gestaorural.ui.componentes.TelaEmConstrucao

/** Tela provisória; o conteúdo será implementado nas próximas etapas. */
@Composable
fun TelaInicio(modifier: Modifier = Modifier) {
    TelaEmConstrucao(titulo = stringResource(R.string.menu_inicio), modifier = modifier)
}
