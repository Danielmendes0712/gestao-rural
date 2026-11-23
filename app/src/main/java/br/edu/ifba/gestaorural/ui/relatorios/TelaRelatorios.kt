package br.edu.ifba.gestaorural.ui.relatorios

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import br.edu.ifba.gestaorural.R
import br.edu.ifba.gestaorural.ui.componentes.TelaEmConstrucao

/** Tela provisória; o conteúdo será implementado nas próximas etapas. */
@Composable
fun TelaRelatorios(modifier: Modifier = Modifier) {
    TelaEmConstrucao(titulo = stringResource(R.string.menu_relatorios), modifier = modifier)
}
