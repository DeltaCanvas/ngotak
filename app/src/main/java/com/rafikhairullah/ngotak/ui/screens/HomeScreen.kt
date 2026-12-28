package com.rafikhairullah.ngotak.ui.screens

import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rafikhairullah.ngotak.data.CubeColors
import com.rafikhairullah.ngotak.data.CubeData
import com.rafikhairullah.ngotak.ui.components.CubePlanDiagram
import com.rafikhairullah.ngotak.ui.components.GearIcon
import com.rafikhairullah.ngotak.ui.components.GlassIconButton
import com.rafikhairullah.ngotak.ui.components.OpaqueCard
import com.rafikhairullah.ngotak.ui.components.ProgressRing
import com.rafikhairullah.ngotak.ui.components.iosPress
import com.rafikhairullah.ngotak.ui.theme.NgotakTheme
import com.rafikhairullah.ngotak.ui.theme.SFProDisplay

@Composable
fun HomeScreen(
    cuberName: String,
    masteredIds: Set<String>,
    bestStreak: Int,
    avgTimeLabel: String,
    onOpenSettings: () -> Unit,
    onStartCross: () -> Unit,
    onOpenOll: () -> Unit,
    onOpenPll: () -> Unit
) {
    val c = NgotakTheme.colors
    val ollDone = CubeData.ollCases.count { it.id in masteredIds }
    val pllDone = CubeData.pllCases.count { it.id in masteredIds }
    val totalDone = ollDone + pllDone
    val pct = ((totalDone / 16f) * 100f).toInt()
    val animatedProgress by animateFloatAsState(
        targetValue = totalDone / 16f,
        animationSpec = tween(450),
        label = "mastery_ring"
    )
    val displayName = cuberName.trim().ifEmpty { "Cuber" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 12.dp, bottom = 128.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(
                    text = "Ngotak",
                    fontFamily = SFProDisplay,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = c.sub
                )
                Text(
                    text = "Halo, $displayName",
                    fontFamily = SFProDisplay,
                    fontSize = 31.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.8).sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = c.text
                )
            }
            GlassIconButton(onClick = onOpenSettings) { tint ->
                GearIcon(tint = tint, size = 20.dp)
            }
        }

        // Progress Card (solid opaque)
        OpaqueCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    ProgressRing(
                        progress = animatedProgress,
                        trackColor = c.cardSecondary,
                        accentColor = c.accent,
                        size = 62.dp
                    )
                    Text(
                        text = "$pct%",
                        fontFamily = SFProDisplay,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = c.text
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Progres hafalan",
                        fontFamily = SFProDisplay,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = c.text
                    )
                    Row(modifier = Modifier.fillMaxWidth()) {
                        StatCell("OLL", "$ollDone/10", Modifier.weight(1f))
                        StatCell("PLL", "$pllDone/6", Modifier.weight(1f))
                        StatCell("Best", "${bestStreak}x", Modifier.weight(1f))
                    }
                }
            }
        }

        // Featured Cross Color Trainer Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(8.dp, RoundedCornerShape(22.dp), ambientColor = Color(0xFF0A84FF).copy(0.28f))
                .clip(RoundedCornerShape(22.dp))
                .background(
                    Brush.linearGradient(listOf(Color(0xFF0A84FF), Color(0xFF2563EB)))
                )
                .iosPress(onStartCross)
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    text = "Refleks cepat",
                    fontFamily = SFProDisplay,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.85f)
                )
                Text(
                    text = "Cross Color Trainer",
                    fontFamily = SFProDisplay,
                    fontWeight = FontWeight.Bold,
                    fontSize = 21.sp,
                    letterSpacing = (-0.4).sp,
                    color = Color.White
                )
                Text(
                    text = "Latih hafalan warna kiri, kanan & belakang • Avg $avgTimeLabel",
                    fontFamily = SFProDisplay,
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.90f)
                )
            }
        }

        // 2-Column Centered OLL & PLL Quick Cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OpaqueCard(
                cornerRadius = 20.dp,
                modifier = Modifier
                    .weight(1f)
                    .iosPress(onOpenOll)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CubePlanDiagram(algCase = CubeData.ollCases.last(), size = 54.dp)
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "2-Look OLL",
                            fontFamily = SFProDisplay,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            color = c.text
                        )
                        Text(
                            text = "10 kasus • Note",
                            fontFamily = SFProDisplay,
                            fontSize = 12.sp,
                            color = c.sub
                        )
                    }
                }
            }

            OpaqueCard(
                cornerRadius = 20.dp,
                modifier = Modifier
                    .weight(1f)
                    .iosPress(onOpenPll)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CubePlanDiagram(algCase = CubeData.pllCases[4], size = 54.dp)
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "2-Look PLL",
                            fontFamily = SFProDisplay,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            color = c.text
                        )
                        Text(
                            text = "6 kasus • Warna",
                            fontFamily = SFProDisplay,
                            fontSize = 12.sp,
                            color = c.sub
                        )
                    }
                }
            }
        }

        // BOY Scheme Tip Card
        OpaqueCard(cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(modifier = Modifier.size(width = 40.dp, height = 16.dp)) {
                    Box(Modifier.size(16.dp).clip(CircleShape).background(CubeColors.Orange))
                    Box(Modifier.offset(x = 12.dp).size(16.dp).clip(CircleShape).background(CubeColors.GreenBright))
                    Box(Modifier.offset(x = 24.dp).size(16.dp).clip(CircleShape).background(CubeColors.Red))
                }
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = c.text, fontWeight = FontWeight.SemiBold)) {
                            append("Skema BOY: ")
                        }
                        withStyle(SpanStyle(color = c.sub)) {
                            append("Putih bawah, Hijau depan → Kiri Oranye, Kanan Merah.")
                        }
                    },
                    fontFamily = SFProDisplay,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
            }
        }
        Spacer(Modifier.height(4.dp))
    }
}

@Composable
private fun StatCell(label: String, value: String, modifier: Modifier = Modifier) {
    val c = NgotakTheme.colors
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontFamily = SFProDisplay, fontSize = 11.sp, color = c.sub, textAlign = TextAlign.Center)
        Text(
            value,
            fontFamily = SFProDisplay,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            color = c.text,
            textAlign = TextAlign.Center
        )
    }
}
