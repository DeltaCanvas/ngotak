package com.rafikhairullah.ngotak.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rafikhairullah.ngotak.data.BoyScheme
import com.rafikhairullah.ngotak.data.CrossDirMode
import com.rafikhairullah.ngotak.data.CrossMode
import com.rafikhairullah.ngotak.ui.components.OpaqueCard
import com.rafikhairullah.ngotak.ui.components.iosPress
import com.rafikhairullah.ngotak.ui.theme.NgotakTheme
import com.rafikhairullah.ngotak.ui.theme.SFProDisplay
import kotlinx.coroutines.delay
import java.util.Locale

private data class CrossFeedback(val ok: Boolean, val chosenId: String, val answerId: String, val ms: Long)

@Composable
fun CrossTrainerScreen(
    mode: CrossMode,
    dirMode: CrossDirMode,
    onBestStreakUpdated: (Int) -> Unit,
    onBack: () -> Unit
) {
    val c = NgotakTheme.colors
    var question by remember(mode, dirMode) { mutableStateOf(BoyScheme.generateQuestion(mode, dirMode)) }
    var startTime by remember(question) { mutableLongStateOf(System.currentTimeMillis()) }
    var feedback by remember { mutableStateOf<CrossFeedback?>(null) }
    var streak by remember { mutableIntStateOf(0) }
    var correct by remember { mutableIntStateOf(0) }
    var total by remember { mutableIntStateOf(0) }
    var totalCorrectMs by remember { mutableLongStateOf(0L) }

    // Safe auto-advance coroutine (auto-cancelled if user leaves screen)
    LaunchedEffect(feedback) {
        val fb = feedback ?: return@LaunchedEffect
        delay(if (fb.ok) 520L else 900L)
        question = BoyScheme.generateQuestion(mode, dirMode)
        feedback = null
    }

    val acc = if (total == 0) 100 else ((correct.toFloat() / total) * 100f).toInt()
    val avgLabel = if (correct == 0) "—" else String.format(Locale.US, "%.2fs", (totalCorrectMs / correct) / 1000f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Bar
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
            Text("Cross quiz", fontFamily = SFProDisplay, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = c.text)
            Text("$acc%", fontFamily = SFProDisplay, fontWeight = FontWeight.Medium, fontSize = 13.sp, color = c.sub, modifier = Modifier.width(64.dp), textAlign = TextAlign.End)
        }

        // Stats Row
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MiniStatCard("Streak", "$streak", Modifier.weight(1f))
            MiniStatCard("Akurasi", "$acc%", Modifier.weight(1f))
            MiniStatCard("Avg", avgLabel, Modifier.weight(1f))
        }

        // Prompt Card
        OpaqueCard(cornerRadius = 24.dp, modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Cross bottom pill
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(c.cardSecondary)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(question.down.bg)
                            .border(1.dp, question.down.border, RoundedCornerShape(3.dp))
                    )
                    Text(
                        "Cross: ${question.down.name}",
                        fontFamily = SFProDisplay,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        color = c.text
                    )
                }

                // Facing color block
                Box(
                    modifier = Modifier
                        .size(144.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(question.front.bg)
                        .border(2.dp, question.front.border, RoundedCornerShape(26.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "Depan",
                            fontFamily = SFProDisplay,
                            fontSize = 12.sp,
                            color = question.front.fg.copy(alpha = 0.85f)
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            question.front.name,
                            fontFamily = SFProDisplay,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = question.front.fg
                        )
                    }
                }

                // Direction badge
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(c.accentSoft)
                        .padding(horizontal = 18.dp, vertical = 7.dp)
                ) {
                    Text(
                        question.direction.prompt,
                        fontFamily = SFProDisplay,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = c.accent
                    )
                }

                // Feedback line
                val fb = feedback
                Text(
                    text = when {
                        fb == null -> "Tap warna secepat mungkin"
                        fb.ok -> String.format(Locale.US, "✓ Benar • %.2fs", fb.ms / 1000f)
                        else -> "✗ Salah — ${question.answer.name}"
                    },
                    fontFamily = SFProDisplay,
                    fontWeight = if (fb != null) FontWeight.SemiBold else FontWeight.Normal,
                    fontSize = 13.sp,
                    color = when {
                        fb == null -> c.sub
                        fb.ok -> c.green
                        else -> c.red
                    }
                )
            }
        }

        // 2x2 Color Answer Grid
        val rows = question.options.chunked(2)
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            rows.forEach { pair ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    pair.forEach { option ->
                        val fb = feedback
                        val isAnswer = fb != null && option.id == fb.answerId
                        val isWrongPick = fb != null && option.id == fb.chosenId && !fb.ok
                        val ringColor = when {
                            isAnswer -> Color(0xFF34D399)
                            isWrongPick -> c.red
                            else -> option.border
                        }
                        val ringWidth = if (isAnswer || isWrongPick) 3.5.dp else 1.dp
                        val alpha = if (fb != null && !isAnswer && !isWrongPick) 0.4f else 1f

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(68.dp)
                                .alpha(alpha)
                                .clip(RoundedCornerShape(18.dp))
                                .background(option.bg)
                                .border(ringWidth, ringColor, RoundedCornerShape(18.dp))
                                .iosPress {
                                    if (feedback != null) return@iosPress
                                    val elapsed = (System.currentTimeMillis() - startTime).coerceAtLeast(50L)
                                    val ok = option.id == question.answer.id
                                    total++
                                    if (ok) {
                                        correct++
                                        streak++
                                        totalCorrectMs += elapsed
                                        onBestStreakUpdated(streak)
                                    } else {
                                        streak = 0
                                    }
                                    feedback = CrossFeedback(ok, option.id, question.answer.id, elapsed)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                option.name,
                                fontFamily = SFProDisplay,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 16.sp,
                                color = option.fg
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniStatCard(label: String, value: String, modifier: Modifier = Modifier) {
    val c = NgotakTheme.colors
    OpaqueCard(cornerRadius = 16.dp, modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, fontFamily = SFProDisplay, fontSize = 11.sp, color = c.sub)
            Text(value, fontFamily = SFProDisplay, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = c.text)
        }
    }
}
