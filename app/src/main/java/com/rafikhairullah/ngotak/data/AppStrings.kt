package com.rafikhairullah.ngotak.data

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

enum class AppLang(val code: String) {
    ID("id"),
    EN("en");

    companion object {
        fun fromCode(code: String?): AppLang = if (code == "en") EN else ID
    }
}

data class BgPreset(
    val id: String,
    val hex: String,
    val labelId: String,
    val labelEn: String
)

object ThemePresets {
    val list = listOf(
        BgPreset("sapphire", "#3872D6", "Biru", "Blue"),
        BgPreset("emerald", "#10B981", "Hijau", "Emerald"),
        BgPreset("sunset", "#F97316", "Senja", "Sunset"),
        BgPreset("amethyst", "#8B5CF6", "Ungu", "Violet"),
        BgPreset("minimal", "#64748B", "Abu", "Slate")
    )

    fun safeHex(raw: String?): String {
        val trimmed = raw?.trim().orEmpty()
        if (Regex("^#[0-9a-fA-F]{6}$").matches(trimmed)) return trimmed.uppercase()
        return "#64748B"
    }

    fun parseColor(hex: String): Color {
        val clean = safeHex(hex).removePrefix("#")
        val rgb = clean.toLong(16)
        return Color(
            red = ((rgb shr 16) and 0xFF).toInt(),
            green = ((rgb shr 8) and 0xFF).toInt(),
            blue = (rgb and 0xFF).toInt()
        )
    }
}

val LocalAppLang = staticCompositionLocalOf { AppLang.ID }

@Composable
fun ProvideAppLang(lang: AppLang, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalAppLang provides lang, content = content)
}
