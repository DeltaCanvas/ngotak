package com.rafikhairullah.ngotak.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rafikhairullah.ngotak.data.AlgType
import com.rafikhairullah.ngotak.data.AppLang
import com.rafikhairullah.ngotak.data.CubeColors
import com.rafikhairullah.ngotak.data.CubeData
import com.rafikhairullah.ngotak.data.CustomAlgMeta
import com.rafikhairullah.ngotak.data.LocalAppLang
import com.rafikhairullah.ngotak.ui.components.Cube3DEngine
import com.rafikhairullah.ngotak.ui.components.GlassIconButton
import com.rafikhairullah.ngotak.ui.components.GlassTwoOptionPill
import com.rafikhairullah.ngotak.ui.components.InfoCircleIcon
import com.rafikhairullah.ngotak.ui.components.LiquidGlassSurface
import com.rafikhairullah.ngotak.ui.components.MoveSpec
import com.rafikhairullah.ngotak.ui.components.OpaqueCard
import com.rafikhairullah.ngotak.ui.components.Vec3f
import com.rafikhairullah.ngotak.ui.components.iosPress
import com.rafikhairullah.ngotak.ui.theme.NgotakTheme
import com.rafikhairullah.ngotak.ui.theme.SFProDisplay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

private const val MINI_3D_YAW = -0.58f
private const val MINI_3D_PITCH = 0.52f
private const val MINI_3D_DIST = 6.2f
private const val MINI_2D_YAW = 0f
private const val MINI_2D_PITCH = (PI / 2.0 - 0.002).toFloat()
private const val MINI_2D_DIST = 18.0f

private data class MiniTurn(
    val token: String,
    val spec: MoveSpec,
    val dir: Int,
    val durationMs: Float
)

private data class MiniQuad(
    val points: List<Offset>,
    val avgZ: Float,
    val shade: Float,
    val stickerColor: Color?
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AlgTrainerScreen(
    type: AlgType,
    masteredIds: Set<String>,
    customAlgs: Map<String, CustomAlgMeta>,
    stickerless: Boolean = false,
    onToggleMastered: (String) -> Unit,
    onOpenNotation: () -> Unit,
    onBack: () -> Unit
) {
    val c = NgotakTheme.colors
    val en = LocalAppLang.current == AppLang.EN
    val list = if (type == AlgType.OLL) CubeData.ollCases else CubeData.pllCases
    var shuffle by remember(type) { mutableStateOf(false) }
    var order by remember(type, shuffle) {
        mutableStateOf(
            if (shuffle) list.indices.shuffled() else list.indices.toList()
        )
    }
    var index by remember(type, shuffle) { mutableIntStateOf(0) }
    val safePos = ((index % order.size) + order.size) % order.size
    val algCase = list[order[safePos]]

    val meta = customAlgs[algCase.id] ?: CustomAlgMeta()
    val displayName = meta.customName.ifBlank { algCase.name }
    val done = algCase.id in masteredIds
    val moves = remember(algCase.id) { CubeData.parseMoves(algCase.alg) }

    var revealCount by remember(algCase.id, index) { mutableIntStateOf(0) }
    var showName by remember(algCase.id, index) { mutableStateOf(false) }
    val revealed = revealCount.coerceIn(0, moves.size)
    val allRevealed = revealed >= moves.size

    // Mini 2D <-> 3D Cube State
    var cubies by remember(algCase.id, index) { mutableStateOf(Cube3DEngine.buildCaseState(moves, 0)) }
    var stepIndex by remember(algCase.id, index) { mutableIntStateOf(0) }
    var is3D by remember(algCase.id, index) { mutableStateOf(false) }
    var ollMask by remember { mutableStateOf(false) }

    var yaw by remember(algCase.id, index) { mutableFloatStateOf(MINI_2D_YAW) }
    var pitch by remember(algCase.id, index) { mutableFloatStateOf(MINI_2D_PITCH) }
    var dist by remember(algCase.id, index) { mutableFloatStateOf(MINI_2D_DIST) }
    var targetYaw by remember { mutableStateOf<Float?>(null) }
    var targetPitch by remember { mutableStateOf<Float?>(null) }
    var targetDist by remember { mutableStateOf<Float?>(null) }

    var activeTurn by remember { mutableStateOf<MiniTurn?>(null) }
    var turnAngle by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(targetYaw, targetPitch, targetDist) {
        if (targetYaw == null && targetPitch == null && targetDist == null) return@LaunchedEffect
        while (true) {
            withFrameNanos {
                if (targetYaw != null) {
                    val d = targetYaw!! - yaw
                    if (abs(d) > 0.004f) yaw += d * 0.16f else { yaw = targetYaw!!; targetYaw = null }
                }
                if (targetPitch != null) {
                    val d = targetPitch!! - pitch
                    if (abs(d) > 0.004f) pitch += d * 0.16f else { pitch = targetPitch!!; targetPitch = null }
                }
                if (targetDist != null) {
                    val d = targetDist!! - dist
                    if (abs(d) > 0.03f) dist += d * 0.16f else { dist = targetDist!!; targetDist = null }
                }
            }
            if (targetYaw == null && targetPitch == null && targetDist == null) break
        }
    }

    LaunchedEffect(activeTurn) {
        val turn = activeTurn ?: run {
            turnAngle = 0f
            return@LaunchedEffect
        }
        val startNanos = withFrameNanos { it }
        while (true) {
            val rawT = withFrameNanos { now ->
                ((now - startNanos) / 1_000_000f / turn.durationMs).coerceIn(0f, 1f)
            }
            turnAngle = turn.spec.angleRad * Cube3DEngine.easeInOutCubic(rawT)
            if (rawT >= 1f) break
        }
        Cube3DEngine.applyInstantMove(cubies, turn.token)
        stepIndex = (stepIndex + turn.dir).coerceIn(0, moves.size)
        turnAngle = 0f
        activeTurn = null
    }

    val isNearTop2D = !is3D && pitch > 1.32f
    val peekAlpha by animateFloatAsState(
        targetValue = if (isNearTop2D && activeTurn == null) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 360f),
        label = "mini_peek_alpha"
    )
    val arrowAlpha by animateFloatAsState(
        targetValue = if (isNearTop2D && stepIndex == 0 && activeTurn == null) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 360f),
        label = "mini_arrow_alpha"
    )

    fun switchMode(to3D: Boolean) {
        is3D = to3D
        if (to3D) {
            targetYaw = MINI_3D_YAW
            targetPitch = MINI_3D_PITCH
            targetDist = MINI_3D_DIST
        } else {
            targetYaw = MINI_2D_YAW
            targetPitch = MINI_2D_PITCH
            targetDist = MINI_2D_DIST
        }
    }

    fun finishActiveTurn() {
        val turn = activeTurn ?: return
        Cube3DEngine.applyInstantMove(cubies, turn.token)
        stepIndex = (stepIndex + turn.dir).coerceIn(0, moves.size)
        turnAngle = 0f
        activeTurn = null
    }

    fun goToStep(step: Int) {
        val curr = revealed
        val clamped = step.coerceIn(0, moves.size)
        val target = if (clamped == curr && curr > 0) curr - 1 else clamped
        finishActiveTurn()
        when {
            target == stepIndex + 1 && stepIndex < moves.size -> {
                val tok = moves[stepIndex]
                val sp = Cube3DEngine.moveSpec(tok)
                activeTurn = MiniTurn(tok, sp, +1, if (abs(sp.qSteps) == 2) 480f else 340f)
            }
            target == stepIndex - 1 && stepIndex > 0 -> {
                val tok = Cube3DEngine.invertToken(moves[stepIndex - 1])
                val sp = Cube3DEngine.moveSpec(tok)
                activeTurn = MiniTurn(tok, sp, -1, if (abs(sp.qSteps) == 2) 480f else 340f)
            }
            else -> {
                cubies = Cube3DEngine.buildCaseState(moves, target)
                stepIndex = target
            }
        }
        revealCount = target
    }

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
                    .padding(end = 8.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Text("‹ Trainer", fontFamily = SFProDisplay, fontWeight = FontWeight.Medium, fontSize = 16.sp, color = c.accent)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "${safePos + 1}/${list.size}",
                    fontFamily = SFProDisplay,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = c.text
                )
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (shuffle) c.accent else c.cardSecondary)
                        .iosPress { shuffle = !shuffle }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        if (en) "Shuffle" else "Acak",
                        fontFamily = SFProDisplay,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        color = if (shuffle) Color.White else c.sub
                    )
                }
            }
            GlassIconButton(onClick = onOpenNotation) { tint ->
                InfoCircleIcon(tint = tint, size = 20.dp)
            }
        }

        // Flashcard with embedded Mini 2D <-> 3D Cube
        OpaqueCard(cornerRadius = 24.dp, modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(c.accentSoft)
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            "${algCase.group} • $revealed/${moves.size} move",
                            fontFamily = SFProDisplay,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp,
                            color = c.accent
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (algCase.type == AlgType.OLL) {
                            LiquidGlassSurface(
                                shape = CircleShape,
                                elevation = 4.dp,
                                modifier = Modifier
                                    .heightIn(min = 36.dp)
                                    .iosPress { ollMask = !ollMask }
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (ollMask) (if (en) "Mask" else "Mask") else (if (en) "Color" else "Warna"),
                                        fontFamily = SFProDisplay,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.sp,
                                        color = c.text
                                    )
                                }
                            }
                        }
                        GlassTwoOptionPill(
                            leftLabel = "2D",
                            rightLabel = "3D",
                            rightSelected = is3D,
                            onSelectRight = { switchMode(it) }
                        )
                    }
                }

                // Mini Unified 2D <-> 3D Cube Stage
                val turn = activeTurn
                val maskYellow = ollMask && algCase.type == AlgType.OLL
                val maskEdgeOnly = maskYellow && algCase.group.contains("Edges")
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(192.dp)
                        .pointerInput(algCase.id, index) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                targetYaw = null
                                targetPitch = null
                                targetDist = null
                                if (!is3D && (abs(pan.x) > 4f || abs(pan.y) > 4f)) {
                                    is3D = true
                                    targetDist = MINI_3D_DIST
                                }
                                yaw += pan.x * 0.011f
                                pitch = (pitch + pan.y * 0.011f).coerceIn(-1.42f, 1.42f)
                                if (zoom != 1f) dist = (dist / zoom).coerceIn(4.4f, 18.5f)
                            }
                        }
                ) {
                    val w = size.width
                    val h = size.height
                    val baseScale = min(w, h) * (0.19f - peekAlpha * 0.028f)
                    val fov = baseScale * dist

                    val cy = cos(yaw)
                    val sy = sin(yaw)
                    val cp = cos(pitch)
                    val sp = sin(pitch)

                    fun project(p: Vec3f): Pair<Offset, Float> {
                        val x1 = p.x * cy + p.z * sy
                        val z1 = -p.x * sy + p.z * cy
                        val y2 = p.y * cp - z1 * sp
                        val z2 = p.y * sp + z1 * cp
                        val scale = fov / (dist - z2)
                        return Offset(w / 2f + x1 * scale, h / 2f - y2 * scale) to z2
                    }

                    val quads = ArrayList<MiniQuad>(96)
                    for (cb in cubies) {
                        val isTurning = turn != null && turn.spec.filter(cb.gx, cb.gy, cb.gz)
                        val isTopCorner = cb.gy == 1 && abs(cb.gx) == 1 && abs(cb.gz) == 1
                        for (f in cb.faces) {
                            var nVec = Vec3f(f.nx.toFloat(), f.ny.toFloat(), f.nz.toFloat())
                            var pts = f.verts.map { Vec3f(cb.gx + it.x, cb.gy + it.y, cb.gz + it.z) }
                            if (isTurning && turn != null) {
                                nVec = Cube3DEngine.rotVec(nVec, turn.spec.axis, turnAngle)
                                pts = pts.map { Cube3DEngine.rotVec(it, turn.spec.axis, turnAngle) }
                            }
                            val nz1 = -nVec.x * sy + nVec.z * cy
                            val nz2 = nVec.y * sp + nz1 * cp
                            if (nz2 <= 0.02f) continue

                            val projected = pts.map(::project)
                            val avgZ = projected.map { it.second }.average().toFloat()
                            val light = Cube3DEngine.lightDot(nVec.x, nVec.y, nVec.z)
                            val shade = if (stickerless) (0.86f + light * 0.18f) else (0.78f + light * 0.26f)
                            val stickerCol = f.baseColor?.let { col ->
                                if (maskYellow && ((col != CubeColors.Yellow && col != CubeColors.White) || (maskEdgeOnly && isTopCorner && col == CubeColors.Yellow))) {
                                    CubeColors.MaskSide
                                } else col
                            }
                            quads.add(MiniQuad(projected.map { it.first }, avgZ, shade, stickerCol))
                        }
                    }

                    quads.sortBy { it.avgZ }
                    for (q in quads) {
                        val path = Path().apply {
                            moveTo(q.points[0].x, q.points[0].y)
                            for (i in 1..3) lineTo(q.points[i].x, q.points[i].y)
                            close()
                        }
                        if (stickerless && q.stickerColor != null) {
                            drawPath(path, Cube3DEngine.shadeColor(q.stickerColor, q.shade))
                            drawPath(path, Color.Black.copy(alpha = 0.22f), style = Stroke(width = 1.8f, join = StrokeJoin.Round))
                        } else {
                            drawPath(path, Color(0xFF14161C))
                            drawPath(path, Color.Black.copy(alpha = 0.5f), style = Stroke(width = 1.2f, join = StrokeJoin.Round))
                            q.stickerColor?.let { sc ->
                                val cx = (q.points[0].x + q.points[1].x + q.points[2].x + q.points[3].x) * 0.25f
                                val cyP = (q.points[0].y + q.points[1].y + q.points[2].y + q.points[3].y) * 0.25f
                                val inset = 0.82f
                                val spPath = Path().apply {
                                    moveTo(cx + (q.points[0].x - cx) * inset, cyP + (q.points[0].y - cyP) * inset)
                                    for (i in 1..3) lineTo(cx + (q.points[i].x - cx) * inset, cyP + (q.points[i].y - cyP) * inset)
                                    close()
                                }
                                drawPath(spPath, Cube3DEngine.shadeColor(sc, q.shade))
                            }
                        }
                    }

                    if (peekAlpha > 0.03f) {
                        val gap = 1.58f
                        val thick = 0.28f * peekAlpha
                        val halfW = 0.42f
                        for (cb in cubies) {
                            if (cb.gy != 1) continue
                            val cx = cb.gx.toFloat()
                            val cz = cb.gz.toFloat()
                            for (f in cb.faces) {
                                val rawCol = f.baseColor ?: continue
                                if (f.ny != 0) continue
                                val col = (if (maskYellow && rawCol != CubeColors.Yellow && rawCol != CubeColors.White) CubeColors.MaskSide else rawCol).copy(alpha = peekAlpha)
                                val corners = when {
                                    f.nz == -1 && cb.gz == -1 -> listOf(Vec3f(cx - halfW, 1.48f, -gap - thick), Vec3f(cx + halfW, 1.48f, -gap - thick), Vec3f(cx + halfW, 1.48f, -gap), Vec3f(cx - halfW, 1.48f, -gap))
                                    f.nz == 1 && cb.gz == 1 -> listOf(Vec3f(cx - halfW, 1.48f, gap), Vec3f(cx + halfW, 1.48f, gap), Vec3f(cx + halfW, 1.48f, gap + thick), Vec3f(cx - halfW, 1.48f, gap + thick))
                                    f.nx == -1 && cb.gx == -1 -> listOf(Vec3f(-gap - thick, 1.48f, cz - halfW), Vec3f(-gap, 1.48f, cz - halfW), Vec3f(-gap, 1.48f, cz + halfW), Vec3f(-gap - thick, 1.48f, cz + halfW))
                                    f.nx == 1 && cb.gx == 1 -> listOf(Vec3f(gap, 1.48f, cz - halfW), Vec3f(gap + thick, 1.48f, cz - halfW), Vec3f(gap + thick, 1.48f, cz + halfW), Vec3f(gap, 1.48f, cz + halfW))
                                    else -> null
                                } ?: continue
                                val pp = corners.map { project(it).first }
                                val stripPath = Path().apply {
                                    moveTo(pp[0].x, pp[0].y)
                                    for (i in 1..3) lineTo(pp[i].x, pp[i].y)
                                    close()
                                }
                                drawPath(stripPath, col)
                                drawPath(stripPath, (if (stickerless) Color.Black.copy(0.22f) else Color(0xFF14161C)).copy(alpha = peekAlpha), style = Stroke(width = if (stickerless) 1.8f else 3f, join = StrokeJoin.Round))
                            }
                        }
                    }

                    if (arrowAlpha > 0.04f && algCase.arrows.isNotEmpty()) {
                        val arrowCol = Color(0xFF111113).copy(alpha = arrowAlpha)
                        val headLen = 13f
                        fun cellWorld(idx: Int) = Vec3f(((idx % 3) - 1).toFloat(), 1.52f, ((idx / 3) - 1).toFloat())
                        fun drawHead(tip: Offset, ang: Float) {
                            val hp = Path().apply {
                                moveTo(tip.x, tip.y)
                                lineTo(tip.x - headLen * cos(ang - 0.5f), tip.y - headLen * sin(ang - 0.5f))
                                lineTo(tip.x - headLen * cos(ang + 0.5f), tip.y - headLen * sin(ang + 0.5f))
                                close()
                            }
                            drawPath(hp, arrowCol)
                        }
                        algCase.arrows.forEach { arrow ->
                            val p1 = project(cellWorld(arrow.from)).first
                            val p2 = project(cellWorld(arrow.to)).first
                            val ang = atan2(p2.y - p1.y, p2.x - p1.x)
                            val off = 8f
                            val start = if (arrow.biDirectional) Offset(p1.x + off * cos(ang), p1.y + off * sin(ang)) else p1
                            val end = Offset(p2.x - off * cos(ang), p2.y - off * sin(ang))
                            drawLine(arrowCol, start, end, strokeWidth = 5.2f, cap = StrokeCap.Round)
                            drawHead(p2, ang)
                            if (arrow.biDirectional) drawHead(p1, ang + PI.toFloat())
                        }
                    }
                }

                if (showName || revealed > 0) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(displayName, fontFamily = SFProDisplay, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, color = c.text)
                        if (meta.note.isNotBlank()) {
                            Text(
                                "“${meta.note}”",
                                fontFamily = SFProDisplay,
                                fontStyle = FontStyle.Italic,
                                fontSize = 12.sp,
                                color = c.accent,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .heightIn(min = 34.dp)
                            .iosPress { showName = true }
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            if (en) "Peek name & note" else "Intip nama & note",
                            fontFamily = SFProDisplay,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = c.accent
                        )
                    }
                }

                // Individual step / ? buttons (tap forward or backward!)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(c.base)
                        .padding(10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        moves.forEachIndexed { idx, move ->
                            val isShown = idx < revealed
                            val isLatest = idx == revealed - 1
                            Box(
                                modifier = Modifier
                                    .sizeIn(minWidth = 38.dp, minHeight = 38.dp)
                                    .alpha(if (isShown) 1f else 0.78f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isShown && isLatest) c.accent else c.cardSecondary)
                                    .then(if (!isShown) Modifier.border(1.dp, c.hairline, RoundedCornerShape(10.dp)) else Modifier)
                                    .iosPress { goToStep(idx + 1) }
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (isShown) move else "?",
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = if (isShown) FontWeight.SemiBold else FontWeight.Medium,
                                    fontSize = 14.sp,
                                    color = when {
                                        isShown && isLatest -> Color.White
                                        isShown -> c.text
                                        else -> c.sub
                                    }
                                )
                            }
                        }
                    }
                }

                Text(
                    text = if (allRevealed) algCase.note else if (en) "Tap '?' or +1 Move • Drag cube for 3D" else "Tap '?' atau +1 Move • Drag kubus untuk 3D",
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
                    .heightIn(min = 46.dp)
                    .alpha(if (allRevealed) 0.45f else 1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(c.accent)
                    .iosPress { if (!allRevealed) goToStep(revealed + 1) }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (allRevealed) (if (en) "All revealed" else "Terbuka semua") else "+1 Move",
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
                    .heightIn(min = 46.dp)
                    .iosPress {
                        finishActiveTurn()
                        cubies = Cube3DEngine.buildCaseState(moves, 0)
                        stepIndex = 0
                        if (allRevealed) {
                            revealCount = 0
                            showName = false
                        } else {
                            revealCount = moves.size
                            showName = true
                        }
                    }
            ) {
                Box(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
                    Text(
                        if (allRevealed) (if (en) "Hide" else "Sembunyikan") else (if (en) "Reveal all" else "Buka semua"),
                        fontFamily = SFProDisplay,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = c.text
                    )
                }
            }
        }

        // Prev / Master / Next
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OpaqueCard(
                cornerRadius = 14.dp,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 44.dp)
                    .iosPress { index-- }
            ) {
                Box(modifier = Modifier.fillMaxWidth().padding(vertical = 11.dp), contentAlignment = Alignment.Center) {
                    Text(if (en) "‹ Prev" else "‹ Sblm", fontFamily = SFProDisplay, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = c.text)
                }
            }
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
                    if (done) (if (en) "✓ Learned" else "✓ Hafal") else (if (en) "Learn" else "Hafal"),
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
                Box(modifier = Modifier.fillMaxWidth().padding(vertical = 11.dp), contentAlignment = Alignment.Center) {
                    Text(if (en) "Next →" else "Lanjut →", fontFamily = SFProDisplay, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = c.text)
                }
            }
        }
    }
}
