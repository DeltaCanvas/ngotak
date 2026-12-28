package com.rafikhairullah.ngotak.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.rafikhairullah.ngotak.R

val SFProDisplay = FontFamily(
    Font(R.font.sf_pro_display_medium, FontWeight.Normal),
    Font(R.font.sf_pro_display_medium, FontWeight.Medium),
    Font(R.font.sf_pro_display_bold, FontWeight.SemiBold),
    Font(R.font.sf_pro_display_bold, FontWeight.Bold),
    Font(R.font.sf_pro_display_bold, FontWeight.ExtraBold)
)

data class NgotakColors(
    val isDark: Boolean,
    val base: Color,
    val ambientTop: Color,
    val ambientBottom: Color,
    val card: Color,
    val cardSecondary: Color,
    val hairline: Color,
    val glassFill: Color,
    val rimHi: Color,
    val rimMid: Color,
    val rimLo: Color,
    val accent: Color,
    val accentSoft: Color,
    val green: Color,
    val greenSoft: Color,
    val red: Color,
    val text: Color,
    val sub: Color,
    val sheet: Color
)

val DarkNgotakColors = NgotakColors(
    isDark = true,
    base = Color(0xFF000000),
    ambientTop = Color(0x29648CDC),
    ambientBottom = Color(0x1A506EB4),
    card = Color(0xFF1C1C1E),
    cardSecondary = Color(0xFF2C2C2E),
    hairline = Color(0x73545458),
    glassFill = Color(0xC2222226),
    rimHi = Color(0x6BFFFFFF),
    rimMid = Color(0x14FFFFFF),
    rimLo = Color(0x38FFFFFF),
    accent = Color(0xFF0A84FF),
    accentSoft = Color(0x290A84FF),
    green = Color(0xFF30D158),
    greenSoft = Color(0x2930D158),
    red = Color(0xFFFF453A),
    text = Color(0xFFFFFFFF),
    sub = Color(0xFF8E8E93),
    sheet = Color(0xFF1C1C1E)
)

val LightNgotakColors = NgotakColors(
    isDark = false,
    base = Color(0xFFF2F2F7),
    ambientTop = Color(0xF2FFFFFF),
    ambientBottom = Color(0x59C8D7F0),
    card = Color(0xFFFFFFFF),
    cardSecondary = Color(0xFFE5E5EA),
    hairline = Color(0x243C3C43),
    glassFill = Color(0xC4FFFFFF),
    rimHi = Color(0xF5FFFFFF),
    rimMid = Color(0x40FFFFFF),
    rimLo = Color(0x1A0F172A),
    accent = Color(0xFF007AFF),
    accentSoft = Color(0x1F007AFF),
    green = Color(0xFF34C759),
    greenSoft = Color(0x2434C759),
    red = Color(0xFFFF3B30),
    text = Color(0xFF000000),
    sub = Color(0xFF525256),
    sheet = Color(0xFFF2F2F7)
)

val LocalNgotakColors = staticCompositionLocalOf { DarkNgotakColors }

object NgotakTheme {
    val colors: NgotakColors
        @Composable get() = LocalNgotakColors.current
}

@Composable
fun ProvideNgotakTheme(dark: Boolean, content: @Composable () -> Unit) {
    val palette = if (dark) DarkNgotakColors else LightNgotakColors
    CompositionLocalProvider(LocalNgotakColors provides palette, content = content)
}
