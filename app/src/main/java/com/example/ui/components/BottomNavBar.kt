package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AppPalette

val DashPurplePrimaryShared = AppPalette.Brand
val DashTextGrayShared = AppPalette.InkSecondary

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
 * Adaptive Minimal Glass Dock bottom navigation bar.
 *
 * - Frosted white capsule in Light mode, deep obsidian glass in Dark mode.
 * - Five equal-width slots so inactive icons never shift horizontally on tap.
 * - Single spring-gliding active pill with a subtle bottom micro-bar signature.
 * - Tactile press-down bounce, Role.Tab accessibility semantics, and an optional
 *   live indicator dot on Focus while a study timer is running.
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
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

    val dockSurface = if (isDark) {
        AppPalette.DarkSurface.copy(alpha = 0.95f)
    } else {
        Color.White.copy(alpha = 0.95f)
    }
    val dockBorder = if (isDark) {
        Color.White.copy(alpha = 0.09f)
    } else {
        AppPalette.Border.copy(alpha = 0.90f)
    }
    val dockShadowAmbient = if (isDark) {
        Color.Black.copy(alpha = 0.45f)
    } else {
        Color(0xFF1E1B4B).copy(alpha = 0.10f)
    }
    val dockShadowSpot = if (isDark) {
        AppPalette.Brand.copy(alpha = 0.24f)
    } else {
        Color(0xFF1E1B4B).copy(alpha = 0.12f)
    }
    val activePillBg = if (isDark) {
        AppPalette.Brand.copy(alpha = 0.24f)
    } else {
        AppPalette.BrandSoft.copy(alpha = 0.88f)
    }
    val activePillBorder = if (isDark) {
        AppPalette.BrandLight.copy(alpha = 0.28f)
    } else {
        AppPalette.Brand.copy(alpha = 0.14f)
    }
    val activeTint = if (isDark) Color(0xFFD8B4FE) else AppPalette.Brand
    val inactiveTint = if (isDark) {
        AppPalette.DarkInkSecondary.copy(alpha = 0.68f)
    } else {
        AppPalette.InkMuted.copy(alpha = 0.78f)
    }
    val indicatorBarColor = if (isDark) Color(0xFFD8B4FE) else AppPalette.Brand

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

    val hasSelection = selectedBottomNav in tabs.indices
    var lastValidIndex by remember {
        mutableIntStateOf(if (hasSelection) selectedBottomNav else 0)
    }
    LaunchedEffect(selectedBottomNav) {
        if (selectedBottomNav in tabs.indices) {
            lastValidIndex = selectedBottomNav
        }
    }
    val targetIndex = if (hasSelection) selectedBottomNav else lastValidIndex

    val indicatorAlpha by animateFloatAsState(
        targetValue = if (hasSelection) 1f else 0f,
        animationSpec = tween(durationMillis = 160, easing = EaseOutCubic),
        label = "nav_indicator_alpha"
    )

    val barShape = RoundedCornerShape(32.dp)
    val pillShape = RoundedCornerShape(26.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .shadow(
                    elevation = 12.dp,
                    shape = barShape,
                    clip = false,
                    ambientColor = dockShadowAmbient,
                    spotColor = dockShadowSpot
                )
                .clip(barShape)
                .background(dockSurface, barShape)
                .border(1.dp, dockBorder, barShape)
                .padding(horizontal = 6.dp, vertical = 6.dp)
        ) {
            val slotWidth = maxWidth / tabs.size
            val indicatorOffsetX by animateDpAsState(
                targetValue = slotWidth * targetIndex,
                animationSpec = spring(
                    dampingRatio = 0.78f,
                    stiffness = Spring.StiffnessMediumLow
                ),
                label = "nav_indicator_offset"
            )

            // Single continuous gliding active capsule + bottom micro-bar
            Box(
                modifier = Modifier
                    .offset(x = indicatorOffsetX)
                    .width(slotWidth)
                    .fillMaxHeight()
                    .padding(horizontal = 2.dp)
                    .alpha(indicatorAlpha)
                    .clip(pillShape)
                    .background(activePillBg, pillShape)
                    .border(0.8.dp, activePillBorder, pillShape),
                contentAlignment = Alignment.BottomCenter
            ) {
                Box(
                    modifier = Modifier
                        .padding(bottom = 3.dp)
                        .width(14.dp)
                        .height(2.5.dp)
                        .clip(CircleShape)
                        .background(indicatorBarColor)
                )
            }

            // Equal-width interactive tab slots (zero sideways layout shift)
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .selectableGroup(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { tab ->
                    MinimalGlassNavItem(
                        tab = tab,
                        isSelected = selectedBottomNav == tab.index,
                        activeTint = activeTint,
                        inactiveTint = inactiveTint,
                        dockSurfaceOpaque = if (isDark) AppPalette.DarkSurface else Color.White,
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
private fun MinimalGlassNavItem(
    tab: BottomNavTab,
    isSelected: Boolean,
    activeTint: Color,
    inactiveTint: Color,
    dockSurfaceOpaque: Color,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val iconTint by animateColorAsState(
        targetValue = if (isSelected) activeTint else inactiveTint,
        animationSpec = tween(durationMillis = 180, easing = EaseOutCubic),
        label = "nav_item_tint"
    )
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.90f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "nav_item_press_scale"
    )
    val iconSize by animateDpAsState(
        targetValue = if (isSelected) 20.dp else 22.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "nav_item_icon_size"
    )

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(26.dp))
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
            .scale(pressScale)
            .padding(bottom = if (isSelected) 4.dp else 0.dp)
            .testTag(tab.testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            Icon(
                imageVector = if (isSelected) tab.activeIcon else tab.inactiveIcon,
                contentDescription = tab.label,
                tint = iconTint,
                modifier = Modifier.size(iconSize)
            )
            if (tab.showLiveDot) {
                Box(
                    modifier = Modifier
                        .offset(x = 3.dp, y = (-2).dp)
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(dockSurfaceOpaque)
                        .padding(1.2.dp)
                        .clip(CircleShape)
                        .background(AppPalette.Success)
                )
            }
        }

        AnimatedVisibility(
            visible = isSelected,
            enter = fadeIn(tween(150, easing = EaseOutCubic)) +
                expandVertically(
                    animationSpec = tween(160, easing = EaseOutCubic),
                    expandFrom = Alignment.Top
                ),
            exit = fadeOut(tween(100)) +
                shrinkVertically(
                    animationSpec = tween(120),
                    shrinkTowards = Alignment.Top
                )
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(modifier = Modifier.height(1.dp))
                Text(
                    text = tab.label,
                    color = activeTint,
                    fontSize = 10.sp,
                    lineHeight = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.1.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
