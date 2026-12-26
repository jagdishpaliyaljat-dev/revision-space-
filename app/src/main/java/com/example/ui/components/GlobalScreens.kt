package com.example.ui.components
import com.example.ui.*

import com.example.ui.screens.auth.*
import com.example.ui.screens.home.*
import com.example.ui.screens.revision.*
import com.example.ui.screens.subject.*
import com.example.ui.screens.profile.*
import com.example.ui.screens.rewards.*
import com.example.ui.screens.settings.*
import com.example.ui.screens.admin.*
import com.example.ui.components.*
import com.example.ui.utils.*

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Update
import androidx.compose.material.icons.filled.School

@Composable
fun MaintenanceScreen(message: String = "App is currently under maintenance. Please try again later.") {
    Surface(modifier = Modifier.fillMaxSize(), color = com.example.ui.theme.AppPalette.canvas) {
        Box(modifier = Modifier.fillMaxSize()) {
            com.example.ui.theme.ConcentricAura(modifier = Modifier.fillMaxSize())
            Column(
                modifier = Modifier.fillMaxSize().padding(com.example.ui.theme.AppSpacing.screenHorizontal),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                com.example.ui.theme.AppIconBadge(
                    icon = Icons.Default.Build,
                    tint = com.example.ui.theme.AppPalette.warning,
                    backgroundColor = com.example.ui.theme.AppPalette.warningSoft,
                    size = 72.dp,
                    iconSize = 32.dp,
                    cornerRadius = 22.dp
                )
                Spacer(modifier = Modifier.height(24.dp))
                Text("We'll be right back", style = MaterialTheme.typography.displaySmall, color = com.example.ui.theme.AppPalette.ink)
                Spacer(modifier = Modifier.height(12.dp))
                Text(message, style = MaterialTheme.typography.bodyLarge, color = com.example.ui.theme.AppPalette.muted, textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
fun ForceUpdateScreen() {
    Surface(modifier = Modifier.fillMaxSize(), color = com.example.ui.theme.AppPalette.canvas) {
        Box(modifier = Modifier.fillMaxSize()) {
            com.example.ui.theme.ConcentricAura(modifier = Modifier.fillMaxSize())
            Column(
                modifier = Modifier.fillMaxSize().padding(com.example.ui.theme.AppSpacing.screenHorizontal),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                com.example.ui.theme.AppIconBadge(
                    icon = Icons.Default.Update,
                    tint = com.example.ui.theme.AppPalette.accent,
                    backgroundColor = com.example.ui.theme.AppPalette.accentSoft,
                    size = 72.dp,
                    iconSize = 32.dp,
                    cornerRadius = 22.dp
                )
                Spacer(modifier = Modifier.height(24.dp))
                Text("Update Required", style = MaterialTheme.typography.displaySmall, color = com.example.ui.theme.AppPalette.ink)
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    "Your app version is no longer supported. Please update to the latest version to continue using SmartRevise.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = com.example.ui.theme.AppPalette.muted,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun EmptyStateView(
    title: String,
    message: String,
    buttonText: String? = null,
    onButtonClick: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(com.example.ui.theme.AppSpacing.screenHorizontal),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(92.dp)
                .clip(CircleShape)
                .background(com.example.ui.theme.AppPalette.canvasAlt),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.School,
                contentDescription = null,
                modifier = Modifier.size(40.dp),
                tint = com.example.ui.theme.AppPalette.inkSoft
            )
        }

        Spacer(modifier = Modifier.height(22.dp))
        Text(
            title,
            style = MaterialTheme.typography.headlineMedium,
            color = com.example.ui.theme.AppPalette.ink,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            message,
            style = MaterialTheme.typography.bodyMedium,
            color = com.example.ui.theme.AppPalette.muted,
            textAlign = TextAlign.Center
        )

        if (buttonText != null && onButtonClick != null) {
            Spacer(modifier = Modifier.height(22.dp))
            Button(
                onClick = onButtonClick,
                shape = RoundedCornerShape(com.example.ui.theme.AppRadius.button),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = com.example.ui.theme.AppPalette.ink,
                    contentColor = com.example.ui.theme.AppPalette.surface
                ),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
            ) {
                Text(buttonText, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
