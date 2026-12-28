package com.rafikhairullah.ngotak.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rafikhairullah.ngotak.data.AlgCase
import com.rafikhairullah.ngotak.data.CustomAlgMeta
import com.rafikhairullah.ngotak.ui.theme.NgotakTheme
import com.rafikhairullah.ngotak.ui.theme.SFProDisplay

private data class NotationEntry(val token: String, val title: String, val body: String)

private val notationEntries = listOf(
    NotationEntry(
        "R U F L D B",
        "Huruf kapital (1 layer)",
        "Putar 1 layer luar 90° searah jarum jam saat menghadap sisi tersebut (Right, Up, Front, Left, Down, Back)."
    ),
    NotationEntry(
        "r f u l d b",
        "Huruf kecil (wide / 2 layer)",
        "Putar 2 layer sekaligus (layer luar + layer tengah di sebelahnya). Contoh: r memutar sisi kanan dan slice tengah bersamaan."
    ),
    NotationEntry(
        "M / M' / M2",
        "Slice tengah",
        "M kapital memutar layer tengah saja (antara L dan R) searah L, yaitu ke bawah di sisi depan. M' mendorong layer tengah ke atas."
    ),
    NotationEntry(
        "'",
        "Tanda petik (prime)",
        "Putar 90° berlawanan arah jarum jam. Contoh: R' kebalikan R, U' dorong layer atas ke kanan."
    ),
    NotationEntry(
        "2",
        "Putar 180°",
        "Putar sisi tersebut dua kali (180°). Arah searah atau berlawanan jarum jam hasilnya sama. Contoh: U2, R2, M2."
    ),
    NotationEntry(
        "( ... )",
        "Trigger",
        "Pengelompokan fingertrick agar lebih mudah dihafal (contoh: (R U R' U')), bukan gerakan tambahan."
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotationGuideSheet(onDismiss: () -> Unit) {
    val c = NgotakTheme.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = c.sheet,
        contentColor = c.text,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 6.dp)
                    .width(36.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(c.text.copy(alpha = 0.25f))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Panduan notasi",
                    fontFamily = SFProDisplay,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = c.text
                )
                LiquidGlassSurface(
                    shape = CircleShape,
                    elevation = 4.dp,
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .iosPress(onClick = onDismiss)
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Selesai",
                            fontFamily = SFProDisplay,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = c.text
                        )
                    }
                }
            }

            OpaqueCard(cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    notationEntries.forEachIndexed { idx, entry ->
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(c.accentSoft)
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = entry.token,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp,
                                        color = c.accent
                                    )
                                }
                                Text(
                                    text = entry.title,
                                    fontFamily = SFProDisplay,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    color = c.text
                                )
                            }
                            Spacer(Modifier.height(5.dp))
                            Text(
                                text = entry.body,
                                fontFamily = SFProDisplay,
                                fontSize = 12.sp,
                                lineHeight = 17.sp,
                                color = c.sub
                            )
                        }
                        if (idx < notationEntries.lastIndex) {
                            HorizontalDivider(thickness = 0.5.dp, color = c.hairline)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditAlgSheet(
    algCase: AlgCase,
    initial: CustomAlgMeta,
    onDismiss: () -> Unit,
    onSave: (CustomAlgMeta) -> Unit,
    onClear: () -> Unit
) {
    val c = NgotakTheme.colors
    var customName by remember(algCase.id) { mutableStateOf(initial.customName) }
    var note by remember(algCase.id) { mutableStateOf(initial.note) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = c.sheet,
        contentColor = c.text,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 6.dp)
                    .width(36.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(c.text.copy(alpha = 0.25f))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .iosPress(onDismiss)
                        .padding(horizontal = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Batal", fontFamily = SFProDisplay, fontSize = 15.sp, color = c.accent)
                }
                Text(
                    "Edit nama & note",
                    fontFamily = SFProDisplay,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = c.text
                )
                LiquidGlassSurface(
                    shape = CircleShape,
                    elevation = 4.dp,
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .iosPress {
                            onSave(CustomAlgMeta(customName.trim(), note.trim()))
                        }
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Simpan",
                            fontFamily = SFProDisplay,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = c.accent
                        )
                    }
                }
            }

            OpaqueCard(cornerRadius = 16.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        "Nama asli: ${algCase.name}",
                        fontFamily = SFProDisplay,
                        fontSize = 12.sp,
                        color = c.sub
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        algCase.alg,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = c.text
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    "Nama custom",
                    fontFamily = SFProDisplay,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = c.sub,
                    modifier = Modifier.padding(start = 4.dp)
                )
                OutlinedTextField(
                    value = customName,
                    onValueChange = { customName = it.take(28) },
                    placeholder = { Text("Misal: Ikan Kiri", fontFamily = SFProDisplay, color = c.sub) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = c.card,
                        unfocusedContainerColor = c.card,
                        focusedBorderColor = c.accent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedTextColor = c.text,
                        unfocusedTextColor = c.text
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    "Catatan hafalan (note)",
                    fontFamily = SFProDisplay,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = c.sub,
                    modifier = Modifier.padding(start = 4.dp)
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it.take(120) },
                    placeholder = { Text("Tulis trik biar gampang hafal...", fontFamily = SFProDisplay, color = c.sub) },
                    minLines = 3,
                    maxLines = 4,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = c.card,
                        unfocusedContainerColor = c.card,
                        focusedBorderColor = c.accent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedTextColor = c.text,
                        unfocusedTextColor = c.text
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            OpaqueCard(
                cornerRadius = 14.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 44.dp)
                    .iosPress(onClear)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Hapus nama & catatan custom",
                        fontFamily = SFProDisplay,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = c.red
                    )
                }
            }
        }
    }
}
