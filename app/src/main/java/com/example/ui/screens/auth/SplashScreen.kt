package com.example.ui.screens.auth

import androidx.compose.animation.core.EaseOutBack
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.AppBorder
import com.example.ui.theme.AppPalette
import com.example.ui.theme.AppRadius
import com.example.ui.theme.AppSpacing
import com.example.ui.theme.ConcentricAura
import com.example.ui.theme.Fraunces
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(isSetupComplete: Boolean, onTransitionComplete: () -> Unit) {
    var logoAppeared by remember { mutableStateOf(false) }
    var textAppeared by remember { mutableStateOf(false) }
    var progressStarted by remember { mutableStateOf(false) }
    var exitStarted by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        logoAppeared = true
        delay(100)
        textAppeared = true
        progressStarted = true
    }

    LaunchedEffect(isSetupComplete, textAppeared) {
        if (isSetupComplete && textAppeared) {
            delay(420)
            exitStarted = true
            delay(180)
            onTransitionComplete()
        }
    }

    val logoScale by animateFloatAsState(
        targetValue = when {
            exitStarted -> 1.04f
            logoAppeared -> 1f
            else -> 0.86f
        },
        animationSpec = tween(
            durationMillis = if (exitStarted) 180 else 420,
            easing = if (exitStarted) FastOutSlowInEasing else EaseOutBack
        ),
        label = "splash_logo_scale"
    )

    val contentAlpha by animateFloatAsState(
        targetValue = if (exitStarted) 0f else if (logoAppeared) 1f else 0f,
        animationSpec = tween(durationMillis = if (exitStarted) 180 else 320),
        label = "splash_content_alpha"
    )

    val textAlpha by animateFloatAsState(
        targetValue = if (exitStarted) 0f else if (textAppeared) 1f else 0f,
        animationSpec = tween(durationMillis = 280, easing = EaseOutCubic),
        label = "splash_text_alpha"
    )

    val textOffsetY by animateFloatAsState(
        targetValue = if (textAppeared) 0f else 14f,
        animationSpec = tween(durationMillis = 320, easing = EaseOutCubic),
        label = "splash_text_offset"
    )

    val progressFraction by animateFloatAsState(
        targetValue = if (progressStarted) 1f else 0f,
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "splash_progress"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppPalette.canvas)
    ) {
        // Signature Alabaster Studio ConcentricAura hairline rings
        ConcentricAura(
            modifier = Modifier.fillMaxSize(),
            ringCount = 5,
            ringColor = AppPalette.line,
            strokeWidth = AppBorder.hairline,
            innerRadiusFraction = 0.20f,
            stepRadiusFraction = 0.14f,
            alphaStep = 0.10f
        )

        // Centered brand emblem + editorial serif wordmark
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .alpha(contentAlpha)
                .padding(horizontal = AppSpacing.screenHorizontal),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(104.dp)
                    .scale(logoScale)
                    .clip(RoundedCornerShape(AppRadius.cardLarge))
                    .background(AppPalette.surface)
                    .border(
                        width = AppBorder.hairline,
                        color = AppPalette.line,
                        shape = RoundedCornerShape(AppRadius.cardLarge)
                    )
                    .padding(10.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.app_icon),
                    contentDescription = "SmartRevise",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(18.dp))
                )
            }

            Spacer(modifier = Modifier.height(26.dp))

            Column(
                modifier = Modifier
                    .alpha(textAlpha)
                    .offset(y = textOffsetY.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "SmartRevise",
                    fontFamily = Fraunces,
                    fontWeight = FontWeight.Normal,
                    fontSize = 40.sp,
                    lineHeight = 44.sp,
                    letterSpacing = (-1.1).sp,
                    color = AppPalette.ink
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Revise smarter, remember longer.",
                    fontFamily = Fraunces,
                    fontStyle = FontStyle.Italic,
                    fontWeight = FontWeight.Normal,
                    fontSize = 15.sp,
                    color = AppPalette.inkSoft,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Bottom minimal hairline loading track
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 42.dp)
                .alpha(textAlpha),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(128.dp)
                    .height(2.5.dp)
                    .clip(RoundedCornerShape(AppRadius.pill))
                    .background(AppPalette.line)
            ) {
                Box(
                    modifier = Modifier
                        .width((128f * progressFraction).dp)
                        .height(2.5.dp)
                        .clip(RoundedCornerShape(AppRadius.pill))
                        .background(AppPalette.accent)
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(if (isSetupComplete) AppPalette.signal else AppPalette.mutedLight)
                )
                Text(
                    text = if (isSetupComplete) "READY TO LEARN" else "PREPARING WORKSPACE",
                    style = MaterialTheme.typography.labelSmall,
                    color = AppPalette.muted
                )
            }
        }
    }
}
