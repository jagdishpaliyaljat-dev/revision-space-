package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AppBorder
import com.example.ui.theme.AppPalette
import com.example.ui.theme.AppRadius

val DashPurplePrimaryShared = AppPalette.accent
val DashTextGrayShared = AppPalette.inkSoft

private data class BottomNavTab(
    val index: Int,
    val label: String,
    val activeIcon: ImageVector,
    val inactiveIcon: ImageVector,
    val testTag: String,
    val onClick: () -> Unit,
    val showLiveDot: Boolean = false
)

/**
 * Alabaster Studio Floating Dock Navigation Bar.
 *
 * - Pure white (#FFFFFF) floating capsule with a crisp 1.dp #E6E3DC border.
 * - Five fixed equal-width slots so buttons never shift sideways under the user's thumb.
 * - Smoothly gliding Carbon Black (#111110) active pill behind the selected tab.
 * - Always-visible short labels under every icon for instant clarity.
 * - Breathing Signal Green (#1F8A68) live dot on Focus while a study timer is running.
 */
@Composable
fun AppBottomNavigationBar(
    selectedBottomNav: Int,
    onNavigateToHome: () -> Unit,
    onNavigateToSubjects: () -> Unit,
    onNavigateToTimer: () -> Unit,
    onNavigateToTodoList: () -> Unit,
    onNavigateToProfile: () -> Unit,
    isFocusActive: Boolean = false
) {
    val tabs = listOf(
        BottomNavTab(
            index = 0,
            label = "Home",
            activeIcon = Icons.Rounded.Home,
            inactiveIcon = Icons.Outlined.Home,
            testTag = "home_tab",
            onClick = onNavigateToHome
        ),
        BottomNavTab(
            index = 1,
            label = "Subjects",
            activeIcon = Icons.Rounded.Layers,
            inactiveIcon = Icons.Outlined.Layers,
            testTag = "subjects_tab",
            onClick = onNavigateToSubjects
        ),
        BottomNavTab(
            index = 2,
            label = "Focus",
            activeIcon = Icons.Rounded.Timer,
            inactiveIcon = Icons.Outlined.Timer,
            testTag = "timer_tab",
            onClick = onNavigateToTimer,
            showLiveDot = isFocusActive
        ),
        BottomNavTab(
            index = 3,
            label = "To-Do",
            activeIcon = Icons.Rounded.Assignment,
            inactiveIcon = Icons.Outlined.Assignment,
            testTag = "todo_tab",
            onClick = onNavigateToTodoList
        ),
        BottomNavTab(
            index = 4,
            label = "Profile",
            activeIcon = Icons.Rounded.Person,
            inactiveIcon = Icons.Outlined.Person,
            testTag = "profile_tab",
            onClick = onNavigateToProfile
        )
    )

    val barShape = RoundedCornerShape(AppRadius.pill)
    val hasValidSelection = selectedBottomNav in tabs.indices
    val targetIndex = if (hasValidSelection) selectedBottomNav else 0

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Transparent)
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .clip(barShape)
                .background(AppPalette.surface, barShape)
                .border(AppBorder.dock, AppPalette.dockBorder, barShape)
                .padding(5.dp)
        ) {
            val slotWidth = maxWidth / tabs.size
            val indicatorOffset by animateDpAsState(
                targetValue = slotWidth * targetIndex,
                animationSpec = spring(
                    dampingRatio = 0.82f,
                    stiffness = Spring.StiffnessMediumLow
                ),
                label = "dock_indicator_offset"
            )
            val indicatorAlpha by animateFloatAsState(
                targetValue = if (hasValidSelection) 1f else 0f,
                animationSpec = tween(durationMillis = 180, easing = EaseOutCubic),
                label = "dock_indicator_alpha"
            )

            // Gliding Carbon Black active pill
            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(slotWidth)
                    .fillMaxHeight()
                    .alpha(indicatorAlpha)
                    .padding(horizontal = 2.dp, vertical = 1.dp)
                    .clip(RoundedCornerShape(AppRadius.pill))
                    .background(AppPalette.ink)
            )

            // Fixed equal-width interactive tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .selectableGroup(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { tab ->
                    DockNavItem(
                        tab = tab,
                        isSelected = selectedBottomNav == tab.index,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
            }
        }
    }
}

@Composable
private fun DockNavItem(
    tab: BottomNavTab,
    isSelected: Boolean,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val contentTint by animateColorAsState(
        targetValue = if (isSelected) AppPalette.surface else AppPalette.muted,
        animationSpec = tween(durationMillis = 180, easing = EaseOutCubic),
        label = "dock_item_tint"
    )
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.91f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "dock_item_scale"
    )

    Column(
        modifier = modifier
            .scale(pressScale)
            .clip(RoundedCornerShape(AppRadius.pill))
            .selectable(
                selected = isSelected,
                role = Role.Tab,
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    if (!isSelected) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    tab.onClick()
                }
            )
            .testTag(tab.testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            Icon(
                imageVector = if (isSelected) tab.activeIcon else tab.inactiveIcon,
                contentDescription = tab.label,
                tint = contentTint,
                modifier = Modifier.size(20.dp)
            )
            if (tab.showLiveDot) {
                LiveFocusIndicatorDot(
                    ringColor = if (isSelected) AppPalette.ink else AppPalette.surface,
                    modifier = Modifier.offset(x = 4.dp, y = (-2).dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = tab.label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 9.5.sp,
                lineHeight = 11.sp,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                letterSpacing = 0.1.sp
            ),
            color = contentTint,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Clip
        )
    }
}

@Composable
private fun LiveFocusIndicatorDot(
    ringColor: Color,
    modifier: Modifier = Modifier
) {
    val pulseTransition = rememberInfiniteTransition(label = "focus_live_dot")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "focus_dot_scale"
    )
    Box(
        modifier = modifier
            .size(9.dp)
            .clip(CircleShape)
            .background(ringColor)
            .padding(1.5.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .scale(pulseScale)
                .clip(CircleShape)
                .background(AppPalette.signal)
        )
    }
}
