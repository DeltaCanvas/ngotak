package com.rafikhairullah.ngotak.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rafikhairullah.ngotak.ui.components.OpaqueCard
import com.rafikhairullah.ngotak.ui.components.SegmentedControl
import com.rafikhairullah.ngotak.ui.components.iosPress
import com.rafikhairullah.ngotak.ui.theme.NgotakTheme
import com.rafikhairullah.ngotak.ui.theme.SFProDisplay

@Composable
fun SettingsScreen(
    cuberName: String,
    darkMode: Boolean,
    stickerless: Boolean,
    onNameChange: (String) -> Unit,
    onToggleDark: () -> Unit,
    onStickerlessChange: (Boolean) -> Unit,
    onOpenNotation: () -> Unit,
    onResetProgress: () -> Unit,
    onBack: () -> Unit
) {
    val c = NgotakTheme.colors
    var resetDone by remember { mutableStateOf(false) }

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
            Text("‹ Home", fontFamily = SFProDisplay, fontWeight = FontWeight.Medium, fontSize = 16.sp, color = c.accent)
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
            Text("Profil", fontFamily = SFProDisplay, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = c.sub, modifier = Modifier.padding(start = 6.dp))
            OpaqueCard(cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Nama cuber", fontFamily = SFProDisplay, fontWeight = FontWeight.Medium, fontSize = 15.sp, color = c.text)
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

        // Tampilan & panduan
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Tampilan & panduan", fontFamily = SFProDisplay, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = c.sub, modifier = Modifier.padding(start = 6.dp))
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
                        Text("Desain kubus 3D", fontFamily = SFProDisplay, fontWeight = FontWeight.Medium, fontSize = 15.sp, color = c.text)
                        SegmentedControl(
                            options = listOf("Stickered", "Stickerless"),
                            selectedIndex = if (stickerless) 1 else 0,
                            onSelect = { onStickerlessChange(it == 1) }
                        )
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
                        Text("Panduan notasi kubus", fontFamily = SFProDisplay, fontWeight = FontWeight.Medium, fontSize = 15.sp, color = c.text)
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
                        .iosPress {
                            onResetProgress()
                            resetDone = true
                        }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Reset progres & catatan", fontFamily = SFProDisplay, fontWeight = FontWeight.Medium, fontSize = 15.sp, color = c.red)
                    if (resetDone) {
                        Text("Selesai ✓", fontFamily = SFProDisplay, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = c.green)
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
            Text("v1.0 • by Rafi Khairullah", fontFamily = SFProDisplay, fontSize = 12.sp, color = c.sub)
        }
    }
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
