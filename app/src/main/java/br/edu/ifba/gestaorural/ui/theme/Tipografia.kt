package br.edu.ifba.gestaorural.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Tipografia com tamanhos um pouco maiores que o padrão do Material 3 (RNF03),
 * usando poucos níveis por tela para uma hierarquia clara.
 */
private val padrao = Typography()

val Tipografia = Typography(
    displaySmall = padrao.displaySmall.copy(fontSize = 34.sp, lineHeight = 42.sp, fontWeight = FontWeight.SemiBold),
    headlineMedium = padrao.headlineMedium.copy(fontSize = 28.sp, lineHeight = 36.sp, fontWeight = FontWeight.SemiBold),
    titleLarge = padrao.titleLarge.copy(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = padrao.titleMedium.copy(fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = padrao.bodyLarge.copy(fontSize = 17.sp, lineHeight = 24.sp),
    bodyMedium = padrao.bodyMedium.copy(fontSize = 15.sp, lineHeight = 21.sp),
    labelLarge = padrao.labelLarge.copy(fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold),
    labelMedium = padrao.labelMedium.copy(fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium),
)
