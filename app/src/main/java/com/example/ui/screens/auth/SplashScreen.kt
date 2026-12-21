package com.example.ui.screens.auth

import androidx.compose.animation.core.EaseOutBack
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(isSetupComplete: Boolean, onTransitionComplete: () -> Unit) {
    var logoAppeared by remember { mutableStateOf(false) }
    var textAppeared by remember { mutableStateOf(false) }
    var progressStarted by remember { mutableStateOf(false) }
    var exitStarted by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        logoAppeared = true
        delay(220)
        textAppeared = true
        progressStarted = true
    }

    LaunchedEffect(isSetupComplete, textAppeared) {
        if (isSetupComplete && textAppeared) {
            delay(1050)
            exitStarted = true
            delay(320)
            onTransitionComplete()
        }
    }

    val logoScale by animateFloatAsState(
        targetValue = when {
            exitStarted -> 1.08f
            logoAppeared -> 1f
            else -> 0.72f
        },
        animationSpec = tween(
            durationMillis = if (exitStarted) 300 else 650,
            easing = if (exitStarted) FastOutSlowInEasing else EaseOutBack
        ),
        label = "splash_logo_scale"
    )

    val contentAlpha by animateFloatAsState(
        targetValue = if (exitStarted) 0f else if (logoAppeared) 1f else 0f,
        animationSpec = tween(durationMillis = if (exitStarted) 300 else 500),
        label = "splash_content_alpha"
    )

    val textAlpha by animateFloatAsState(
        targetValue = if (exitStarted) 0f else if (textAppeared) 1f else 0f,
        animationSpec = tween(durationMillis = 480, easing = EaseOutCubic),
        label = "splash_text_alpha"
    )

    val textOffsetY by animateFloatAsState(
        targetValue = if (textAppeared) 0f else 18f,
        animationSpec = tween(durationMillis = 520, easing = EaseOutCubic),
        label = "splash_text_offset"
    )

    val progressFraction by animateFloatAsState(
        targetValue = if (progressStarted) 1f else 0f,
        animationSpec = tween(durationMillis = 980, easing = FastOutSlowInEasing),
        label = "splash_progress"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "splash_ambient")
    val orbitAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "splash_orbit"
    )
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "splash_glow_pulse"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF120B2E),
                        Color(0xFF2B1065),
                        Color(0xFF5B21B6),
                        Color(0xFF7C3AED)
                    )
                )
            )
    ) {
        // Soft ambient radial lighting without heavy blur passes
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFA855F7).copy(alpha = 0.34f), Color.Transparent),
                    center = Offset(size.width * 0.85f, size.height * 0.14f),
                    radius = size.width * 0.72f
                ),
                center = Offset(size.width * 0.85f, size.height * 0.14f),
                radius = size.width * 0.72f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF6366F1).copy(alpha = 0.28f), Color.Transparent),
                    center = Offset(size.width * 0.12f, size.height * 0.78f),
                    radius = size.width * 0.68f
                ),
                center = Offset(size.width * 0.12f, size.height * 0.78f),
                radius = size.width * 0.68f
            )
        }

        // Centered brand emblem + wordmark
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .alpha(contentAlpha)
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(164.dp)
                    .scale(logoScale),
                contentAlignment = Alignment.Center
            ) {
                // Pulsing radial halo behind icon
                Box(
                    modifier = Modifier
                        .size(144.dp)
                        .scale(glowPulse)
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFFC084FC).copy(alpha = 0.42f),
                                    Color.Transparent
                                )
                            ),
                            shape = CircleShape
                        )
                )

                // Thin rotating geometric orbit rings
                Canvas(
                    modifier = Modifier
                        .size(152.dp)
                        .rotate(orbitAngle)
                ) {
                    drawArc(
                        color = Color.White.copy(alpha = 0.22f),
                        startAngle = 0f,
                        sweepAngle = 210f,
                        useCenter = false,
                        style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = Color(0xFFE9D5FF).copy(alpha = 0.45f),
                        startAngle = 245f,
                        sweepAngle = 70f,
                        useCenter = false,
                        style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                // Elevated glass frame holding the launcher icon
                Box(
                    modifier = Modifier
                        .size(104.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(Color.White.copy(alpha = 0.14f))
                        .border(
                            width = 1.2.dp,
                            color = Color.White.copy(alpha = 0.34f),
                            shape = RoundedCornerShape(28.dp)
                        )
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.app_icon),
                        contentDescription = "SmartRevise",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(20.dp))
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Column(
                modifier = Modifier
                    .alpha(textAlpha)
                    .offset(y = textOffsetY.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.ExtraBold)) {
                            append("Smart")
                        }
                        withStyle(SpanStyle(color = Color(0xFFDDD6FE), fontWeight = FontWeight.Medium)) {
                            append("Revise")
                        }
                    },
                    fontSize = 36.sp,
                    letterSpacing = (-0.5).sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.White.copy(alpha = 0.10f))
                        .border(
                            width = 0.8.dp,
                            color = Color.White.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(999.dp)
                        )
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Revise Smarter. Achieve Faster.",
                        color = Color.White.copy(alpha = 0.90f),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 0.3.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Bottom loading track
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 36.dp)
                .alpha(textAlpha),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(148.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color.White.copy(alpha = 0.18f))
            ) {
                Box(
                    modifier = Modifier
                        .width((148f * progressFraction).dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Color(0xFFDDD6FE), Color.White)
                            )
                        )
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = if (isSetupComplete) "Ready to learn" else "Preparing your workspace...",
                    color = Color.White.copy(alpha = 0.72f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.2.sp
                )
            }
        }
    }
}
