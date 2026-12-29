package com.rafikhairullah.ngotak.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rafikhairullah.ngotak.ui.theme.NgotakTheme
import com.rafikhairullah.ngotak.ui.theme.SFProDisplay
import kotlin.math.cos
import kotlin.math.sin

enum class NavTab(val label: String) {
    HOME("Home"), OLL("OLL"), PLL("PLL"), TRAINER("Trainer")
}

/** Fluid Apple-style spring press feedback */
fun Modifier.iosPress(onClick: () -> Unit): Modifier = composed {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.955f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = 650f
        ),
        label = "press_scale"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
            alpha = if (pressed) 0.9f else 1f
        }
        .clickable(interactionSource = source, indication = null, onClick = onClick)
}

/**
 * Functional-layer Liquid Glass chrome surface following xenitV1/liquid-glass-skill:
 * - Tinted translucent fill + directional top-down sheen
 * - Uneven 135-deg bevel gradient rim (brightest upper-left, soft sides, subtle lower-right catchlight)
 */
@Composable
fun LiquidGlassSurface(
    shape: Shape,
    modifier: Modifier = Modifier,
    elevation: Dp = 12.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val c = NgotakTheme.colors
    val sheenBrush = Brush.verticalGradient(
        colors = if (c.isDark) {
            listOf(
                Color.White.copy(alpha = 0.16f),
                Color.White.copy(alpha = 0.04f),
                Color.White.copy(alpha = 0.07f)
            )
        } else {
            listOf(
                Color.White.copy(alpha = 0.65f),
                Color.White.copy(alpha = 0.28f),
                Color.White.copy(alpha = 0.45f)
            )
        }
    )
    val rimBrush = Brush.linearGradient(
        colors = listOf(c.rimHi, c.rimMid, c.rimMid, c.rimLo),
        start = Offset.Zero,
        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
    )
    Box(
        modifier = modifier
            .shadow(elevation = elevation, shape = shape, clip = false, ambientColor = Color.Black.copy(0.26f))
            .clip(shape)
            .background(c.glassFill)
            .background(sheenBrush)
            .border(width = 1.dp, brush = rimBrush, shape = shape),
        content = content
    )
}

/** Content-layer strictly opaque card (never glass) */
@Composable
fun OpaqueCard(
    cornerRadius: Dp = 20.dp,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val c = NgotakTheme.colors
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .shadow(
                elevation = if (c.isDark) 2.dp else 5.dp,
                shape = shape,
                ambientColor = Color.Black.copy(if (c.isDark) 0.35f else 0.06f)
            )
            .clip(shape)
            .background(c.card),
        content = content
    )
}

@Composable
fun GlassIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: @Composable (Color) -> Unit
) {
    val c = NgotakTheme.colors
    LiquidGlassSurface(
        shape = CircleShape,
        elevation = 10.dp,
        modifier = modifier
            .size(44.dp)
            .iosPress(onClick)
    ) {
        Box(modifier = Modifier.size(44.dp), contentAlignment = Alignment.Center) {
            icon(c.text)
        }
    }
}

/** Floating Liquid Glass Tab Bar with fluid spring-sliding active pill */
@Composable
fun FloatingGlassTabBar(
    selectedTab: NavTab,
    onSelect: (NavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = NgotakTheme.colors
    val tabs = NavTab.entries
    val selectedIndex = tabs.indexOf(selectedTab).coerceAtLeast(0)

    LiquidGlassSurface(
        shape = CircleShape,
        elevation = 18.dp,
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 328.dp)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp)
                .height(48.dp)
        ) {
            val slotWidth = maxWidth / tabs.size
            val thumbOffset by animateDpAsState(
                targetValue = slotWidth * selectedIndex,
                animationSpec = spring(dampingRatio = 0.82f, stiffness = 420f),
                label = "tab_thumb_offset"
            )

            // Fluid sliding active pill highlight (neutral glass tint, colour rationing on glyph/label)
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset)
                    .width(slotWidth)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(if (c.isDark) Color.White.copy(0.11f) else Color.White.copy(0.75f))
            )

            Row(
                modifier = Modifier.fillMaxWidth().fillMaxHeight(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { tab ->
                    val active = tab == selectedTab
                    val tint = if (active) c.accent else c.sub
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .iosPress { onSelect(tab) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        TabSymbolIcon(tab = tab, tint = tint, size = 19.dp)
                        Text(
                            text = tab.label,
                            color = tint,
                            fontFamily = SFProDisplay,
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                            fontSize = 11.sp,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

/** Segmented Control with fluid spring-sliding thumb */
@Composable
fun SegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = NgotakTheme.colors
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(c.cardSecondary)
            .padding(4.dp)
    ) {
        val count = options.size.coerceAtLeast(1)
        val thumbW = maxWidth / count
        val thumbOffset by animateDpAsState(
            targetValue = thumbW * selectedIndex.coerceIn(0, count - 1),
            animationSpec = spring(dampingRatio = 0.84f, stiffness = 460f),
            label = "seg_thumb"
        )

        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .width(thumbW)
                .fillMaxHeight()
                .shadow(2.dp, RoundedCornerShape(9.dp))
                .clip(RoundedCornerShape(9.dp))
                .background(c.card)
        )

        Row(modifier = Modifier.fillMaxWidth().fillMaxHeight()) {
            options.forEachIndexed { idx, label ->
                val selected = idx == selectedIndex
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(9.dp))
                        .iosPress { onSelect(idx) }
                        .padding(horizontal = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        color = if (selected) c.text else c.sub,
                        fontFamily = SFProDisplay,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/** Fluid Liquid Glass 2D / 3D sliding pill switch */
@Composable
fun GlassTwoOptionPill(
    leftLabel: String,
    rightLabel: String,
    rightSelected: Boolean,
    onSelectRight: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = NgotakTheme.colors
    LiquidGlassSurface(
        shape = CircleShape,
        elevation = 10.dp,
        modifier = modifier
            .width(108.dp)
            .height(44.dp)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .padding(4.dp)
        ) {
            val halfW = maxWidth / 2
            val thumbOffset by animateDpAsState(
                targetValue = if (rightSelected) halfW else 0.dp,
                animationSpec = spring(dampingRatio = 0.80f, stiffness = 460f),
                label = "glass_pill_thumb"
            )
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset)
                    .width(halfW)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(c.accent)
            )
            Row(modifier = Modifier.fillMaxWidth().fillMaxHeight()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .iosPress { onSelectRight(false) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = leftLabel,
                        fontFamily = SFProDisplay,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = if (!rightSelected) Color.White else c.sub
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .iosPress { onSelectRight(true) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = rightLabel,
                        fontFamily = SFProDisplay,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = if (rightSelected) Color.White else c.sub
                    )
                }
            }
        }
    }
}

// Crisp monochrome SF-Symbols-inspired vector icons drawn on Canvas
@Composable
fun TabSymbolIcon(tab: NavTab, tint: Color, size: Dp = 20.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val s = this.size.minDimension / 24f
        val stroke = Stroke(width = 1.85f * s, cap = StrokeCap.Round, join = StrokeJoin.Round)
        when (tab) {
            NavTab.HOME -> {
                val roof = Path().apply {
                    moveTo(3f * s, 10.5f * s)
                    lineTo(12f * s, 3f * s)
                    lineTo(21f * s, 10.5f * s)
                }
                drawPath(roof, tint, style = stroke)
                val body = Path().apply {
                    moveTo(5.5f * s, 9.5f * s)
                    lineTo(5.5f * s, 19.5f * s)
                    lineTo(18.5f * s, 19.5f * s)
                    lineTo(18.5f * s, 9.5f * s)
                }
                drawPath(body, tint, style = stroke)
            }
            NavTab.OLL -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(3.5f * s, 3.5f * s),
                    size = Size(17f * s, 17f * s),
                    cornerRadius = CornerRadius(3.5f * s, 3.5f * s),
                    style = stroke
                )
                val gridStroke = 1.4f * s
                val faint = tint.copy(alpha = 0.65f)
                drawLine(faint, Offset(9.2f * s, 3.5f * s), Offset(9.2f * s, 20.5f * s), gridStroke)
                drawLine(faint, Offset(14.8f * s, 3.5f * s), Offset(14.8f * s, 20.5f * s), gridStroke)
                drawLine(faint, Offset(3.5f * s, 9.2f * s), Offset(20.5f * s, 9.2f * s), gridStroke)
                drawLine(faint, Offset(3.5f * s, 14.8f * s), Offset(20.5f * s, 14.8f * s), gridStroke)
            }
            NavTab.PLL -> {
                val p = Path().apply {
                    moveTo(4f * s, 8.5f * s); lineTo(19f * s, 8.5f * s)
                    moveTo(15.5f * s, 5f * s); lineTo(19f * s, 8.5f * s); lineTo(15.5f * s, 12f * s)
                    moveTo(20f * s, 15.5f * s); lineTo(5f * s, 15.5f * s)
                    moveTo(8.5f * s, 12f * s); lineTo(5f * s, 15.5f * s); lineTo(8.5f * s, 19f * s)
                }
                drawPath(p, tint, style = stroke)
            }
            NavTab.TRAINER -> {
                val bolt = Path().apply {
                    moveTo(13f * s, 2.5f * s)
                    lineTo(4.5f * s, 13.5f * s)
                    lineTo(12f * s, 13.5f * s)
                    lineTo(11f * s, 21.5f * s)
                    lineTo(19.5f * s, 10.5f * s)
                    lineTo(12f * s, 10.5f * s)
                    close()
                }
                drawPath(bolt, tint, style = stroke)
            }
        }
    }
}

@Composable
fun GearIcon(tint: Color, size: Dp = 20.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val s = this.size.minDimension / 24f
        val cx = 12f * s
        val cy = 12f * s
        drawCircle(tint, radius = 3.2f * s, center = Offset(cx, cy), style = Stroke(1.8f * s))
        drawCircle(tint, radius = 6.8f * s, center = Offset(cx, cy), style = Stroke(1.6f * s))
        for (i in 0 until 8) {
            val angle = i * (Math.PI / 4.0)
            val x1 = cx + (6.8f * s) * cos(angle).toFloat()
            val y1 = cy + (6.8f * s) * sin(angle).toFloat()
            val x2 = cx + (9.6f * s) * cos(angle).toFloat()
            val y2 = cy + (9.6f * s) * sin(angle).toFloat()
            drawLine(tint, Offset(x1, y1), Offset(x2, y2), strokeWidth = 2.1f * s, cap = StrokeCap.Round)
        }
    }
}

@Composable
fun InfoCircleIcon(tint: Color, size: Dp = 20.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val s = this.size.minDimension / 24f
        drawCircle(tint, radius = 9f * s, center = Offset(12f * s, 12f * s), style = Stroke(1.8f * s))
        drawLine(
            color = tint,
            start = Offset(12f * s, 11f * s),
            end = Offset(12f * s, 16.5f * s),
            strokeWidth = 1.8f * s,
            cap = StrokeCap.Round
        )
        drawCircle(tint, radius = 1.1f * s, center = Offset(12f * s, 7.6f * s))
    }
}
