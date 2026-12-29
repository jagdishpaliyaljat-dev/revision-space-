package com.example.ui.screens.profile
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
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

data class FaqItem(val question: String, val answer: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpAndSupportScreen(navController: NavController) {
    val context = LocalContext.current
    val faqs = listOf(
        FaqItem("How do I sign in or use SmartRevise offline?", "Tap 'Sign in with Google' for cloud backup or choose 'Continue as Guest' to keep all study data 100% offline on your device. No password is required."),
        FaqItem("How do I import my syllabus for multiple exams?", "Go to Syllabus or Settings → Syllabus file format to see CSV/JSON examples. You can tag shared topics across multiple exams and track Not Started, Studied, and Mastered stages."),
        FaqItem("How do I back up and restore my data?", "Open Settings → Backup & Restore to save a portable JSON backup of your subjects, topics, revision history, tests, and settings."),
        FaqItem("How do I earn coins and build streaks?", "Complete daily focus sessions, scheduled revisions, and study goals consistently on consecutive days."),
        FaqItem("How do I change my profile picture?", "Go to Profile, tap your profile photo or the camera icon, and select a new photo."),
        FaqItem("How do I delete my account or data?", "Use Settings → Delete All Data for instant local cleanup, or tap 'Delete Account & Data' below to permanently delete your Google/Firebase cloud account.")
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {Column {
                        Text(
                            "Help & Support",
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            letterSpacing = (-0.4).sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            "We are here to help",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }},
                navigationIcon = {
                    IconButton(
                        onClick = { navController.popBackStack() },
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .size(40.dp)
                            .background(MaterialTheme.colorScheme.surface, CircleShape)
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(19.dp))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { LegalLinks.sendSupportEmail(context) },
                containerColor = Color(0xFF0E5A46),
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Email, contentDescription = "Contact Support")
            }
        }
    ) { padding ->
        LazyColumn(contentPadding = padding, modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Text("Frequently Asked Questions", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.height(16.dp))
            }
            items(faqs) { faq ->
                var expanded by remember { mutableStateOf(false) }
                Card(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).clickable { expanded = !expanded },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text(faq.question, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, modifier = Modifier.weight(1f))
                            Icon(if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown, contentDescription = "Toggle")
                        }
                        AnimatedVisibility(visible = expanded) {
                            Text(faq.answer, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp, modifier = Modifier.padding(top = 8.dp))
                        }
                    }
                }
            }
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text("Legal & Policies", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.height(12.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column {
                        SupportLinkRow("Privacy Policy", "How we handle and protect your data") {
                            LegalLinks.openUrl(context, LegalLinks.PRIVACY_POLICY_URL)
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        SupportLinkRow("Terms & Conditions", "Terms for using SmartRevise") {
                            LegalLinks.openUrl(context, LegalLinks.TERMS_URL)
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        SupportLinkRow("Delete Account & Data", "Permanent account and cloud data removal") {
                            LegalLinks.openUrl(context, LegalLinks.DELETE_ACCOUNT_URL)
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        SupportLinkRow("Online Support Center", LegalLinks.SUPPORT_EMAIL) {
                            LegalLinks.openUrl(context, LegalLinks.SUPPORT_URL)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(92.dp))
            }
        }
    }
}

@Composable
private fun SupportLinkRow(title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
    }
}
