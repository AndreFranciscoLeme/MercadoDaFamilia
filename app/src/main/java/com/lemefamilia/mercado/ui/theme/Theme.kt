package com.lemefamilia.mercado.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// iOS White + Soft Glass palette
val GlassBg = Color(0xFFF5F7FA)
val GlassSurface = Color(0xD9FFFFFF)       // 85% white translucent
val GlassSurfaceStrong = Color(0xF0FFFFFF) // 94% white translucent
val GlassBorder = Color(0xCCFFFFFF)

val PastelMint = Color(0xFFD8F5E5)
val PastelPeach = Color(0xFFFCE6DA)
val PastelBlue = Color(0xFFDCEBFF)

val IosGreen = Color(0xFF16A34A)
val IosGreenSoft = Color(0xFFDCFCE7)
val Graphite = Color(0xFF18181B)
val MutedText = Color(0xFF6B7280)

val AlertAmberBg = Color(0xFFFFF7E6)
val AlertAmberText = Color(0xFFB45309)
val AlertRoseBg = Color(0xFFFFF1F2)
val AlertRoseText = Color(0xFFBE123C)
val AlertRed = Color(0xFFDC2626)

val AndreGreen = Color(0xFF16A34A)
val FranciellyOrange = Color(0xFFEA580C)

private val LightColors = lightColorScheme(
    primary = IosGreen,
    onPrimary = Color.White,
    background = GlassBg,
    surface = Color.White,
    onBackground = Graphite,
    onSurface = Graphite,
    error = AlertRed
)

@Composable
fun MercadoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        content = content
    )
}
