package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AppPalette

val DashPurplePrimaryShared = AppPalette.Brand
val DashTextGrayShared = AppPalette.InkSecondary

/**
 * Sleek Midnight Expanding Pill Bottom Navigation Bar.
 *
 * - Floating dark midnight capsule with subtle luminous hairline border and soft violet shadow.
 * - Active tab smoothly expands into a glowing violet-indigo pill showing Icon + Label.
 * - Inactive tabs render as crisp, minimal outlined icons for maximum visual calm.
 */
@Composable
fun AppBottomNavigationBar(
    selectedBottomNav: Int,
    onNavigateToHome: () -> Unit,
    onNavigateToSubjects: () -> Unit,
    onNavigateToTimer: () -> Unit,
    onNavigateToTodoList: () -> Unit,
    onNavigateToProfile: () -> Unit
) {
    val barShape = RoundedCornerShape(38.dp)
    val midnightBrush = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF1A1538),
            Color(0xFF110E26)
        )
    )
    val borderBrush = Brush.horizontalGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.16f),
            AppPalette.BrandLight.copy(alpha = 0.34f),
            Color.White.copy(alpha = 0.12f)
        )
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(77.dp)
                .shadow(
                    elevation = 24.dp,
                    shape = barShape,
                    clip = false,
                    ambientColor = Color(0xFF09061A).copy(alpha = 0.55f),
                    spotColor = AppPalette.Brand.copy(alpha = 0.42f)
                )
                .clip(barShape)
                .background(midnightBrush, barShape)
                .border(1.dp, borderBrush, barShape)
                .padding(horizontal = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ExpandingPillNavItem(
                isSelected = selectedBottomNav == 0,
                label = "Home",
                activeIcon = Icons.Rounded.Home,
                inactiveIcon = Icons.Outlined.Home,
                onClick = onNavigateToHome,
                testTag = "home_tab"
            )
            ExpandingPillNavItem(
                isSelected = selectedBottomNav == 1,
                label = "Subjects",
                activeIcon = Icons.Rounded.Layers,
                inactiveIcon = Icons.Outlined.Layers,
                onClick = onNavigateToSubjects,
                testTag = "subjects_tab"
            )
            ExpandingPillNavItem(
                isSelected = selectedBottomNav == 2,
                label = "Focus",
                activeIcon = Icons.Rounded.Timer,
                inactiveIcon = Icons.Outlined.Timer,
                onClick = onNavigateToTimer,
                testTag = "timer_tab"
            )
            ExpandingPillNavItem(
                isSelected = selectedBottomNav == 3,
                label = "To-Do",
                activeIcon = Icons.Rounded.Assignment,
                inactiveIcon = Icons.Outlined.Assignment,
                onClick = onNavigateToTodoList,
                testTag = "todo_tab"
            )
            ExpandingPillNavItem(
                isSelected = selectedBottomNav == 4,
                label = "Profile",
                activeIcon = Icons.Rounded.Person,
                inactiveIcon = Icons.Outlined.Person,
                onClick = onNavigateToProfile,
                testTag = "profile_tab"
            )
        }
    }
}

@Composable
private fun ExpandingPillNavItem(
    isSelected: Boolean,
    label: String,
    activeIcon: ImageVector,
    inactiveIcon: ImageVector,
    onClick: () -> Unit,
    testTag: String
) {
    val haptic = LocalHapticFeedback.current
    val pillShape = RoundedCornerShape(999.dp)

    val iconTint by animateColorAsState(
        targetValue = if (isSelected) Color.White else Color.White.copy(alpha = 0.56f),
        animationSpec = tween(durationMillis = 180, easing = EaseOutCubic),
        label = "nav_icon_tint"
    )
    val iconScale by animateFloatAsState(
        targetValue = if (isSelected) 1.06f else 0.96f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "nav_icon_scale"
    )

    val activeBackground = Brush.horizontalGradient(
        colors = listOf(Color(0xFF7C3AED), Color(0xFF6366F1))
    )

    val itemModifier = Modifier
        .then(
            if (isSelected) {
                Modifier
                    .shadow(
                        elevation = 10.dp,
                        shape = pillShape,
                        clip = false,
                        ambientColor = AppPalette.Brand.copy(alpha = 0.45f),
                        spotColor = AppPalette.BrandLight.copy(alpha = 0.55f)
                    )
                    .clip(pillShape)
                    .background(activeBackground, pillShape)
                    .border(
                        width = 0.8.dp,
                        color = Color.White.copy(alpha = 0.24f),
                        shape = pillShape
                    )
            } else {
                Modifier.clip(pillShape)
            }
        )
        .clickable(
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            },
            indication = null,
            interactionSource = remember { MutableInteractionSource() }
        )
        .animateContentSize(
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMedium
            )
        )
        .padding(
            horizontal = if (isSelected) 18.dp else 13.dp,
            vertical = 13.dp
        )
        .testTag(testTag)

    Row(
        modifier = itemModifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = if (isSelected) activeIcon else inactiveIcon,
            contentDescription = label,
            tint = iconTint,
            modifier = Modifier
                .size(25.dp)
                .scale(iconScale)
        )

        AnimatedVisibility(
            visible = isSelected,
            enter = fadeIn(tween(180)) + expandHorizontally(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMedium
                ),
                expandFrom = Alignment.Start
            ),
            exit = fadeOut(tween(120)) + shrinkHorizontally(
                animationSpec = tween(140),
                shrinkTowards = Alignment.Start
            )
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Spacer(modifier = Modifier.width(7.dp))
                Text(
                    text = label,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.2.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Clip
                )
            }
        }
    }
}
