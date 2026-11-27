package br.edu.ifba.gestaorural.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.unit.dp
import br.edu.ifba.gestaorural.domain.model.ModoTema

private val Formas = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

/** Decide se o tema escuro deve ser usado: o modo escolhido ou, no automático, o do aparelho. */
@Composable
fun usarTemaEscuro(modo: ModoTema): Boolean = when (modo) {
    ModoTema.AUTOMATICO -> isSystemInDarkTheme()
    ModoTema.CLARO -> false
    ModoTema.ESCURO -> true
}

/**
 * Tema do aplicativo, com versões clara e escura.
 * Usa cores fixas (sem cor dinâmica do sistema) para manter a identidade em todos os aparelhos.
 */
@Composable
fun GestaoRuralTema(
    temaEscuro: Boolean = isSystemInDarkTheme(),
    conteudo: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalCoresDeSignificado provides if (temaEscuro) SignificadoEscuro else SignificadoClaro,
    ) {
        MaterialTheme(
            colorScheme = if (temaEscuro) EsquemaEscuro else EsquemaClaro,
            typography = Tipografia,
            shapes = Formas,
            content = conteudo,
        )
    }
}

/** Acesso às cores de significado: `CoresApp.atual.positivo` etc. */
object CoresApp {
    val atual: CoresDeSignificado
        @Composable @ReadOnlyComposable get() = LocalCoresDeSignificado.current
}
