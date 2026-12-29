package com.rafikhairullah.ngotak.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.ui.draw.shadow
import kotlinx.coroutines.delay
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rafikhairullah.ngotak.data.AlgCase
import com.rafikhairullah.ngotak.data.AlgType
import com.rafikhairullah.ngotak.data.CubeColors
import com.rafikhairullah.ngotak.data.CubeData
import com.rafikhairullah.ngotak.ui.components.Cube3DEngine
import com.rafikhairullah.ngotak.ui.components.GlassIconButton
import com.rafikhairullah.ngotak.ui.components.GlassTwoOptionPill
import com.rafikhairullah.ngotak.ui.components.InfoCircleIcon
import com.rafikhairullah.ngotak.ui.components.LiquidGlassSurface
import com.rafikhairullah.ngotak.ui.components.MoveSpec
import com.rafikhairullah.ngotak.ui.components.OpaqueCard
import com.rafikhairullah.ngotak.ui.components.SegmentedControl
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

private const val DEFAULT_YAW = -0.58f
private const val DEFAULT_PITCH = 0.52f
private const val DEFAULT_DIST = 6.2f
private const val TOP_2D_YAW = 0f
private const val TOP_2D_PITCH = (PI / 2.0 - 0.002).toFloat()
private const val TOP_2D_DIST = 18.0f

private val SPEEDS = listOf(0.25f, 0.5f, 1.0f, 1.5f, 2.0f)

private data class ActiveTurn(
    val token: String,
    val spec: MoveSpec,
    val dir: Int,
    val durationMs: Float
)

private data class ProjectedQuad(
    val points: List<Offset>,
    val avgZ: Float,
    val shade: Float,
    val stickerColor: Color?
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CubePlayerScreen(
    algCase: AlgCase,
    customName: String,
    customNote: String = "",
    isMastered: Boolean = false,
    stickerless: Boolean,
    onToggleMastered: () -> Unit = {},
    onOpenNotation: () -> Unit = {},
    onBack: () -> Unit
) {
    val c = NgotakTheme.colors
    val moves = remember(algCase.id) { CubeData.parseMoves(algCase.alg) }
    val displayTitle = customName.ifBlank { algCase.name }

    var cubies by remember(algCase.id) { mutableStateOf(Cube3DEngine.buildCaseState(moves, 0)) }
    var stepIndex by remember(algCase.id) { mutableIntStateOf(0) }
    var playing by remember(algCase.id) { mutableStateOf(false) }
    var loopEnabled by remember { mutableStateOf(false) }
    var speedIndex by remember { mutableIntStateOf(2) } // 1.0x default
    val speed = SPEEDS[speedIndex]

    var is3D by remember { mutableStateOf(true) }
    var ollMask by remember { mutableStateOf(false) }

    // Camera state (single unified canvas for seamless 2D <-> 3D!)
    var yaw by remember { mutableFloatStateOf(DEFAULT_YAW) }
    var pitch by remember { mutableFloatStateOf(DEFAULT_PITCH) }
    var dist by remember { mutableFloatStateOf(DEFAULT_DIST) }
    var targetYaw by remember { mutableStateOf<Float?>(null) }
    var targetPitch by remember { mutableStateOf<Float?>(null) }
    var targetDist by remember { mutableStateOf<Float?>(null) }

    // Turn animation state
    var activeTurn by remember { mutableStateOf<ActiveTurn?>(null) }
    var turnAngle by remember { mutableFloatStateOf(0f) }

    // Smooth camera spring toward target when switching 2D <-> 3D or Reset angle
    LaunchedEffect(targetYaw, targetPitch, targetDist) {
        val ty = targetYaw
        val tp = targetPitch
        val td = targetDist
        if (ty == null && tp == null && td == null) return@LaunchedEffect
        while (true) {
            withFrameNanos {
                var done = true
                if (targetYaw != null) {
                    val d = targetYaw!! - yaw
                    if (abs(d) > 0.004f) { yaw += d * 0.16f; done = false } else { yaw = targetYaw!!; targetYaw = null }
                }
                if (targetPitch != null) {
                    val d = targetPitch!! - pitch
                    if (abs(d) > 0.004f) { pitch += d * 0.16f; done = false } else { pitch = targetPitch!!; targetPitch = null }
                }
                if (targetDist != null) {
                    val d = targetDist!! - dist
                    if (abs(d) > 0.03f) { dist += d * 0.16f; done = false } else { dist = targetDist!!; targetDist = null }
                }
                if (done) return@withFrameNanos
            }
            if (targetYaw == null && targetPitch == null && targetDist == null) break
        }
    }

    // Drive active move animation frame-by-frame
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
        val nextStep = (stepIndex + turn.dir).coerceIn(0, moves.size)
        stepIndex = nextStep
        turnAngle = 0f
        activeTurn = null
        if (playing) {
            if (nextStep < moves.size) {
                val nextTok = moves[nextStep]
                val sp = Cube3DEngine.moveSpec(nextTok)
                val baseMs = if (abs(sp.qSteps) == 2) 560f else 380f
                activeTurn = ActiveTurn(nextTok, sp, +1, baseMs / speed)
            } else if (loopEnabled) {
                delay(750L)
                if (playing) {
                    stepIndex = 0
                    cubies = Cube3DEngine.buildCaseState(moves, 0)
                    if (moves.isNotEmpty()) {
                        val nextTok = moves[0]
                        val sp = Cube3DEngine.moveSpec(nextTok)
                        val baseMs = if (abs(sp.qSteps) == 2) 560f else 380f
                        activeTurn = ActiveTurn(nextTok, sp, +1, baseMs / speed)
                    }
                }
            } else {
                playing = false
            }
        }
    }

    val isNearTop2D = !is3D && pitch > 1.32f
    val peekAlpha by animateFloatAsState(
        targetValue = if (isNearTop2D && activeTurn == null) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 360f),
        label = "peek_alpha"
    )
    val arrowAlpha by animateFloatAsState(
        targetValue = if (isNearTop2D && stepIndex == 0 && activeTurn == null) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 360f),
        label = "arrow_alpha"
    )

    fun switchMode(to3D: Boolean) {
        is3D = to3D
        if (to3D) {
            targetYaw = DEFAULT_YAW
            targetPitch = DEFAULT_PITCH
            targetDist = DEFAULT_DIST
        } else {
            targetYaw = TOP_2D_YAW
            targetPitch = TOP_2D_PITCH
            targetDist = TOP_2D_DIST
        }
    }

    fun resetToStart() {
        playing = false
        activeTurn = null
        turnAngle = 0f
        stepIndex = 0
        cubies = Cube3DEngine.buildCaseState(moves, 0)
    }

    fun jumpTo(target: Int) {
        playing = false
        activeTurn = null
        turnAngle = 0f
        val clamped = target.coerceIn(0, moves.size)
        stepIndex = clamped
        cubies = Cube3DEngine.buildCaseState(moves, clamped)
    }

    fun startMove(token: String, dir: Int) {
        val sp = Cube3DEngine.moveSpec(token)
        val baseMs = if (abs(sp.qSteps) == 2) 560f else 380f
        activeTurn = ActiveTurn(token, sp, dir, baseMs / speed)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top Header with fluid Liquid Glass 2D / 3D switch
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f).padding(end = 8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .iosPress(onBack)
                        .padding(end = 10.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text("‹", fontFamily = SFProDisplay, fontWeight = FontWeight.Medium, fontSize = 28.sp, color = c.accent)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "2-Look ${algCase.type.name} • ${algCase.group}",
                        fontFamily = SFProDisplay,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = c.sub
                    )
                    Text(
                        text = displayTitle,
                        fontFamily = SFProDisplay,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = c.text
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                GlassIconButton(onClick = onOpenNotation) { tint ->
                    InfoCircleIcon(tint = tint, size = 20.dp)
                }
                GlassTwoOptionPill(
                    leftLabel = "2D",
                    rightLabel = "3D",
                    rightSelected = is3D,
                    onSelectRight = { switchMode(it) }
                )
            }
        }

        // Interactive Unified 2D <-> 3D Stage
        OpaqueCard(
            cornerRadius = 26.dp,
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                val turn = activeTurn
                val maskYellow = ollMask && algCase.type == AlgType.OLL

                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                targetYaw = null
                                targetPitch = null
                                targetDist = null
                                if (!is3D && (abs(pan.x) > 1.5f || abs(pan.y) > 1.5f)) {
                                    is3D = true
                                    targetDist = DEFAULT_DIST
                                }
                                yaw += pan.x * 0.011f
                                pitch = (pitch + pan.y * 0.011f).coerceIn(-1.42f, 1.42f)
                                if (zoom != 1f) {
                                    dist = (dist / zoom).coerceIn(4.4f, 18.5f)
                                }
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

                    // Collect visible quads
                    val maskEdgeOnly = maskYellow && algCase.group.contains("Edges")
                    val quads = ArrayList<ProjectedQuad>(96)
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
                            quads.add(ProjectedQuad(projected.map { it.first }, avgZ, shade, stickerCol))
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
                            drawPath(
                                path,
                                Color.Black.copy(alpha = 0.22f),
                                style = Stroke(width = 2.2f, join = StrokeJoin.Round)
                            )
                        } else {
                            drawPath(path, Color(0xFF14161C))
                            drawPath(
                                path,
                                Color.Black.copy(alpha = 0.55f),
                                style = Stroke(width = 1.6f, join = StrokeJoin.Round)
                            )
                            q.stickerColor?.let { sc ->
                                val cx = (q.points[0].x + q.points[1].x + q.points[2].x + q.points[3].x) * 0.25f
                                val cyP = (q.points[0].y + q.points[1].y + q.points[2].y + q.points[3].y) * 0.25f
                                val inset = 0.82f
                                val spPath = Path().apply {
                                    moveTo(cx + (q.points[0].x - cx) * inset, cyP + (q.points[0].y - cyP) * inset)
                                    for (i in 1..3) {
                                        lineTo(cx + (q.points[i].x - cx) * inset, cyP + (q.points[i].y - cyP) * inset)
                                    }
                                    close()
                                }
                                drawPath(spPath, Cube3DEngine.shadeColor(sc, q.shade))
                            }
                        }
                    }

                    // Live 2D side-view "peek" strips (all 4 sides around top layer)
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
                                val col = (if (maskYellow && rawCol != CubeColors.Yellow && rawCol != CubeColors.White) {
                                    CubeColors.MaskSide
                                } else rawCol).copy(alpha = peekAlpha)

                                val corners = when {
                                    f.nz == -1 && cb.gz == -1 -> listOf(
                                        Vec3f(cx - halfW, 1.48f, -gap - thick),
                                        Vec3f(cx + halfW, 1.48f, -gap - thick),
                                        Vec3f(cx + halfW, 1.48f, -gap),
                                        Vec3f(cx - halfW, 1.48f, -gap)
                                    )
                                    f.nz == 1 && cb.gz == 1 -> listOf(
                                        Vec3f(cx - halfW, 1.48f, gap),
                                        Vec3f(cx + halfW, 1.48f, gap),
                                        Vec3f(cx + halfW, 1.48f, gap + thick),
                                        Vec3f(cx - halfW, 1.48f, gap + thick)
                                    )
                                    f.nx == -1 && cb.gx == -1 -> listOf(
                                        Vec3f(-gap - thick, 1.48f, cz - halfW),
                                        Vec3f(-gap, 1.48f, cz - halfW),
                                        Vec3f(-gap, 1.48f, cz + halfW),
                                        Vec3f(-gap - thick, 1.48f, cz + halfW)
                                    )
                                    f.nx == 1 && cb.gx == 1 -> listOf(
                                        Vec3f(gap, 1.48f, cz - halfW),
                                        Vec3f(gap + thick, 1.48f, cz - halfW),
                                        Vec3f(gap + thick, 1.48f, cz + halfW),
                                        Vec3f(gap, 1.48f, cz + halfW)
                                    )
                                    else -> null
                                } ?: continue

                                val pp = corners.map { project(it).first }
                                val stripPath = Path().apply {
                                    moveTo(pp[0].x, pp[0].y)
                                    for (i in 1..3) lineTo(pp[i].x, pp[i].y)
                                    close()
                                }
                                drawPath(stripPath, col)
                                drawPath(
                                    stripPath,
                                    (if (stickerless) Color.Black.copy(0.22f) else Color(0xFF14161C)).copy(alpha = peekAlpha),
                                    style = Stroke(width = if (stickerless) 2.2f else 3.8f, join = StrokeJoin.Round)
                                )
                            }
                        }
                    }

                    // Crisp PLL permutation arrows fading onto top face in 2D mode
                    if (arrowAlpha > 0.04f && algCase.arrows.isNotEmpty()) {
                        val arrowCol = Color(0xFF111113).copy(alpha = arrowAlpha)
                        val headLen = 18f
                        fun cellCenterWorld(idx: Int): Vec3f {
                            val r = (idx / 3) - 1
                            val col = (idx % 3) - 1
                            return Vec3f(col.toFloat(), 1.52f, r.toFloat())
                        }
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
                            val p1 = project(cellCenterWorld(arrow.from)).first
                            val p2 = project(cellCenterWorld(arrow.to)).first
                            val ang = atan2(p2.y - p1.y, p2.x - p1.x)
                            val off = 10f
                            val start = if (arrow.biDirectional) Offset(p1.x + off * cos(ang), p1.y + off * sin(ang)) else p1
                            val end = Offset(p2.x - off * cos(ang), p2.y - off * sin(ang))
                            drawLine(arrowCol, start, end, strokeWidth = 7f, cap = StrokeCap.Round)
                            drawHead(p2, ang)
                            if (arrow.biDirectional) drawHead(p1, ang + PI.toFloat())
                        }
                    }
                }

                // Floating Liquid Glass Overlays
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (algCase.type == AlgType.OLL) {
                        LiquidGlassSurface(
                            shape = CircleShape,
                            elevation = 6.dp,
                            modifier = Modifier
                                .heightIn(min = 36.dp)
                                .iosPress { ollMask = !ollMask }
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (ollMask) "Mask kuning" else "Full warna",
                                    fontFamily = SFProDisplay,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp,
                                    color = c.text
                                )
                            }
                        }
                    } else {
                        Box(Modifier.size(1.dp))
                    }

                    LiquidGlassSurface(
                        shape = CircleShape,
                        elevation = 6.dp,
                        modifier = Modifier
                            .heightIn(min = 36.dp)
                            .iosPress {
                                if (is3D) {
                                    targetYaw = DEFAULT_YAW
                                    targetPitch = DEFAULT_PITCH
                                    targetDist = DEFAULT_DIST
                                } else {
                                    targetYaw = TOP_2D_YAW
                                    targetPitch = TOP_2D_PITCH
                                    targetDist = TOP_2D_DIST
                                }
                            }
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Reset angle",
                                fontFamily = SFProDisplay,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp,
                                color = c.text
                            )
                        }
                    }
                }

                Text(
                    text = if (is3D) "Drag untuk putar 360° • Cubit untuk zoom" else "Tampak atas 2D • Drag atau tap 3D untuk putar",
                    fontFamily = SFProDisplay,
                    fontSize = 11.sp,
                    color = c.sub,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 10.dp)
                )
            }
        }

        // Move Chips Timeline
        OpaqueCard(cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Step algoritma", fontFamily = SFProDisplay, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = c.sub)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (isMastered) c.greenSoft else c.cardSecondary)
                                .iosPress(onToggleMastered)
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (isMastered) "✓ Hafal" else "Hafal",
                                fontFamily = SFProDisplay,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp,
                                color = if (isMastered) c.green else c.sub
                            )
                        }
                        Text("$stepIndex / ${moves.size}", fontFamily = SFProDisplay, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = c.accent)
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    moves.forEachIndexed { idx, move ->
                        val isDone = idx < stepIndex
                        val isCurrent = idx == stepIndex && (activeTurn != null || playing)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    when {
                                        isCurrent -> c.accent
                                        isDone -> c.accentSoft
                                        else -> c.cardSecondary
                                    }
                                )
                                .iosPress { jumpTo(idx + 1) }
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = move,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                color = when {
                                    isCurrent -> Color.White
                                    isDone -> c.accent
                                    else -> c.text
                                }
                            )
                        }
                    }
                }

                if (customNote.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(c.accentSoft)
                            .padding(horizontal = 10.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = "“$customNote”",
                            fontFamily = SFProDisplay,
                            fontSize = 12.sp,
                            color = c.accent,
                            lineHeight = 16.sp
                        )
                    }
                }
                Text(
                    text = algCase.note,
                    fontFamily = SFProDisplay,
                    fontSize = 12.sp,
                    color = c.sub,
                    lineHeight = 16.sp
                )
            }
        }

        // Playback & Slow-mo Controls
        OpaqueCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(14.dp),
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
                            .clip(RoundedCornerShape(12.dp))
                            .background(c.cardSecondary)
                            .iosPress { resetToStart() }
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("↺ Awal", fontFamily = SFProDisplay, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = c.text)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .alpha(if (stepIndex <= 0) 0.35f else 1f)
                                .clip(CircleShape)
                                .background(c.cardSecondary)
                                .iosPress {
                                    if (activeTurn == null && stepIndex > 0) {
                                        playing = false
                                        startMove(Cube3DEngine.invertToken(moves[stepIndex - 1]), -1)
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("‹", fontFamily = SFProDisplay, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = c.text)
                        }

                        Box(
                            modifier = Modifier
                                .height(48.dp)
                                .shadow(6.dp, CircleShape, ambientColor = c.accent.copy(0.35f))
                                .clip(CircleShape)
                                .background(c.accent)
                                .iosPress {
                                    if (stepIndex >= moves.size && activeTurn == null) {
                                        resetToStart()
                                    }
                                    playing = !playing
                                    if (playing && activeTurn == null && stepIndex < moves.size) {
                                        startMove(moves[stepIndex], +1)
                                    }
                                }
                                .padding(horizontal = 24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (playing) "⏸ Pause" else "▶ Play",
                                fontFamily = SFProDisplay,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = Color.White
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .alpha(if (stepIndex >= moves.size) 0.35f else 1f)
                                .clip(CircleShape)
                                .background(c.cardSecondary)
                                .iosPress {
                                    if (activeTurn == null && stepIndex < moves.size) {
                                        startMove(moves[stepIndex], +1)
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("›", fontFamily = SFProDisplay, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = c.text)
                        }
                    }

                    Box(
                        modifier = Modifier
                            .heightIn(min = 38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (loopEnabled) c.accent else c.cardSecondary)
                            .iosPress { loopEnabled = !loopEnabled }
                            .padding(horizontal = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (speed < 1f) "↻ ${speed}x" else "↻ ${speed.toInt()}x",
                            fontFamily = SFProDisplay,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp,
                            color = if (loopEnabled) Color.White else c.sub
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Kecepatan animasi", fontFamily = SFProDisplay, fontSize = 11.sp, color = c.sub)
                        Text("Slow-mo → Cepat", fontFamily = SFProDisplay, fontSize = 11.sp, color = c.sub)
                    }
                    SegmentedControl(
                        options = listOf("0.25x", "0.5x", "1x", "1.5x", "2x"),
                        selectedIndex = speedIndex,
                        onSelect = { speedIndex = it }
                    )
                }
            }
        }
    }
}
