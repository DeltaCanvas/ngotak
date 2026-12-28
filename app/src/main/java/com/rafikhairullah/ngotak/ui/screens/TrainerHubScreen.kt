package com.rafikhairullah.ngotak.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rafikhairullah.ngotak.data.AlgType
import com.rafikhairullah.ngotak.data.CrossDirMode
import com.rafikhairullah.ngotak.data.CrossMode
import com.rafikhairullah.ngotak.data.CubeData
import com.rafikhairullah.ngotak.ui.components.CubePlanDiagram
import com.rafikhairullah.ngotak.ui.components.OpaqueCard
import com.rafikhairullah.ngotak.ui.components.SegmentedControl
import com.rafikhairullah.ngotak.ui.components.iosPress
import com.rafikhairullah.ngotak.ui.theme.NgotakTheme
import com.rafikhairullah.ngotak.ui.theme.SFProDisplay

@Composable
fun TrainerHubScreen(
    crossMode: CrossMode,
    crossDirMode: CrossDirMode,
    onCrossModeChange: (CrossMode) -> Unit,
    onCrossDirChange: (CrossDirMode) -> Unit,
    onStartCross: () -> Unit,
    onStartAlgQuiz: (AlgType) -> Unit
) {
    val c = NgotakTheme.colors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 12.dp, bottom = 128.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Column {
            Text("Latihan", fontFamily = SFProDisplay, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = c.sub)
            Text(
                "Trainer",
                fontFamily = SFProDisplay,
                fontSize = 31.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.8).sp,
                color = c.text
            )
        }

        // Cross Color Trainer Config
        OpaqueCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Cross Color Trainer", fontFamily = SFProDisplay, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, color = c.text)
                    Text("Latih refleks warna samping dari warna yang dihadapi", fontFamily = SFProDisplay, fontSize = 12.sp, color = c.sub)
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Cross bawah", fontFamily = SFProDisplay, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = c.sub)
                    SegmentedControl(
                        options = CrossMode.entries.map { it.label },
                        selectedIndex = CrossMode.entries.indexOf(crossMode),
                        onSelect = { onCrossModeChange(CrossMode.entries[it]) }
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Arah soal", fontFamily = SFProDisplay, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = c.sub)
                    SegmentedControl(
                        options = CrossDirMode.entries.map { it.label },
                        selectedIndex = CrossDirMode.entries.indexOf(crossDirMode),
                        onSelect = { onCrossDirChange(CrossDirMode.entries[it]) }
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(c.accent)
                        .iosPress(onStartCross)
                        .padding(vertical = 13.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Mulai Cross Trainer",
                        fontFamily = SFProDisplay,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = Color.White
                    )
                }
            }
        }

        // Flashcard move-by-move
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                "Flashcard move-by-move",
                fontFamily = SFProDisplay,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = c.sub,
                modifier = Modifier.padding(start = 6.dp)
            )
            OpaqueCard(cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth()) {
                Column {
                    QuizRow(
                        title = "2-Look OLL Quiz",
                        subtitle = "Reveal +1 move & note pribadi",
                        algCase = CubeData.ollCases.last(),
                        onClick = { onStartAlgQuiz(AlgType.OLL) }
                    )
                    HorizontalDivider(thickness = 0.5.dp, color = c.hairline, modifier = Modifier.padding(start = 74.dp))
                    QuizRow(
                        title = "2-Look PLL Quiz",
                        subtitle = "Warna samping lengkap + panah",
                        algCase = CubeData.pllCases[4],
                        onClick = { onStartAlgQuiz(AlgType.PLL) }
                    )
                }
            }
        }
    }
}

@Composable
private fun QuizRow(
    title: String,
    subtitle: String,
    algCase: com.rafikhairullah.ngotak.data.AlgCase,
    onClick: () -> Unit
) {
    val c = NgotakTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .iosPress(onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        CubePlanDiagram(algCase = algCase, size = 46.dp)
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontFamily = SFProDisplay, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = c.text)
            Text(subtitle, fontFamily = SFProDisplay, fontSize = 12.sp, color = c.sub)
        }
        Text("›", fontFamily = SFProDisplay, fontSize = 22.sp, color = c.sub)
    }
}
