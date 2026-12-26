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
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import com.example.ui.theme.AppSpacing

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
 * Alabaster Studio Floating Light Pill Dock.
 *
 * - Pure white (#FFFFFF) floating capsule with zero drop shadow and a crisp 1.dp #E6E3DC border.
 * - Active tab expands into a solid Carbon Black (#111110) pill with white icon & Plus Jakarta Sans label.
 * - Inactive tabs use Stone Gray (#7D7C76) icons.
 * - Optional Signal Green (#1F8A68) live dot on Focus while a study timer is active.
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

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Transparent)
            .navigationBarsPadding()
            .padding(horizontal = AppSpacing.screenHorizontal, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .clip(barShape)
                .background(AppPalette.surface, barShape)
                .border(AppBorder.dock, AppPalette.dockBorder, barShape)
                .padding(horizontal = 6.dp, vertical = 6.dp)
                .selectableGroup(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            tabs.forEach { tab ->
                FloatingPillNavItem(
                    tab = tab,
                    isSelected = selectedBottomNav == tab.index,
                    modifier = if (selectedBottomNav == tab.index) {
                        Modifier
                    } else {
                        Modifier
                    }
                )
            }
        }
    }
}

@Composable
private fun FloatingPillNavItem(
    tab: BottomNavTab,
    isSelected: Boolean,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val pillColor by animateColorAsState(
        targetValue = if (isSelected) AppPalette.ink else Color.Transparent,
        animationSpec = tween(durationMillis = 200, easing = EaseOutCubic),
        label = "dock_pill_bg"
    )
    val contentTint by animateColorAsState(
        targetValue = if (isSelected) AppPalette.surface else AppPalette.muted,
        animationSpec = tween(durationMillis = 180, easing = EaseOutCubic),
        label = "dock_item_tint"
    )
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "dock_item_scale"
    )

    val pillShape = RoundedCornerShape(AppRadius.pill)

    Row(
        modifier = modifier
            .height(46.dp)
            .scale(pressScale)
            .clip(pillShape)
            .background(pillColor, pillShape)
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
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
            .padding(horizontal = if (isSelected) 16.dp else 13.dp)
            .testTag(tab.testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            Icon(
                imageVector = if (isSelected) tab.activeIcon else tab.inactiveIcon,
                contentDescription = tab.label,
                tint = contentTint,
                modifier = Modifier.size(20.dp)
            )
            if (tab.showLiveDot) {
                Box(
                    modifier = Modifier
                        .offset(x = 3.dp, y = (-2).dp)
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) AppPalette.ink else AppPalette.surface)
                        .padding(1.dp)
                        .clip(CircleShape)
                        .background(AppPalette.signal)
                )
            }
        }

        AnimatedVisibility(
            visible = isSelected,
            enter = fadeIn(tween(150, easing = EaseOutCubic)) +
                expandHorizontally(
                    animationSpec = tween(180, easing = EaseOutCubic),
                    expandFrom = Alignment.Start
                ),
            exit = fadeOut(tween(100)) +
                shrinkHorizontally(
                    animationSpec = tween(140, easing = EaseOutCubic),
                    shrinkTowards = Alignment.Start
                )
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Spacer(modifier = Modifier.width(7.dp))
                Text(
                    text = tab.label,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.sp
                    ),
                    color = AppPalette.surface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
