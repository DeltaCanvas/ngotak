package com.rafikhairullah.ngotak.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rafikhairullah.ngotak.ui.components.LiquidGlassSurface
import com.rafikhairullah.ngotak.ui.components.iosPress
import com.rafikhairullah.ngotak.ui.theme.NgotakTheme
import com.rafikhairullah.ngotak.ui.theme.SFProDisplay
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(onStart: () -> Unit) {
    val c = NgotakTheme.colors
    val scope = rememberCoroutineScope()
    var exiting by remember { mutableStateOf(false) }

    val appleEase = remember { CubicBezierEasing(0.22f, 1f, 0.36f, 1f) }
    val solveEase = remember { CubicBezierEasing(0.32f, 0.72f, 0f, 1f) }
    val exitEase = remember { CubicBezierEasing(0.32f, 0f, 0.67f, 0f) }

    val logoIn = remember { Animatable(0f) }
    val tileProgress = remember { List(9) { Animatable(0f) } }
    val text1 = remember { Animatable(0f) }
    val text2 = remember { Animatable(0f) }
    val text3 = remember { Animatable(0f) }
    val btnIn = remember { Animatable(0f) }
    val exitAnim = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch { logoIn.animateTo(1f, tween(800, easing = appleEase)) }
        tileProgress.forEachIndexed { idx, anim ->
            launch {
                delay(110L + idx * 46L)
                anim.animateTo(1f, tween(560, easing = solveEase))
            }
        }
        launch { delay(280L); text1.animateTo(1f, tween(540, easing = appleEase)) }
        launch { delay(370L); text2.animateTo(1f, tween(540, easing = appleEase)) }
        launch { delay(450L); text3.animateTo(1f, tween(540, easing = appleEase)) }
        launch { delay(530L); btnIn.animateTo(1f, tween(540, easing = appleEase)) }
    }

    val infinite = rememberInfiniteTransition(label = "splash_float")
    val floatY by infinite.animateFloat(
        initialValue = 0f,
        targetValue = -8f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float_y"
    )

    val tileColors = remember {
        listOf(
            Color(0xFFDC2626), Color(0xFFFFD60A), Color(0xFF16A34A),
            Color(0xFFF97316), Color(0xFFFFFFFF), Color(0xFF2563EB),
            Color(0xFF16A34A), Color(0xFF2563EB), Color(0xFFFFD60A)
        )
    }
    val tileOffsets = remember {
        listOf(
            Pair(-22f, -20f) to -35f, Pair(0f, -26f) to 22f, Pair(22f, -18f) to 40f,
            Pair(-26f, 0f) to -25f, Pair(0f, 0f) to 18f, Pair(26f, 0f) to -32f,
            Pair(-20f, 22f) to 38f, Pair(0f, 26f) to -24f, Pair(22f, 20f) to 30f
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        LiquidGlassSurface(
            shape = RoundedCornerShape(32.dp),
            elevation = 14.dp,
            modifier = Modifier.graphicsLayer {
                val e = exitAnim.value
                alpha = logoIn.value * (1f - e)
                val sc = (0.7f + 0.3f * logoIn.value) * (1f + 0.2f * e)
                scaleX = sc
                scaleY = sc
                rotationZ = (1f - logoIn.value) * -9f
                translationY = (1f - logoIn.value) * -42f + floatY * logoIn.value - e * 28f
            }
        ) {
            Box(modifier = Modifier.padding(14.dp)) {
                Canvas(modifier = Modifier.size(92.dp)) {
                    val unit = size.width / 96f
                    drawRoundRect(
                        color = Color(0xFF14161C),
                        topLeft = Offset(2f * unit, 2f * unit),
                        size = Size(92f * unit, 92f * unit),
                        cornerRadius = CornerRadius(22f * unit, 22f * unit)
                    )
                    for (row in 0..2) {
                        for (col in 0..2) {
                            val idx = row * 3 + col
                            val p = tileProgress[idx].value
                            val (xy, rot) = tileOffsets[idx]
                            val cx = (10f + col * 26.5f + 11.5f) * unit
                            val cy = (10f + row * 26.5f + 11.5f) * unit
                            val tileS = 23f * unit
                            val curScale = 0.32f + 0.68f * p
                            val curX = cx + xy.first * unit * (1f - p)
                            val curY = cy + xy.second * unit * (1f - p)
                            withTransform({
                                translate(curX, curY)
                                rotate((1f - p) * rot)
                                scale(curScale, curScale)
                            }) {
                                drawRoundRect(
                                    color = tileColors[idx].copy(alpha = p.coerceIn(0f, 1f)),
                                    topLeft = Offset(-tileS / 2f, -tileS / 2f),
                                    size = Size(tileS, tileS),
                                    cornerRadius = CornerRadius(5.5f * unit, 5.5f * unit)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(26.dp))

        Text(
            text = "Ngotak",
            fontFamily = SFProDisplay,
            fontWeight = FontWeight.Bold,
            fontSize = 38.sp,
            letterSpacing = (-1.1).sp,
            color = c.text,
            modifier = Modifier.graphicsLayer {
                alpha = text1.value * (1f - exitAnim.value)
                translationY = (1f - text1.value) * 24f + exitAnim.value * 18f
            }
        )

        Spacer(Modifier.height(6.dp))

        Text(
            text = "2-Look OLL • PLL • Cross Trainer",
            fontFamily = SFProDisplay,
            fontWeight = FontWeight.Normal,
            fontSize = 13.sp,
            color = c.sub,
            modifier = Modifier.graphicsLayer {
                alpha = text2.value * (1f - exitAnim.value)
                translationY = (1f - text2.value) * 20f + exitAnim.value * 18f
            }
        )

        Spacer(Modifier.height(22.dp))

        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = c.sub)) { append("by ") }
                withStyle(SpanStyle(color = c.text, fontWeight = FontWeight.Medium)) {
                    append("Rafi Khairullah")
                }
            },
            fontFamily = SFProDisplay,
            fontSize = 13.sp,
            modifier = Modifier.graphicsLayer {
                alpha = text3.value * (1f - exitAnim.value)
                translationY = (1f - text3.value) * 18f + exitAnim.value * 18f
            }
        )

        Spacer(Modifier.height(26.dp))

        LiquidGlassSurface(
            shape = CircleShape,
            elevation = 10.dp,
            modifier = Modifier
                .graphicsLayer {
                    alpha = btnIn.value * (1f - exitAnim.value)
                    val sc = (0.94f + 0.06f * btnIn.value) * (1f - 0.04f * exitAnim.value)
                    scaleX = sc
                    scaleY = sc
                    translationY = (1f - btnIn.value) * 22f + exitAnim.value * 20f
                }
                .heightIn(min = 48.dp)
                .iosPress {
                    if (exiting) return@iosPress
                    exiting = true
                    scope.launch {
                        exitAnim.animateTo(1f, tween(340, easing = exitEase))
                        onStart()
                    }
                }
        ) {
            Box(
                modifier = Modifier.padding(horizontal = 42.dp, vertical = 13.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Start",
                    fontFamily = SFProDisplay,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = c.text
                )
            }
        }
    }
}
