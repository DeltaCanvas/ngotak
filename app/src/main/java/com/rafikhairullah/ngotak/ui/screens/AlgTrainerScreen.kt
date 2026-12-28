package com.rafikhairullah.ngotak.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rafikhairullah.ngotak.data.AlgType
import com.rafikhairullah.ngotak.data.CubeData
import com.rafikhairullah.ngotak.data.CustomAlgMeta
import com.rafikhairullah.ngotak.ui.components.CubePlanDiagram
import com.rafikhairullah.ngotak.ui.components.GlassIconButton
import com.rafikhairullah.ngotak.ui.components.InfoCircleIcon
import com.rafikhairullah.ngotak.ui.components.OpaqueCard
import com.rafikhairullah.ngotak.ui.components.iosPress
import com.rafikhairullah.ngotak.ui.theme.NgotakTheme
import com.rafikhairullah.ngotak.ui.theme.SFProDisplay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AlgTrainerScreen(
    type: AlgType,
    masteredIds: Set<String>,
    customAlgs: Map<String, CustomAlgMeta>,
    onToggleMastered: (String) -> Unit,
    onOpenNotation: () -> Unit,
    onBack: () -> Unit
) {
    val c = NgotakTheme.colors
    val list = if (type == AlgType.OLL) CubeData.ollCases else CubeData.pllCases
    var index by remember(type) { mutableIntStateOf(0) }
    var revealCount by remember(type, index) { mutableIntStateOf(0) }
    var showName by remember(type, index) { mutableStateOf(false) }

    val algCase = list[index % list.size]
    val meta = customAlgs[algCase.id] ?: CustomAlgMeta()
    val displayName = meta.customName.ifBlank { algCase.name }
    val done = algCase.id in masteredIds
    val moves = remember(algCase.id) { CubeData.parseMoves(algCase.alg) }
    val revealed = revealCount.coerceAtMost(moves.size)
    val allRevealed = revealed >= moves.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .iosPress(onBack)
                    .padding(end = 12.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Text("‹ Trainer", fontFamily = SFProDisplay, fontWeight = FontWeight.Medium, fontSize = 16.sp, color = c.accent)
            }
            Text(
                "${(index % list.size) + 1}/${list.size}",
                fontFamily = SFProDisplay,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                color = c.text
            )
            GlassIconButton(onClick = onOpenNotation) { tint ->
                InfoCircleIcon(tint = tint, size = 20.dp)
            }
        }

        // Flashcard
        OpaqueCard(cornerRadius = 24.dp, modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(c.accentSoft)
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        "${algCase.group} • $revealed/${moves.size} move",
                        fontFamily = SFProDisplay,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        color = c.accent
                    )
                }

                CubePlanDiagram(algCase = algCase, size = 126.dp)

                if (showName || revealed > 0) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            displayName,
                            fontFamily = SFProDisplay,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 17.sp,
                            color = c.text
                        )
                        if (meta.note.isNotBlank()) {
                            Text(
                                "“${meta.note}”",
                                fontFamily = SFProDisplay,
                                fontStyle = FontStyle.Italic,
                                fontSize = 12.sp,
                                color = c.accent,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .heightIn(min = 36.dp)
                            .iosPress { showName = true }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Intip nama & note",
                            fontFamily = SFProDisplay,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = c.accent
                        )
                    }
                }

                // Move-by-move chip box (tap to reveal next move)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(c.base)
                        .iosPress {
                            if (revealCount < moves.size) revealCount++
                        }
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        moves.forEachIndexed { idx, move ->
                            val isShown = idx < revealed
                            val isLatest = idx == revealed - 1
                            AnimatedContent(
                                targetState = isShown,
                                transitionSpec = { (fadeIn() + scaleIn(initialScale = 0.85f)) togetherWith fadeOut() },
                                label = "move_chip_$idx"
                            ) { shown ->
                                Box(
                                    modifier = Modifier
                                        .alpha(if (shown) 1f else 0.45f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            when {
                                                shown && isLatest -> c.accent
                                                else -> c.cardSecondary
                                            }
                                        )
                                        .padding(horizontal = 10.dp, vertical = 7.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (shown) move else "?",
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = if (shown) FontWeight.SemiBold else FontWeight.Medium,
                                        fontSize = 14.sp,
                                        color = when {
                                            shown && isLatest -> Color.White
                                            shown -> c.text
                                            else -> c.sub
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                Text(
                    text = if (allRevealed) algCase.note else "Tap area di atas atau tombol +1 Move",
                    fontFamily = SFProDisplay,
                    fontSize = 12.sp,
                    color = c.sub,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Primary actions
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .alpha(if (allRevealed) 0.45f else 1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(c.accent)
                    .iosPress { if (!allRevealed) revealCount++ }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (allRevealed) "Terbuka semua" else "+1 Move",
                    fontFamily = SFProDisplay,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = Color.White
                )
            }
            OpaqueCard(
                cornerRadius = 14.dp,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .iosPress {
                        if (allRevealed) {
                            revealCount = 0
                            showName = false
                        } else {
                            revealCount = moves.size
                            showName = true
                        }
                    }
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        if (allRevealed) "Sembunyikan" else "Buka semua",
                        fontFamily = SFProDisplay,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = c.text
                    )
                }
            }
        }

        // Secondary actions
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (done) c.greenSoft else c.card)
                    .iosPress { onToggleMastered(algCase.id) }
                    .padding(vertical = 11.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (done) "✓ Sudah hafal" else "Tandai hafal",
                    fontFamily = SFProDisplay,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = if (done) c.green else c.text
                )
            }
            OpaqueCard(
                cornerRadius = 14.dp,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 44.dp)
                    .iosPress { index++ }
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 11.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Berikutnya →",
                        fontFamily = SFProDisplay,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = c.text
                    )
                }
            }
        }
    }
}
