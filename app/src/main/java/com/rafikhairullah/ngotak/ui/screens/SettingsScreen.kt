package com.rafikhairullah.ngotak.ui.screens

import android.graphics.Color as AndroidColor
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rafikhairullah.ngotak.data.AppLang
import com.rafikhairullah.ngotak.data.LocalAppLang
import com.rafikhairullah.ngotak.data.ThemePresets
import com.rafikhairullah.ngotak.ui.components.OpaqueCard
import com.rafikhairullah.ngotak.ui.components.SegmentedControl
import com.rafikhairullah.ngotak.ui.components.iosPress
import com.rafikhairullah.ngotak.ui.theme.NgotakTheme
import com.rafikhairullah.ngotak.ui.theme.SFProDisplay
import java.util.Locale

@Composable
fun SettingsScreen(
    cuberName: String,
    darkMode: Boolean,
    stickerless: Boolean,
    lang: AppLang,
    bgPreset: String,
    bgHex: String,
    onNameChange: (String) -> Unit,
    onToggleDark: () -> Unit,
    onStickerlessChange: (Boolean) -> Unit,
    onLangChange: (AppLang) -> Unit,
    onBgPresetChange: (String, String) -> Unit,
    onBgHexChange: (String) -> Unit,
    onOpenNotation: () -> Unit,
    onResetProgress: () -> Unit,
    onBack: () -> Unit
) {
    val c = NgotakTheme.colors
    val en = lang == AppLang.EN
    var resetDone by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var hexText by remember(bgHex) { mutableStateOf(bgHex) }

    val initialHue = remember(bgHex) {
        val hsv = FloatArray(3)
        AndroidColor.colorToHSV(ThemePresets.parseColor(bgHex).toArgb(), hsv)
        hsv[0]
    }
    var hue by remember { mutableFloatStateOf(initialHue) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp, bottom = 40.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Box(
            modifier = Modifier
                .heightIn(min = 44.dp)
                .iosPress(onBack)
                .padding(end = 12.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(if (en) "‹ Home" else "‹ Home", fontFamily = SFProDisplay, fontWeight = FontWeight.Medium, fontSize = 16.sp, color = c.accent)
        }

        Text(
            "Settings",
            fontFamily = SFProDisplay,
            fontSize = 31.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.8).sp,
            color = c.text
        )

        // Profil
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(if (en) "Profile" else "Profil", fontFamily = SFProDisplay, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = c.sub, modifier = Modifier.padding(start = 6.dp))
            OpaqueCard(cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(if (en) "Cuber name" else "Nama cuber", fontFamily = SFProDisplay, fontWeight = FontWeight.Medium, fontSize = 15.sp, color = c.text)
                    BasicTextField(
                        value = cuberName,
                        onValueChange = { onNameChange(it.take(24)) },
                        singleLine = true,
                        textStyle = TextStyle(
                            color = c.sub,
                            fontFamily = SFProDisplay,
                            fontSize = 15.sp,
                            textAlign = TextAlign.End
                        ),
                        cursorBrush = SolidColor(c.accent),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Bahasa
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(if (en) "Language" else "Bahasa", fontFamily = SFProDisplay, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = c.sub, modifier = Modifier.padding(start = 6.dp))
            OpaqueCard(cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth()) {
                Box(modifier = Modifier.padding(6.dp)) {
                    SegmentedControl(
                        options = listOf("Indonesia", "English"),
                        selectedIndex = if (lang == AppLang.EN) 1 else 0,
                        onSelect = { onLangChange(if (it == 1) AppLang.EN else AppLang.ID) }
                    )
                }
            }
        }

        // Tampilan & kustomisasi
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(if (en) "Appearance & theme" else "Tampilan & kustomisasi", fontFamily = SFProDisplay, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = c.sub, modifier = Modifier.padding(start = 6.dp))
            OpaqueCard(cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth()) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .iosPress(onToggleDark)
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Dark Liquid Glass", fontFamily = SFProDisplay, fontWeight = FontWeight.Medium, fontSize = 15.sp, color = c.text)
                        IosSwitch(checked = darkMode)
                    }
                    HorizontalDivider(thickness = 0.5.dp, color = c.hairline, modifier = Modifier.padding(start = 16.dp))

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(if (en) "3D cube style" else "Desain kubus 3D", fontFamily = SFProDisplay, fontWeight = FontWeight.Medium, fontSize = 15.sp, color = c.text)
                        SegmentedControl(
                            options = listOf("Stickered", "Stickerless"),
                            selectedIndex = if (stickerless) 1 else 0,
                            onSelect = { onStickerlessChange(it == 1) }
                        )
                    }
                    HorizontalDivider(thickness = 0.5.dp, color = c.hairline, modifier = Modifier.padding(start = 16.dp))

                    // Background presets + Hue bar + Hex input
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(if (en) "Background color" else "Warna background", fontFamily = SFProDisplay, fontWeight = FontWeight.Medium, fontSize = 15.sp, color = c.text)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            ThemePresets.list.forEach { preset ->
                                val selected = bgPreset == preset.id
                                val dotColor = ThemePresets.parseColor(preset.hex)
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.iosPress {
                                        onBgPresetChange(preset.id, preset.hex)
                                        hexText = preset.hex
                                        val hsv = FloatArray(3)
                                        AndroidColor.colorToHSV(dotColor.toArgb(), hsv)
                                        hue = hsv[0]
                                    }
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(dotColor)
                                            .border(
                                                width = if (selected) 2.5.dp else 1.dp,
                                                color = if (selected) c.text else Color.Transparent,
                                                shape = CircleShape
                                            )
                                    )
                                    Text(
                                        text = if (en) preset.labelEn else preset.labelId,
                                        fontFamily = SFProDisplay,
                                        fontSize = 11.sp,
                                        color = if (selected) c.text else c.sub
                                    )
                                }
                            }
                        }

                        // Custom Hue Spectrum Slider
                        HueSlider(
                            hue = hue,
                            onHueChange = { nextHue ->
                                hue = nextHue
                                val argb = AndroidColor.HSVToColor(floatArrayOf(nextHue, 0.72f, 0.86f))
                                val hex = String.format(Locale.US, "#%06X", 0xFFFFFF and argb)
                                hexText = hex
                                onBgHexChange(hex)
                            }
                        )

                        // Preview + Hex code field
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(ThemePresets.parseColor(bgHex))
                                    .border(1.5.dp, c.hairline, CircleShape)
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(if (en) "Custom hex code" else "Kode hex custom", fontFamily = SFProDisplay, fontSize = 11.sp, color = c.sub)
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(c.cardSecondary)
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    BasicTextField(
                                        value = hexText,
                                        onValueChange = { raw ->
                                            val clean = if (raw.startsWith("#")) raw.take(7) else "#${raw.take(6)}"
                                            hexText = clean.uppercase()
                                            if (Regex("^#[0-9a-fA-F]{6}$").matches(clean)) {
                                                onBgHexChange(clean.uppercase())
                                                val hsv = FloatArray(3)
                                                AndroidColor.colorToHSV(ThemePresets.parseColor(clean).toArgb(), hsv)
                                                hue = hsv[0]
                                            }
                                        },
                                        singleLine = true,
                                        textStyle = TextStyle(
                                            color = c.text,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 13.sp
                                        ),
                                        cursorBrush = SolidColor(c.accent),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(thickness = 0.5.dp, color = c.hairline, modifier = Modifier.padding(start = 16.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .iosPress(onOpenNotation)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(if (en) "Cube notation guide" else "Panduan notasi kubus", fontFamily = SFProDisplay, fontWeight = FontWeight.Medium, fontSize = 15.sp, color = c.text)
                        Text("i ›", fontFamily = SFProDisplay, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = c.accent)
                    }
                }
            }
        }

        // Data
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Data", fontFamily = SFProDisplay, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = c.sub, modifier = Modifier.padding(start = 6.dp))
            OpaqueCard(cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .iosPress { showResetConfirm = true }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(if (en) "Reset progress & notes" else "Reset progres & catatan", fontFamily = SFProDisplay, fontWeight = FontWeight.Medium, fontSize = 15.sp, color = c.red)
                    if (resetDone) {
                        Text(if (en) "Done ✓" else "Selesai ✓", fontFamily = SFProDisplay, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = c.green)
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text("Ngotak", fontFamily = SFProDisplay, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = c.text)
            Text("v1.1 • by Rafi Khairullah", fontFamily = SFProDisplay, fontSize = 12.sp, color = c.sub)
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = c.sheet,
            titleContentColor = c.text,
            textContentColor = c.sub,
            title = {
                Text(
                    if (en) "Reset all data?" else "Reset semua data?",
                    fontFamily = SFProDisplay,
                    fontWeight = FontWeight.SemiBold
                )
            },
            text = {
                Text(
                    if (en) "Learning progress, custom names/notes, best streak, and Cross Trainer average will be permanently cleared."
                    else "Progres hafalan, nama/note custom, best streak, dan rata-rata Cross Trainer akan dihapus permanen.",
                    fontFamily = SFProDisplay,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showResetConfirm = false
                    onResetProgress()
                    resetDone = true
                }) {
                    Text(
                        if (en) "Reset now" else "Reset sekarang",
                        color = c.red,
                        fontFamily = SFProDisplay,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text(
                        if (en) "Cancel" else "Batal",
                        color = c.accent,
                        fontFamily = SFProDisplay
                    )
                }
            }
        )
    }
}

@Composable
private fun HueSlider(
    hue: Float,
    onHueChange: (Float) -> Unit
) {
    var widthPx by remember { mutableFloatStateOf(1f) }
    val spectrum = remember {
        listOf(
            Color(0xFFFF0000),
            Color(0xFFFFFF00),
            Color(0xFF00FF00),
            Color(0xFF00FFFF),
            Color(0xFF0000FF),
            Color(0xFFFF00FF),
            Color(0xFFFF0000)
        )
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(28.dp)
            .onSizeChanged { widthPx = it.width.coerceAtLeast(1).toFloat() }
            .clip(CircleShape)
            .background(Brush.horizontalGradient(spectrum))
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val frac = (offset.x / widthPx).coerceIn(0f, 1f)
                    onHueChange(frac * 360f)
                }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    val frac = (change.position.x / widthPx).coerceIn(0f, 1f)
                    onHueChange(frac * 360f)
                }
            }
    )
}

@Composable
private fun IosSwitch(checked: Boolean) {
    val c = NgotakTheme.colors
    val trackColor by animateColorAsState(
        targetValue = if (checked) c.green else c.cardSecondary,
        animationSpec = tween(200),
        label = "switch_track"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 20.dp else 0.dp,
        animationSpec = tween(200),
        label = "switch_thumb"
    )
    Box(
        modifier = Modifier
            .width(48.dp)
            .height(28.dp)
            .clip(CircleShape)
            .background(trackColor)
            .padding(2.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(24.dp)
                .shadow(2.dp, CircleShape)
                .clip(CircleShape)
                .background(Color.White)
        )
    }
}
