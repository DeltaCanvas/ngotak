package com.rafikhairullah.ngotak.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rafikhairullah.ngotak.data.AlgCase
import com.rafikhairullah.ngotak.data.AlgType
import com.rafikhairullah.ngotak.data.CubeData
import com.rafikhairullah.ngotak.data.CustomAlgMeta
import com.rafikhairullah.ngotak.ui.components.CubePlanDiagram
import com.rafikhairullah.ngotak.ui.components.GlassIconButton
import com.rafikhairullah.ngotak.ui.components.InfoCircleIcon
import com.rafikhairullah.ngotak.ui.components.OpaqueCard
import com.rafikhairullah.ngotak.ui.components.SegmentedControl
import com.rafikhairullah.ngotak.ui.components.iosPress
import com.rafikhairullah.ngotak.ui.theme.NgotakTheme
import com.rafikhairullah.ngotak.ui.theme.SFProDisplay

@Composable
fun AlgListScreen(
    type: AlgType,
    masteredIds: Set<String>,
    customAlgs: Map<String, CustomAlgMeta>,
    onToggleMastered: (String) -> Unit,
    onEditAlg: (AlgCase) -> Unit,
    onOpen3D: (AlgCase) -> Unit,
    onOpenNotation: () -> Unit
) {
    val c = NgotakTheme.colors
    val allCases = if (type == AlgType.OLL) CubeData.ollCases else CubeData.pllCases
    val filterOptions = if (type == AlgType.OLL) {
        listOf("Semua", "Edges", "Corners", "Belum")
    } else {
        listOf("Semua", "Corners", "Edges", "Belum")
    }
    var selectedFilter by remember(type) { mutableIntStateOf(0) }

    val filtered = remember(type, selectedFilter, masteredIds) {
        val label = filterOptions[selectedFilter]
        allCases.filter { item ->
            when (label) {
                "Semua" -> true
                "Belum" -> item.id !in masteredIds
                "Edges" -> item.group.contains("Edges", ignoreCase = true)
                "Corners" -> item.group.contains("Corners", ignoreCase = true)
                else -> true
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 128.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = "Referensi J Perm",
                        fontFamily = SFProDisplay,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = c.sub
                    )
                    Text(
                        text = if (type == AlgType.OLL) "2-Look OLL" else "2-Look PLL",
                        fontFamily = SFProDisplay,
                        fontSize = 31.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.8).sp,
                        color = c.text
                    )
                }
                GlassIconButton(onClick = onOpenNotation) { tint ->
                    InfoCircleIcon(tint = tint, size = 20.dp)
                }
            }
        }

        item {
            SegmentedControl(
                options = filterOptions,
                selectedIndex = selectedFilter,
                onSelect = { selectedFilter = it }
            )
        }

        if (filtered.isEmpty()) {
            item {
                Text(
                    text = "Semua kasus di filter ini sudah hafal.",
                    fontFamily = SFProDisplay,
                    fontSize = 13.sp,
                    color = c.sub,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp)
                )
            }
        } else {
            items(filtered, key = { it.id }) { algCase ->
                val done = algCase.id in masteredIds
                val meta = customAlgs[algCase.id] ?: CustomAlgMeta()
                AlgCaseCard(
                    algCase = algCase,
                    done = done,
                    meta = meta,
                    onToggleMastered = { onToggleMastered(algCase.id) },
                    onEdit = { onEditAlg(algCase) },
                    onOpen3D = { onOpen3D(algCase) }
                )
            }
        }
    }
}

@Composable
private fun AlgCaseCard(
    algCase: AlgCase,
    done: Boolean,
    meta: CustomAlgMeta,
    onToggleMastered: () -> Unit,
    onEdit: () -> Unit,
    onOpen3D: () -> Unit
) {
    val c = NgotakTheme.colors
    val hasCustomName = meta.customName.isNotBlank()
    val hasNote = meta.note.isNotBlank()

    OpaqueCard(cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Box(modifier = Modifier.iosPress(onOpen3D)) {
                    CubePlanDiagram(algCase = algCase, size = 64.dp)
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text(
                                text = if (hasCustomName) meta.customName else algCase.name,
                                fontFamily = SFProDisplay,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp,
                                color = c.text,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = (if (hasCustomName) "${algCase.name} • " else "") +
                                    "${algCase.group} • ${algCase.prob}",
                                fontFamily = SFProDisplay,
                                fontSize = 12.sp,
                                color = c.sub,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Box(
                            modifier = Modifier
                                .heightIn(min = 36.dp)
                                .clip(CircleShape)
                                .background(if (done) c.greenSoft else c.cardSecondary)
                                .iosPress(onToggleMastered)
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (done) "✓ Hafal" else "Hafal",
                                fontFamily = SFProDisplay,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp,
                                color = if (done) c.green else c.sub
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(c.base)
                            .padding(horizontal = 10.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = algCase.alg,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 16.sp,
                            color = c.text
                        )
                    }
                }
            }

            if (hasNote) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(c.accentSoft)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "“${meta.note}”",
                        fontFamily = SFProDisplay,
                        fontStyle = FontStyle.Italic,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        color = c.accent
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = algCase.note,
                    fontFamily = SFProDisplay,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = c.sub,
                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .heightIn(min = 36.dp)
                            .clip(CircleShape)
                            .background(c.accentSoft)
                            .iosPress(onOpen3D)
                            .padding(horizontal = 11.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "3D",
                            fontFamily = SFProDisplay,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp,
                            color = c.accent
                        )
                    }
                    Box(
                        modifier = Modifier
                            .heightIn(min = 36.dp)
                            .clip(CircleShape)
                            .background(c.cardSecondary)
                            .iosPress(onEdit)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (hasCustomName || hasNote) "✎ Edit" else "✎ Note",
                            fontFamily = SFProDisplay,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp,
                            color = c.accent
                        )
                    }
                }
            }
        }
    }
}
