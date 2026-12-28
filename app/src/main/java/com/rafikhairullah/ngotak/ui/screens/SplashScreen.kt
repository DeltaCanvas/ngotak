package com.rafikhairullah.ngotak.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rafikhairullah.ngotak.ui.components.LiquidGlassSurface
import com.rafikhairullah.ngotak.ui.components.NgotakLogoMark
import com.rafikhairullah.ngotak.ui.components.iosPress
import com.rafikhairullah.ngotak.ui.theme.NgotakTheme
import com.rafikhairullah.ngotak.ui.theme.SFProDisplay

@Composable
fun SplashScreen(onStart: () -> Unit) {
    val c = NgotakTheme.colors
    val infinite = rememberInfiniteTransition(label = "splash_float")
    val offsetY by infinite.animateFloat(
        initialValue = 0f,
        targetValue = -10f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float_y"
    )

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
            modifier = Modifier.graphicsLayer { translationY = offsetY }
        ) {
            Box(modifier = Modifier.padding(14.dp)) {
                NgotakLogoMark(size = 92.dp)
            }
        }

        Spacer(Modifier.height(26.dp))

        Text(
            text = "Ngotak",
            fontFamily = SFProDisplay,
            fontWeight = FontWeight.Bold,
            fontSize = 38.sp,
            letterSpacing = (-1.1).sp,
            color = c.text
        )

        Spacer(Modifier.height(6.dp))

        Text(
            text = "2-Look OLL • PLL • Cross Trainer",
            fontFamily = SFProDisplay,
            fontWeight = FontWeight.Normal,
            fontSize = 13.sp,
            color = c.sub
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
            fontSize = 13.sp
        )

        Spacer(Modifier.height(26.dp))

        LiquidGlassSurface(
            shape = CircleShape,
            elevation = 10.dp,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .iosPress(onClick = onStart)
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
