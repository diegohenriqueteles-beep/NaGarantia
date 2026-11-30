package com.nagarantia.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.nagarantia.R

val Poppins = FontFamily(
    Font(R.font.poppins_regular, FontWeight.Normal),
    Font(R.font.poppins_medium, FontWeight.Medium),
    Font(R.font.poppins_semibold, FontWeight.SemiBold),
    Font(R.font.poppins_bold, FontWeight.Bold),
)

val Brand = Color(0xFF00796B)

private val Colors = lightColorScheme(
    primary = Brand,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFB2DFDB),
    onPrimaryContainer = Color(0xFF00201C),
    background = Color(0xFFF6FAF9),
    surface = Color(0xFFF6FAF9),
    surfaceVariant = Color(0xFFE0ECEA),
)

private val base = Typography()

private fun TextStyle.poppins() = copy(fontFamily = Poppins)

/** Todos os estilos do Material usam Poppins. */
private val AppTypography = Typography(
    displayLarge = base.displayLarge.poppins(),
    displayMedium = base.displayMedium.poppins(),
    displaySmall = base.displaySmall.poppins(),
    headlineLarge = base.headlineLarge.poppins(),
    headlineMedium = base.headlineMedium.poppins(),
    headlineSmall = base.headlineSmall.poppins(),
    titleLarge = base.titleLarge.poppins().copy(fontWeight = FontWeight.SemiBold, fontSize = 20.sp),
    titleMedium = base.titleMedium.poppins().copy(fontWeight = FontWeight.Medium),
    titleSmall = base.titleSmall.poppins(),
    bodyLarge = base.bodyLarge.poppins(),
    bodyMedium = base.bodyMedium.poppins(),
    bodySmall = base.bodySmall.poppins(),
    labelLarge = base.labelLarge.poppins(),
    labelMedium = base.labelMedium.poppins(),
    labelSmall = base.labelSmall.poppins(),
)

@Composable
fun NaGarantiaTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Colors, typography = AppTypography, content = content)
}
