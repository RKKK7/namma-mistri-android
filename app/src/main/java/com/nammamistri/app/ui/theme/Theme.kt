package com.nammamistri.app.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Saffron        = Color(0xFFE65100)
val EarthBrown     = Color(0xFF5D4037)
val BalanceGreen   = Color(0xFF2E7D32)
val AlertRed       = Color(0xFFC62828)
val WarmBackground = Color(0xFFFFF8F5)
val CardWhite      = Color(0xFFFFFFFF)
val TextPrimary    = Color(0xFF212121)
val TextSecondary  = Color(0xFF757575)

private val AppColorScheme = lightColorScheme(
    primary          = Saffron,
    onPrimary        = Color.White,
    primaryContainer = Color(0xFFFFCCBC),
    secondary        = EarthBrown,
    onSecondary      = Color.White,
    background       = WarmBackground,
    surface          = CardWhite,
    error            = AlertRed,
    onBackground     = TextPrimary,
    onSurface        = TextPrimary,
)

@Composable
fun NammaMistriTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AppColorScheme,
        content = content
    )
}