package com.rafikhairullah.ngotak.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.rafikhairullah.ngotak.data.AlgCase
import com.rafikhairullah.ngotak.data.CubeColors
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CubePlanDiagram(
    algCase: AlgCase,
    size: Dp = 62.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val s = this.size.minDimension / 99f
        // Black base body
        drawRoundRect(
            color = Color(0xFF111113),
            topLeft = Offset(12f * s, 12f * s),
            size = Size(75f * s, 75f * s),
            cornerRadius = CornerRadius(7.5f * s, 7.5f * s)
        )
        // Top 3x3 stickers
        for (r in 0 until 3) {
            for (c in 0 until 3) {
                drawRoundRect(
                    color = algCase.top[r * 3 + c],
                    topLeft = Offset((15f + c * 24f) * s, (15f + r * 24f) * s),
                    size = Size(21f * s, 21f * s),
                    cornerRadius = CornerRadius(3.5f * s, 3.5f * s)
                )
            }
        }
        // Outer side sticker indicators
        for (i in 0 until 3) {
            drawRoundRect(
                color = algCase.sides.top[i],
                topLeft = Offset((15f + i * 24f) * s, 4f * s),
                size = Size(21f * s, 7f * s),
                cornerRadius = CornerRadius(2.5f * s, 2.5f * s)
            )
            drawRoundRect(
                color = algCase.sides.bottom[i],
                topLeft = Offset((15f + i * 24f) * s, 88f * s),
                size = Size(21f * s, 7f * s),
                cornerRadius = CornerRadius(2.5f * s, 2.5f * s)
            )
            drawRoundRect(
                color = algCase.sides.left[i],
                topLeft = Offset(4f * s, (15f + i * 24f) * s),
                size = Size(7f * s, 21f * s),
                cornerRadius = CornerRadius(2.5f * s, 2.5f * s)
            )
            drawRoundRect(
                color = algCase.sides.right[i],
                topLeft = Offset(88f * s, (15f + i * 24f) * s),
                size = Size(7f * s, 21f * s),
                cornerRadius = CornerRadius(2.5f * s, 2.5f * s)
            )
        }
        // Permutation arrows (PLL)
        if (algCase.arrows.isNotEmpty()) {
            val arrowColor = Color(0xFF111113)
            val strokeW = 3.2f * s
            val headLen = 8.5f * s
            val headAngle = 0.52f

            fun cellCenter(idx: Int): Offset {
                val r = idx / 3
                val c = idx % 3
                return Offset((15f + c * 24f + 10.5f) * s, (15f + r * 24f + 10.5f) * s)
            }

            fun drawArrowHead(tip: Offset, angle: Float) {
                val p1 = Offset(
                    tip.x - headLen * cos(angle - headAngle),
                    tip.y - headLen * sin(angle - headAngle)
                )
                val p2 = Offset(
                    tip.x - headLen * cos(angle + headAngle),
                    tip.y - headLen * sin(angle + headAngle)
                )
                val path = Path().apply {
                    moveTo(tip.x, tip.y)
                    lineTo(p1.x, p1.y)
                    lineTo(p2.x, p2.y)
                    close()
                }
                drawPath(path, arrowColor)
            }

            algCase.arrows.forEach { arrow ->
                val pStart = cellCenter(arrow.from)
                val pEnd = cellCenter(arrow.to)
                val angle = atan2(pEnd.y - pStart.y, pEnd.x - pStart.x)
                val lineStart = if (arrow.biDirectional) {
                    Offset(pStart.x + 5f * s * cos(angle), pStart.y + 5f * s * sin(angle))
                } else pStart
                val lineEnd = Offset(pEnd.x - 5f * s * cos(angle), pEnd.y - 5f * s * sin(angle))
                drawLine(
                    color = arrowColor,
                    start = lineStart,
                    end = lineEnd,
                    strokeWidth = strokeW,
                    cap = StrokeCap.Round
                )
                drawArrowHead(pEnd, angle)
                if (arrow.biDirectional) {
                    drawArrowHead(pStart, angle + Math.PI.toFloat())
                }
            }
        }
    }
}

@Composable
fun NgotakLogoMark(size: Dp = 88.dp, modifier: Modifier = Modifier) {
    val palette = listOf(
        CubeColors.Red, CubeColors.Yellow, CubeColors.GreenBright,
        CubeColors.Orange, CubeColors.White, CubeColors.Blue,
        CubeColors.GreenBright, CubeColors.Blue, CubeColors.Yellow
    )
    Canvas(modifier = modifier.size(size)) {
        val s = this.size.minDimension / 96f
        drawRoundRect(
            color = Color(0xFF14161C),
            topLeft = Offset(2f * s, 2f * s),
            size = Size(92f * s, 92f * s),
            cornerRadius = CornerRadius(22f * s, 22f * s)
        )
        for (r in 0 until 3) {
            for (c in 0 until 3) {
                drawRoundRect(
                    color = palette[r * 3 + c],
                    topLeft = Offset((10f + c * 26.5f) * s, (10f + r * 26.5f) * s),
                    size = Size(23f * s, 23f * s),
                    cornerRadius = CornerRadius(5.5f * s, 5.5f * s)
                )
            }
        }
    }
}

@Composable
fun ProgressRing(
    progress: Float,
    trackColor: Color,
    accentColor: Color,
    size: Dp = 62.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val stroke = 6.dp.toPx()
        val inset = stroke / 2f
        val arcSize = Size(this.size.width - stroke, this.size.height - stroke)
        drawArc(
            color = trackColor,
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Round)
        )
        drawArc(
            color = accentColor,
            startAngle = -90f,
            sweepAngle = 360f * progress.coerceIn(0f, 1f),
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Round)
        )
    }
}
