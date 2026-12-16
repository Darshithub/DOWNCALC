package com.example.download_time_calculator.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.download_time_calculator.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashIntroOverlay(
    visible: Boolean,
    onFinished: () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        exit = fadeOut(animationSpec = tween(380, easing = FastOutSlowInEasing)) +
            scaleOut(targetScale = 1.06f, animationSpec = tween(380, easing = FastOutSlowInEasing))
    ) {
        SplashIntroContent(onFinished = onFinished)
    }
}

@Composable
fun SplashIntroContent(
    onFinished: () -> Unit,
    previewProgress: Float? = null
) {
    val logoScale = remember { Animatable(if (previewProgress != null) 1f else 0.55f) }
    val logoAlpha = remember { Animatable(if (previewProgress != null) 1f else 0f) }
    val textAlpha = remember { Animatable(if (previewProgress != null) 1f else 0f) }
    val textOffsetY = remember { Animatable(if (previewProgress != null) 0f else 24f) }
    val sweepProgress = remember { Animatable(previewProgress ?: 0f) }

    val infiniteTransition = rememberInfiniteTransition(label = "splash_orbit")
    val orbitAngle = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbit_angle"
    )
    val glowPulse = infiniteTransition.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_pulse"
    )

    LaunchedEffect(previewProgress) {
        if (previewProgress != null) return@LaunchedEffect
        launch {
            logoAlpha.animateTo(1f, animationSpec = tween(360))
        }
        launch {
            logoScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        launch {
            delay(220)
            launch { textAlpha.animateTo(1f, animationSpec = tween(420)) }
            launch {
                textOffsetY.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(420, easing = FastOutSlowInEasing)
                )
            }
        }
        launch {
            delay(180)
            sweepProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1350, easing = FastOutSlowInEasing)
            )
        }
        delay(1750)
        onFinished()
    }

    val cyan = Color(0xFF22D3EE)
    val blue = Color(0xFF4DA3FF)
    val violet = Color(0xFF8B7CFF)
    val bgTop = Color(0xFF060A11)
    val bgBottom = Color(0xFF0B111C)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(bgTop, bgBottom)))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onFinished
            )
            .safeDrawingPadding(),
        contentAlignment = Alignment.Center
    ) {
        // Ambient radial aura behind the emblem
        Canvas(modifier = Modifier.size(320.dp)) {
            val radius = size.minDimension / 2f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        blue.copy(alpha = 0.26f * glowPulse.value),
                        violet.copy(alpha = 0.14f * glowPulse.value),
                        Color.Transparent
                    ),
                    center = center,
                    radius = radius
                ),
                radius = radius
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 24.dp)
        ) {
            // Animated orbital speed ring + logo
            Box(
                modifier = Modifier.size(226.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(logoAlpha.value)
                ) {
                    val strokePx = 4.dp.toPx()
                    val pad = strokePx + 4.dp.toPx()
                    val arcSize = Size(size.width - pad * 2, size.height - pad * 2)
                    val topLeft = Offset(pad, pad)

                    // Subtle track ring
                    drawArc(
                        color = Color(0xFF1E2B3A),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx * 0.6f)
                    )

                    // Rotating gradient speed sweep
                    val sweepAngle = 140f + 160f * sweepProgress.value
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(cyan, blue, violet, cyan)
                        ),
                        startAngle = orbitAngle.value - 90f,
                        sweepAngle = sweepAngle,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round)
                    )
                }

                Image(
                    painter = painterResource(id = R.drawable.downcalc_logo),
                    contentDescription = "DownCalc Logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(152.dp)
                        .scale(logoScale.value)
                        .alpha(logoAlpha.value)
                        .clip(RoundedCornerShape(32.dp))
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .alpha(textAlpha.value)
                    .padding(top = textOffsetY.value.dp)
            ) {
                Text(
                    text = "DownCalc",
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.5.sp
                    ),
                    color = Color(0xFFF5F7FA)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Know Before You Download.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = blue,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Animated download sweep bar
            Box(
                modifier = Modifier
                    .width(180.dp)
                    .height(5.dp)
                    .alpha(textAlpha.value)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Color(0xFF18222E))
            ) {
                Box(
                    modifier = Modifier
                        .width((180f * sweepProgress.value).dp)
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(
                            Brush.horizontalGradient(listOf(cyan, blue, violet))
                        )
                )
            }
        }
    }
}
