package br.edu.ifba.gestaorural.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val EsquemaClaro = lightColorScheme(
    primary = VerdePrimario,
    onPrimary = Color.White,
    primaryContainer = VerdeContainer,
    onPrimaryContainer = Color(0xFF002204),
    secondary = Terra,
    onSecondary = Color.White,
    secondaryContainer = TerraContainer,
    onSecondaryContainer = Color(0xFF2A1800),
    background = FundoClaro,
    onBackground = TextoClaro,
    surface = SuperficieClara,
    onSurface = TextoClaro,
    error = ResultadoNegativo,
)

private val EsquemaEscuro = darkColorScheme(
    primary = VerdePrimarioEscuro,
    onPrimary = Color(0xFF00390A),
    primaryContainer = VerdeContainerEscuro,
    onPrimaryContainer = VerdeContainer,
    secondary = TerraEscuro,
    onSecondary = Color(0xFF432C05),
    secondaryContainer = TerraContainerEscuro,
    onSecondaryContainer = TerraContainer,
    background = FundoEscuro,
    onBackground = TextoEscuro,
    surface = SuperficieEscura,
    onSurface = TextoEscuro,
    error = Color(0xFFFFB4AB),
)

/**
 * Tema do aplicativo. Usa cores fixas (sem cor dinâmica do sistema)
 * para manter a mesma identidade em todos os aparelhos.
 */
@Composable
fun GestaoRuralTema(
    temaEscuro: Boolean = isSystemInDarkTheme(),
    conteudo: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (temaEscuro) EsquemaEscuro else EsquemaClaro,
        typography = Tipografia,
        content = conteudo,
    )
}
