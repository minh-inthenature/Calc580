package com.calc580.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * Hardware-inspired color and material tokens matching the Phase 1 specification.
 */
object Calc580Colors {
    val Backdrop = Color(0xFF0E0F11)

    // Physical body & frame
    val ChassisTop = Color(0xFF202124)
    val ChassisBottom = Color(0xFF191A1C)
    val ChassisEdge = Color(0xFF353638)
    val CarbonWeave = Color(0xFF25262A)

    // LCD bezel & surface (logical 192 x 63 monochrome reference)
    val BezelOuter = Color(0xFF353638)
    val BezelInner = Color(0xFF111214)
    val LcdBackground = Color(0xFFA6AD88)
    val LcdBackgroundOff = Color(0xFF8E9475)
    val LcdInkBase = Color(0xFF192019)
    val LcdGridLine = Color(0x12192019)

    // Multi-layer legends
    val ShiftLegend = Color(0xFFD7C574)
    val AlphaLegend = Color(0xFFD6809D)
    val BaseNLegend = Color(0xFF63A8CD)

    // Keycaps
    val KeyControl = Color(0xFFB9B7B2)
    val KeyControlDark = Color(0xFF96948F)
    val KeyScientific = Color(0xFF222327)
    val KeyScientificHighlight = Color(0xFF2F3136)
    val KeyScientificEdge = Color(0xFF0F1012)

    val KeyNumeric = Color(0xFFF1F0EC)
    val KeyNumericHighlight = Color(0xFFFFFFFF)
    val KeyNumericEdge = Color(0xFF8F8D86)

    val KeyBlue = Color(0xFF315DB4)
    val KeyBlueHighlight = Color(0xFF4773CC)
    val KeyBlueEdge = Color(0xFF1D3B78)

    // Metallic navigation silver D-pad
    val DpadOuter = Color(0xFFB9B7B2)
    val DpadHighlight = Color(0xFFD5D3CE)
    val DpadInner = Color(0xFF95938E)
    val DpadBevel = Color(0xFF505256)

    val SolarPanelBase = Color(0xFF291D1A)
    val SolarPanelCell = Color(0xFF3A2825)

    val TextLight = Color(0xFFF4F3EF)
    val TextDark = Color(0xFF191A1C)
    val TextMuted = Color(0xFFB9B7B2)
}

private val Calc580ColorScheme = darkColorScheme(
    primary = Calc580Colors.KeyBlue,
    secondary = Calc580Colors.ShiftLegend,
    background = Calc580Colors.Backdrop,
    surface = Calc580Colors.ChassisBottom,
    onPrimary = Color.White,
    onSecondary = Color.Black,
    onBackground = Calc580Colors.TextLight,
    onSurface = Calc580Colors.TextLight,
)

@Composable
fun Calc580Theme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = Calc580ColorScheme,
        content = content,
    )
}
