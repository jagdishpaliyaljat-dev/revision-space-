package com.example.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Shared Alabaster Studio UI primitives.
 * Zero-elevation hairline cards, ConcentricAura rings, Eyebrow labels,
 * live status dots, and calm editorial empty states.
 */
@Composable
fun AppSurfaceCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = AppRadius.card,
    containerColor: Color = AppPalette.surface,
    borderColor: Color = AppPalette.line,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(cornerRadius),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(AppBorder.hairline, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        content = content
    )
}

@Composable
fun Hairline(
    modifier: Modifier = Modifier,
    color: Color = AppPalette.lineSoft
) {
    HorizontalDivider(
        modifier = modifier,
        thickness = AppBorder.hairline,
        color = color
    )
}

/**
 * Signature Alabaster Studio ConcentricAura:
 * Subtle 0.75.dp concentric circular hairline rings (#E8E5DF) for calm
 * architectural texture behind Hero sections, Splash, Onboarding, and focus screens.
 */
@Composable
fun ConcentricAura(
    modifier: Modifier = Modifier,
    ringCount: Int = 4,
    ringColor: Color = AppPalette.line,
    strokeWidth: Dp = AppBorder.hairline,
    centerFraction: Offset = Offset(0.5f, 0.5f),
    innerRadiusFraction: Float = 0.22f,
    stepRadiusFraction: Float = 0.14f,
    alphaStep: Float = 0.14f
) {
    Canvas(modifier = modifier) {
        val baseDim = size.minDimension
        val center = Offset(size.width * centerFraction.x, size.height * centerFraction.y)
        val strokePx = strokeWidth.toPx()
        for (i in 0 until ringCount) {
            val radius = baseDim * (innerRadiusFraction + i * stepRadiusFraction)
            val alpha = (1f - i * alphaStep).coerceIn(0.32f, 1f)
            drawCircle(
                color = ringColor.copy(alpha = alpha),
                radius = radius,
                center = center,
                style = Stroke(width = strokePx)
            )
        }
    }
}

@Composable
fun Eyebrow(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = AppPalette.muted
) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = color,
        modifier = modifier
    )
}

@Composable
fun LiveSignalPill(
    label: String,
    modifier: Modifier = Modifier,
    dotColor: Color = AppPalette.signal,
    containerColor: Color = AppPalette.accentSoft,
    contentColor: Color = AppPalette.accentDeep
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(AppRadius.pill))
            .background(containerColor)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = contentColor
        )
    }
}

@Composable
fun AppSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = AppSpacing.screenHorizontal, vertical = AppSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = AppPalette.muted
        )
        trailing?.invoke()
    }
}

@Composable
fun AppIconBadge(
    icon: ImageVector,
    tint: Color = AppPalette.accent,
    backgroundColor: Color = AppPalette.canvasAlt,
    size: Dp = 40.dp,
    iconSize: Dp = 20.dp,
    cornerRadius: Dp = 12.dp
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(backgroundColor)
            .border(AppBorder.hairline, AppPalette.line, RoundedCornerShape(cornerRadius)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
fun AppEmptyState(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = AppSpacing.screenHorizontal, vertical = AppSpacing.xxxl),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AppIconBadge(
            icon = icon,
            tint = AppPalette.inkSoft,
            backgroundColor = AppPalette.canvasAlt,
            size = 56.dp,
            iconSize = 24.dp,
            cornerRadius = 16.dp
        )
        Spacer(modifier = Modifier.height(AppSpacing.md))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = AppPalette.ink,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(AppSpacing.xs))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = AppPalette.muted,
            textAlign = TextAlign.Center
        )
    }
}
