package com.example.ui.theme

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith

/**
 * Shared SmartRevise motion tokens.
 * Lightweight, spring-tuned transitions built to stay at 60/120fps on mobile devices.
 */
object AppMotion {
    const val EnterMs = 220
    const val ExitMs = 160
    const val QuickMs = 140

    val EaseStandard = FastOutSlowInEasing
    val EaseEnter = EaseOutCubic

    fun <T> bouncySpring() = spring<T>(
        dampingRatio = Spring.DampingRatioLowBouncy,
        stiffness = Spring.StiffnessMediumLow
    )

    fun <T> smoothSpring() = spring<T>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMedium
    )

    fun tabContentTransform(): ContentTransform {
        return (fadeIn(tween(EnterMs, easing = EaseEnter)) +
            slideInVertically(tween(EnterMs, easing = EaseEnter)) { it / 16 }) togetherWith
            (fadeOut(tween(QuickMs, easing = EaseStandard)) +
                slideOutVertically(tween(QuickMs, easing = EaseStandard)) { -it / 24 })
    }
}
