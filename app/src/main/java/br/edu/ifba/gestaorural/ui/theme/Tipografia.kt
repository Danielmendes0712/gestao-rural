package br.edu.ifba.gestaorural.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Tipografia com tamanhos um pouco maiores que o padrão do Material 3,
 * para leitura confortável (RNF03).
 */
private val padrao = Typography()

val Tipografia = Typography(
    headlineMedium = padrao.headlineMedium.copy(fontSize = 30.sp, lineHeight = 38.sp),
    titleLarge = padrao.titleLarge.copy(fontSize = 24.sp, lineHeight = 32.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = padrao.titleMedium.copy(fontSize = 19.sp, lineHeight = 26.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = padrao.bodyLarge.copy(fontSize = 18.sp, lineHeight = 26.sp),
    bodyMedium = padrao.bodyMedium.copy(fontSize = 16.sp, lineHeight = 22.sp),
    labelLarge = padrao.labelLarge.copy(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold),
    labelMedium = padrao.labelMedium.copy(fontSize = 14.sp, lineHeight = 18.sp),
)
