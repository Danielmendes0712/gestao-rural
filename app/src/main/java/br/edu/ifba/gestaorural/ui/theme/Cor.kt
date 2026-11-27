package br.edu.ifba.gestaorural.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/*
 * Paleta minimalista: fundos neutros, um único verde de destaque e cores de
 * significado (positivo, negativo, aviso) definidas para os dois temas.
 * Contrastes de texto pensados para WCAG AA (≥ 4,5:1).
 */

internal val EsquemaClaro = lightColorScheme(
    primary = Color(0xFF2F6B3B),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD5EBD2),
    onPrimaryContainer = Color(0xFF0D2912),
    secondary = Color(0xFF56624F),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE2EADB),
    onSecondaryContainer = Color(0xFF141E10),
    tertiary = Color(0xFF3A6470),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFD5E9F0),
    onTertiaryContainer = Color(0xFF0E2A33),
    background = Color(0xFFF8F9F5),
    onBackground = Color(0xFF1A1C19),
    surface = Color(0xFFF8F9F5),
    onSurface = Color(0xFF1A1C19),
    surfaceVariant = Color(0xFFE2E5DC),
    onSurfaceVariant = Color(0xFF555C52),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF3F5EF),
    surfaceContainer = Color(0xFFEFF1EA),
    surfaceContainerHigh = Color(0xFFECEEE7),
    surfaceContainerHighest = Color(0xFFE8EBE3),
    outline = Color(0xFF8A9185),
    outlineVariant = Color(0xFFD7DBD1),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
)

internal val EsquemaEscuro = darkColorScheme(
    primary = Color(0xFF9BD49C),
    onPrimary = Color(0xFF003913),
    primaryContainer = Color(0xFF1F4A28),
    onPrimaryContainer = Color(0xFFB7F1B6),
    secondary = Color(0xFFBBCBB2),
    onSecondary = Color(0xFF263422),
    secondaryContainer = Color(0xFF2E3A2A),
    onSecondaryContainer = Color(0xFFD7E7CD),
    tertiary = Color(0xFFA2CDDA),
    onTertiary = Color(0xFF03363F),
    tertiaryContainer = Color(0xFF214C57),
    onTertiaryContainer = Color(0xFFBEEAF7),
    background = Color(0xFF111311),
    onBackground = Color(0xFFE2E3DD),
    surface = Color(0xFF111311),
    onSurface = Color(0xFFE2E3DD),
    surfaceVariant = Color(0xFF3F453C),
    onSurfaceVariant = Color(0xFFBFC5B9),
    surfaceContainerLowest = Color(0xFF0C0E0C),
    surfaceContainerLow = Color(0xFF181A17),
    surfaceContainer = Color(0xFF1C1E1B),
    surfaceContainerHigh = Color(0xFF20231F),
    surfaceContainerHighest = Color(0xFF262924),
    outline = Color(0xFF899084),
    outlineVariant = Color(0xFF3A4037),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
)

/** Cores de significado que o Material 3 não define. */
@Immutable
data class CoresDeSignificado(
    val positivo: Color,
    val negativo: Color,
    val aviso: Color,
    val avisoContainer: Color,
    val onAvisoContainer: Color,
)

internal val SignificadoClaro = CoresDeSignificado(
    positivo = Color(0xFF2E7D32),
    negativo = Color(0xFFBA1A1A),
    aviso = Color(0xFF8A5100),
    avisoContainer = Color(0xFFFFEFD4),
    onAvisoContainer = Color(0xFF3D2500),
)

internal val SignificadoEscuro = CoresDeSignificado(
    positivo = Color(0xFF8BD68D),
    negativo = Color(0xFFFFB4AB),
    aviso = Color(0xFFFFB95C),
    avisoContainer = Color(0xFF3A2A0E),
    onAvisoContainer = Color(0xFFFFDDB3),
)

val LocalCoresDeSignificado = staticCompositionLocalOf { SignificadoClaro }
