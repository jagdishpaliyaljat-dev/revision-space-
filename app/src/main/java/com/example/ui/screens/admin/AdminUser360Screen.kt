package com.example.ui.screens.admin

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.data.AdminLog
import com.example.data.Chapter
import com.example.data.CoinTransaction
import com.example.data.ExamCountdown
import com.example.data.ReferralRecord
import com.example.data.StudyLog
import com.example.data.Subject
import com.example.data.SubjectTest
import com.example.data.Topic
import com.example.data.UserProfile
import com.example.data.WithdrawalRequest
import com.example.data.formatDurationSpent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import com.example.ui.theme.AppMotion
import com.example.ui.theme.AppPalette
import com.example.viewmodel.RevisionViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val SuccessGreen = Color(0xFF16A34A)
private val WarningAmber = Color(0xFFD97706)
private val DangerRed = Color(0xFFDC2626)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminUser360Screen(
    viewModel: RevisionViewModel,
    navController: NavController,
    userId: String,
    email: String
) {
    val context = LocalContext.current

    val allUsers by viewModel.adminAllUsers.collectAsState()
    val userProfile = allUsers?.find { it.id == userId }
    val subjects by remember(userId) { viewModel.getAdminSubjects(userId) }.collectAsState(initial = emptyList())
    val chapters by remember(userId) { viewModel.getAdminChapters(userId) }.collectAsState(initial = emptyList())
    val topics by remember(userId) { viewModel.getAdminTopics(userId) }.collectAsState(initial = emptyList())
    val exams by remember(userId) { viewModel.getAdminExams(userId) }.collectAsState(initial = emptyList())
    val tests by remember(userId) { viewModel.getAdminSubjectTests(userId) }.collectAsState(initial = emptyList())
    val studyLogs by remember(userId) { viewModel.getAdminStudyLogs(userId) }.collectAsState(initial = emptyList())
    val coinHistory by remember(userId) { viewModel.getAdminCoinHistory(userId) }.collectAsState(initial = emptyList())
    val referrals by remember(userId) { viewModel.getAdminReferrals(userId) }.collectAsState(initial = emptyList())
    val withdrawals by remember(userId) { viewModel.getAdminWithdrawals(userId) }.collectAsState(initial = emptyList())
    val adminLogs by viewModel.adminLogs.collectAsStateWithLifecycle()

    val userAuditLogs = remember(adminLogs, userId, email) {
        adminLogs.filter {
            it.details.contains(userId, ignoreCase = true) ||
                (email.isNotBlank() && it.details.contains(email, ignoreCase = true))
        }.sortedByDescending { it.timestampMs }
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Overview", "Study", "Analytics", "Wallet", "Audit")

    var showDeleteDialog by remember { mutableStateOf(false) }
    var showBanDialog by remember { mutableStateOf(false) }
    var banReason by remember { mutableStateOf("") }
    var showCoinDialog by remember { mutableStateOf(false) }
    var coinAmountText by remember { mutableStateOf("") }
    var coinDesc by remember { mutableStateOf("") }
    var isAddingCoins by remember { mutableStateOf(true) }

    var showEditDialog by remember { mutableStateOf(false) }
    var editName by remember { mutableStateOf("") }
    var editPhone by remember { mutableStateOf("") }
    var editRole by remember { mutableStateOf("User") }
    var editPremium by remember { mutableStateOf(false) }

    LaunchedEffect(userProfile) {
        if (userProfile != null) {
            editName = userProfile.name
            editPhone = userProfile.phoneNumber
            editRole = userProfile.role
            editPremium = userProfile.isPremium
        }
    }

    if (showDeleteDialog && userProfile != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete User") },
            text = { Text("Permanently delete ${userProfile.email}? This action cannot be undone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteUser(userProfile.id)
                        showDeleteDialog = false
                        navController.popBackStack()
                    }
                ) { Text("Delete", color = DangerRed, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showBanDialog && userProfile != null) {
        AlertDialog(
            onDismissRequest = { showBanDialog = false },
            title = { Text(if (userProfile.isBanned) "Unban User" else "Ban User") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        if (userProfile.isBanned)
                            "Restore access for ${userProfile.email}?"
                        else
                            "Block ${userProfile.email} from signing in."
                    )
                    if (!userProfile.isBanned) {
                        OutlinedTextField(
                            value = banReason,
                            onValueChange = { banReason = it },
                            label = { Text("Reason for ban") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.banUser(userProfile.id, !userProfile.isBanned, banReason)
                        showBanDialog = false
                        banReason = ""
                    }
                ) {
                    Text(
                        if (userProfile.isBanned) "Unban" else "Ban",
                        color = if (userProfile.isBanned) SuccessGreen else DangerRed,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showBanDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showEditDialog && userProfile != null) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Edit User Profile") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editPhone,
                        onValueChange = { editPhone = it },
                        label = { Text("Phone") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editRole,
                        onValueChange = { editRole = it },
                        label = { Text("Role (User / Admin)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = editPremium, onCheckedChange = { editPremium = it })
                        Text("Premium Subscriber")
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.updateUserProfile(
                            userProfile.copy(
                                name = editName.trim(),
                                phoneNumber = editPhone.trim(),
                                role = editRole.trim().ifBlank { "User" },
                                isPremium = editPremium
                            )
                        )
                        showEditDialog = false
                        Toast.makeText(context, "Profile updated", Toast.LENGTH_SHORT).show()
                    }
                ) { Text("Save", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showCoinDialog && userProfile != null) {
        AlertDialog(
            onDismissRequest = { showCoinDialog = false },
            title = { Text(if (isAddingCoins) "Add Coins" else "Deduct Coins") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = coinAmountText,
                        onValueChange = { coinAmountText = it.filter(Char::isDigit) },
                        label = { Text("Amount") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = coinDesc,
                        onValueChange = { coinDesc = it },
                        label = { Text("Reason / Description") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val amt = coinAmountText.toIntOrNull() ?: 0
                        if (amt > 0) {
                            viewModel.adminAwardCoins(
                                userProfile.id,
                                if (isAddingCoins) amt else -amt,
                                coinDesc.ifBlank { if (isAddingCoins) "Admin added coins" else "Admin deducted coins" }
                            )
                            Toast.makeText(
                                context,
                                if (isAddingCoins) "Added $amt coins" else "Deducted $amt coins",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                        showCoinDialog = false
                        coinAmountText = ""
                        coinDesc = ""
                    }
                ) { Text("Confirm", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showCoinDialog = false }) { Text("Cancel") }
            }
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "User Profile",
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Surface(
                                color = AppPalette.Brand.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text(
                                    text = "360°",
                                    color = AppPalette.Brand,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = userProfile?.email ?: email,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = { navController.popBackStack() },
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .size(40.dp)
                            .background(MaterialTheme.colorScheme.surface, CircleShape)
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", modifier = Modifier.size(19.dp))
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showEditDialog = true },
                        enabled = userProfile != null,
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .size(40.dp)
                            .background(MaterialTheme.colorScheme.surface, CircleShape)
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                    ) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit User", modifier = Modifier.size(19.dp))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Hero 360° Identity Card
            item {
                User360HeroCard(
                    userProfile = userProfile,
                    userId = userId,
                    email = email,
                    onCopyId = {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText("User ID", userId))
                        Toast.makeText(context, "User ID copied", Toast.LENGTH_SHORT).show()
                    }
                )
            }

            // 2. Quick Actions Row
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickActionPill(
                        label = "Add Coins",
                        icon = Icons.Rounded.Add,
                        containerColor = AppPalette.Brand,
                        contentColor = Color.White,
                        enabled = userProfile != null,
                        onClick = { isAddingCoins = true; showCoinDialog = true }
                    )
                    QuickActionPill(
                        label = "Deduct",
                        icon = Icons.Rounded.Remove,
                        containerColor = WarningAmber,
                        contentColor = Color.White,
                        enabled = userProfile != null,
                        onClick = { isAddingCoins = false; showCoinDialog = true }
                    )
                    QuickActionPill(
                        label = if (userProfile?.isBanned == true) "Unban" else "Ban",
                        icon = Icons.Rounded.Block,
                        containerColor = if (userProfile?.isBanned == true) SuccessGreen else DangerRed,
                        contentColor = Color.White,
                        enabled = userProfile != null,
                        onClick = { showBanDialog = true }
                    )
                    QuickActionPill(
                        label = "Edit",
                        icon = Icons.Rounded.Edit,
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        outlined = true,
                        enabled = userProfile != null,
                        onClick = { showEditDialog = true }
                    )
                    QuickActionPill(
                        label = "Delete",
                        icon = Icons.Rounded.DeleteOutline,
                        containerColor = DangerRed.copy(alpha = 0.12f),
                        contentColor = DangerRed,
                        enabled = userProfile != null,
                        onClick = { showDeleteDialog = true }
                    )
                }
            }

            // 3. Top 4 KPI Tiles
            item {
                val studyMins = userProfile?.studyTimeMinutes ?: 0
                val hrs = studyMins / 60
                val mins = studyMins % 60
                val timeLabel = if (hrs > 0) "${hrs}h ${mins}m" else "${mins}m"

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        KpiTile(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Rounded.Schedule,
                            tint = Color(0xFF6366F1),
                            label = "Study Time",
                            value = timeLabel,
                            sub = "${studyLogs.size} log days"
                        )
                        KpiTile(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Rounded.LocalFireDepartment,
                            tint = Color(0xFFEA580C),
                            label = "Streak",
                            value = "${userProfile?.currentStreak ?: 0} d",
                            sub = "Best: ${userProfile?.longestStreak ?: 0} d"
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        KpiTile(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Rounded.AccountBalanceWallet,
                            tint = WarningAmber,
                            label = "Coins",
                            value = "${userProfile?.totalCoins ?: 0}",
                            sub = "Withdrawn: ${userProfile?.totalCoinsWithdrawn ?: 0}"
                        )
                        KpiTile(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Rounded.TrendingUp,
                            tint = SuccessGreen,
                            label = "Revisions",
                            value = "${userProfile?.totalRevisions ?: 0}",
                            sub = "${topics.count { it.status.equals("REVISED", true) || it.status.equals("Complete", true) || it.studyCompleted }} / ${topics.size} topics"
                        )
                    }
                }
            }

            // 4. Tab Selector
            item {
                ScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = Color.Transparent,
                    indicator = {},
                    divider = {},
                    edgePadding = 0.dp
                ) {
                    tabs.forEachIndexed { idx, title ->
                        val active = selectedTab == idx
                        Tab(
                            selected = active,
                            onClick = { selectedTab = idx },
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (active) AppPalette.Brand else MaterialTheme.colorScheme.surface)
                                .border(
                                    width = 1.dp,
                                    color = if (active) AppPalette.Brand else MaterialTheme.colorScheme.outlineVariant,
                                    shape = RoundedCornerShape(999.dp)
                                )
                        ) {
                            Text(
                                text = title,
                                color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                                fontSize = 13.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            // 5. Active Tab Content (smooth animated transition between 360° tabs)
            item {
                AnimatedContent(
                    targetState = selectedTab,
                    transitionSpec = { AppMotion.tabContentTransform() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize(),
                    label = "user_360_tab_content"
                ) { tabIndex ->
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        when (tabIndex) {
                            0 -> {
                                OverviewAccountCard(userProfile = userProfile)
                                OverviewDataSummaryCard(
                                    subjects = subjects.size,
                                    chapters = chapters.size,
                                    topics = topics.size,
                                    exams = exams.size,
                                    tests = tests.size,
                                    referrals = referrals.size,
                                    withdrawals = withdrawals.size
                                )
                                OverviewFocusSettingsCard(userProfile = userProfile)
                            }

                            1 -> {
                                StudyProgressOverviewCard(subjects = subjects, chapters = chapters, topics = topics)
                                if (exams.isNotEmpty()) {
                                    StudyExamsCard(exams = exams)
                                }
                                if (subjects.isNotEmpty()) {
                                    StudySubjectsCard(subjects = subjects, chapters = chapters, topics = topics)
                                }
                                if (topics.isNotEmpty()) {
                                    StudyTopicsCard(topics = topics)
                                }
                                if (subjects.isEmpty() && topics.isEmpty() && exams.isEmpty()) {
                                    Empty360Card("No study data synced for this user yet.")
                                }
                            }

                            2 -> {
                                AnalyticsSummaryCard(userProfile = userProfile, studyLogs = studyLogs, tests = tests)
                                if (studyLogs.isNotEmpty()) {
                                    AnalyticsStudyLogsCard(studyLogs = studyLogs.take(14))
                                }
                                if (tests.isNotEmpty()) {
                                    AnalyticsTestsCard(tests = tests)
                                }
                                if (studyLogs.isEmpty() && tests.isEmpty()) {
                                    Empty360Card("No study logs or mock test records found yet.")
                                }
                            }

                            3 -> {
                                WalletSummaryCard(userProfile = userProfile, referrals = referrals, withdrawals = withdrawals)
                                if (withdrawals.isNotEmpty()) {
                                    WalletWithdrawalsCard(withdrawals = withdrawals)
                                }
                                if (referrals.isNotEmpty()) {
                                    WalletReferralsCard(referrals = referrals)
                                }
                                if (coinHistory.isNotEmpty()) {
                                    WalletCoinHistoryCard(history = coinHistory.take(40))
                                }
                                if (withdrawals.isEmpty() && referrals.isEmpty() && coinHistory.isEmpty()) {
                                    Empty360Card("No wallet transactions, referrals, or withdrawal requests yet.")
                                }
                            }

                            4 -> {
                                AuditStatusCard(
                                    userProfile = userProfile,
                                    onBanToggle = { showBanDialog = true }
                                )
                                if (userAuditLogs.isEmpty()) {
                                    Empty360Card("No admin audit logs recorded for this user.")
                                } else {
                                    userAuditLogs.forEach { log ->
                                        AuditLogCard(log = log)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun User360HeroCard(
    userProfile: UserProfile?,
    userId: String,
    email: String,
    onCopyId: () -> Unit
) {
    val isOnline = userProfile != null && (System.currentTimeMillis() - userProfile.lastActiveTimeMs) < 60 * 60 * 1000L && userProfile.lastActiveTimeMs > 0
    val displayName = userProfile?.name?.takeIf { it.isNotBlank() } ?: email.substringBefore("@").ifBlank { "User" }
    val avatarUrl = userProfile?.profilePictureUrl?.ifBlank { userProfile.profileImageUrl }.orEmpty()

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = Color.Transparent
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF1E1248), Color(0xFF4C1D95), Color(0xFF7C3AED))
                    )
                )
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box {
                        if (avatarUrl.isNotBlank()) {
                            AsyncImage(
                                model = avatarUrl,
                                contentDescription = displayName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .border(1.5.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(Color.White.copy(alpha = 0.18f))
                                    .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(20.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = displayName.take(1).uppercase(),
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 26.sp
                                )
                            }
                        }
                        // Online indicator dot
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(if (isOnline) Color(0xFF22C55E) else Color(0xFF94A3B8))
                                .border(2.dp, Color(0xFF2E1065), CircleShape)
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = displayName,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 19.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (userProfile?.isEmailVerified == true) {
                                Icon(Icons.Rounded.Verified, contentDescription = "Verified", tint = Color(0xFF93C5FD), modifier = Modifier.size(16.dp))
                            }
                        }
                        Text(
                            text = userProfile?.email ?: email,
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .padding(top = 4.dp)
                                .clickable(onClick = onCopyId)
                        ) {
                            Text(
                                text = "UID: ${userId.take(18)}${if (userId.length > 18) "…" else ""}",
                                color = Color.White.copy(alpha = 0.65f),
                                fontSize = 11.sp
                            )
                            Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy UID", tint = Color.White.copy(alpha = 0.65f), modifier = Modifier.size(12.dp))
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            Icon(
                                Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = if (isOnline) Color(0xFF86EFAC) else Color.White.copy(alpha = 0.72f),
                                modifier = Modifier.size(12.dp)
                            )
                            val lastActiveMs = userProfile?.lastActiveTimeMs ?: 0L
                            val lastActiveLabel = if (lastActiveMs > 0L) {
                                "Last active: ${formatTs(lastActiveMs)} (${formatRelativeTime(lastActiveMs)})"
                            } else {
                                "Last active: No activity yet"
                            }
                            Text(
                                text = lastActiveLabel,
                                color = if (isOnline) Color(0xFFDCFCE7) else Color.White.copy(alpha = 0.78f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                if (!userProfile?.bio.isNullOrBlank()) {
                    Text(
                        text = userProfile?.bio.orEmpty(),
                        color = Color.White.copy(alpha = 0.82f),
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Badges row
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    HeroBadge(
                        text = if (userProfile?.isBanned == true) "BANNED" else if (isOnline) "ONLINE" else "ACTIVE",
                        bg = if (userProfile?.isBanned == true) DangerRed else if (isOnline) SuccessGreen else Color.White.copy(alpha = 0.16f)
                    )
                    HeroBadge(text = userProfile?.role ?: "User", bg = Color.White.copy(alpha = 0.16f))
                    HeroBadge(
                        text = if (userProfile?.isPremium == true) "PREMIUM" else "FREE",
                        bg = if (userProfile?.isPremium == true) Color(0xFFF59E0B) else Color.White.copy(alpha = 0.16f)
                    )
                    if (userProfile != null && userProfile.airRank > 0) {
                        HeroBadge(text = "AIR #${userProfile.airRank}", bg = Color.White.copy(alpha = 0.16f))
                    }
                    if (userProfile != null && userProfile.league.isNotBlank() && userProfile.league != "None") {
                        HeroBadge(text = userProfile.league, bg = Color.White.copy(alpha = 0.16f))
                    }
                    HeroBadge(
                        text = "Score: ${userProfile?.getOverallPerformanceScore() ?: 0}",
                        bg = Color.White.copy(alpha = 0.22f)
                    )
                }

                if (userProfile?.isBanned == true && userProfile.banReason.isNotBlank()) {
                    Surface(
                        color = DangerRed.copy(alpha = 0.24f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = "Ban reason: ${userProfile.banReason}",
                            color = Color.White,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroBadge(text: String, bg: Color) {
    Surface(color = bg, shape = RoundedCornerShape(999.dp)) {
        Text(
            text = text,
            color = Color.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.4.sp,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun QuickActionPill(
    label: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    outlined: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        color = if (enabled) containerColor else containerColor.copy(alpha = 0.5f),
        border = if (outlined) BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant) else null
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(16.dp))
            Text(label, color = contentColor, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun KpiTile(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    tint: Color,
    label: String,
    value: String,
    sub: String
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(tint.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
                }
                Text(label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Medium)
            }
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface)
            Text(sub, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    icon: ImageVector,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(icon, contentDescription = null, tint = AppPalette.Brand, modifier = Modifier.size(18.dp))
                Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface)
            }
            content()
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String, valueColor: Color = MaterialTheme.colorScheme.onSurface) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.width(12.dp))
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = valueColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun OverviewAccountCard(userProfile: UserProfile?) {
    SectionCard(title = "Account & Verification", icon = Icons.Rounded.Security) {
        InfoRow("Joined", formatTs(userProfile?.createdAtMs ?: 0L))
        val lastActiveMs = userProfile?.lastActiveTimeMs ?: 0L
        InfoRow(
            "Last Active",
            if (lastActiveMs > 0L) "${formatTs(lastActiveMs)} (${formatRelativeTime(lastActiveMs)})" else "No activity yet",
            if (lastActiveMs > 0L && (System.currentTimeMillis() - lastActiveMs) < 60 * 60 * 1000L) SuccessGreen else MaterialTheme.colorScheme.onSurface
        )
        InfoRow("Phone", userProfile?.phoneNumber?.takeIf { it.isNotBlank() } ?: "Not provided")
        InfoRow(
            "Email Verified",
            if (userProfile?.isEmailVerified == true) "Verified" else "No",
            if (userProfile?.isEmailVerified == true) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant
        )
        InfoRow(
            "Mobile Verified",
            if (userProfile?.isMobileVerified == true) "Verified" else "No",
            if (userProfile?.isMobileVerified == true) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant
        )
        InfoRow("Referral Code", userProfile?.referralCode?.takeIf { it.isNotBlank() } ?: "—")
        InfoRow("Referred By", userProfile?.referredBy?.takeIf { it.isNotBlank() } ?: "—")
        InfoRow(
            "FCM Push Token",
            if (!userProfile?.fcmToken.isNullOrBlank()) "Registered" else "Not registered",
            if (!userProfile?.fcmToken.isNullOrBlank()) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant
        )
        InfoRow("Badge / League", "${userProfile?.badge ?: "Unranked"} • ${userProfile?.league ?: "None"}")
    }
}

@Composable
private fun OverviewDataSummaryCard(
    subjects: Int,
    chapters: Int,
    topics: Int,
    exams: Int,
    tests: Int,
    referrals: Int,
    withdrawals: Int
) {
    SectionCard(title = "360° Data Footprint", icon = Icons.Rounded.AutoAwesome) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MiniStat(Modifier.weight(1f), "Subjects", "$subjects")
            MiniStat(Modifier.weight(1f), "Chapters", "$chapters")
            MiniStat(Modifier.weight(1f), "Topics", "$topics")
            MiniStat(Modifier.weight(1f), "Exams", "$exams")
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MiniStat(Modifier.weight(1f), "Tests", "$tests")
            MiniStat(Modifier.weight(1f), "Referrals", "$referrals")
            MiniStat(Modifier.weight(1f), "Payouts", "$withdrawals")
        }
    }
}

@Composable
private fun MiniStat(modifier: Modifier, label: String, value: String) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
            Text(label, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}

@Composable
private fun OverviewFocusSettingsCard(userProfile: UserProfile?) {
    val fs = userProfile?.focusSettings
    SectionCard(title = "Study & Focus Config", icon = Icons.Rounded.Schedule) {
        InfoRow("Daily Goal", "${fs?.dailyFocusGoalMins ?: 120} min")
        InfoRow("Active Mode", fs?.selectedStudyMode ?: "Study Mode")
        InfoRow("Focus / Short / Long", "${fs?.focusDuration ?: 25} / ${fs?.shortBreakDuration ?: 5} / ${fs?.longBreakDuration ?: 15} min")
        InfoRow("SRS Pattern", (userProfile?.revisionPattern ?: listOf(1, 3, 7, 14, 30)).joinToString(" - ") + " d")
    }
}

@Composable
private fun StudyProgressOverviewCard(
    subjects: List<Subject>,
    chapters: List<Chapter>,
    topics: List<Topic>
) {
    val completed = topics.count { it.status.equals("REVISED", true) || it.status.equals("Complete", true) || it.studyCompleted }
    val progress = if (topics.isNotEmpty()) completed.toFloat() / topics.size else 0f

    SectionCard(title = "Syllabus", icon = Icons.Rounded.MenuBook) {
        InfoRow("Overall Topic Completion", "${(progress * 100).toInt()}% ($completed / ${topics.size})")
        LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(999.dp)),
            color = AppPalette.Brand,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
        InfoRow("Subjects / Chapters", "${subjects.size} subjects • ${chapters.size} chapters")
    }
}

@Composable
private fun StudyExamsCard(exams: List<ExamCountdown>) {
    SectionCard(title = "Exams (${exams.size})", icon = Icons.Rounded.Event) {
        exams.forEach { exam ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(exam.name, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                    val dateStr = exam.examDateMs?.takeIf { it > 0 }?.let { formatDateOnly(it) } ?: "No date"
                    Text(
                        listOfNotNull(dateStr, exam.category.takeIf { it.isNotBlank() }, exam.targetRank.takeIf { it.isNotBlank() }).joinToString(" • "),
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    "${exam.progress.toInt().coerceIn(0, 100)}%",
                    fontWeight = FontWeight.Bold,
                    color = AppPalette.Brand,
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
private fun StudySubjectsCard(subjects: List<Subject>, chapters: List<Chapter>, topics: List<Topic>) {
    SectionCard(title = "Subjects (${subjects.size})", icon = Icons.Rounded.Folder) {
        subjects.forEach { sub ->
            val subChaps = chapters.count { it.subjectId == sub.id }
            val subTopics = topics.filter { it.subjectId == sub.id }
            val done = subTopics.count { it.status.equals("REVISED", true) || it.status.equals("Complete", true) || it.studyCompleted }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Folder, contentDescription = null, tint = AppPalette.Brand, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(sub.name, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                    Text("$subChaps chapters • $done/${subTopics.size} topics done", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (sub.isArchived) {
                    Text("Archived", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun StudyTopicsCard(topics: List<Topic>) {
    SectionCard(title = "Topics (${topics.size})", icon = Icons.Rounded.Style) {
        topics.take(30).forEach { topic ->
            val done = topic.status.equals("REVISED", true) || topic.status.equals("Complete", true) || topic.studyCompleted
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = null,
                    tint = if (done) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(topic.name, fontWeight = FontWeight.Medium, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("Rev: ${topic.revisionCount} • Mastery: ${topic.masteryScore}% • ${topic.difficulty}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        if (topics.size > 30) {
            Text("+ ${topics.size - 30} more topics", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun AnalyticsSummaryCard(userProfile: UserProfile?, studyLogs: List<StudyLog>, tests: List<SubjectTest>) {
    val totalStudyMs = studyLogs.sumOf { it.studyTimeMs + it.revisionTimeMs }
    val totalSessions = studyLogs.sumOf { it.focusSessions + it.sessionCount }
    val totalDistractions = studyLogs.sumOf { it.totalDistractions }
    SectionCard(title = "Performance Overview", icon = Icons.Rounded.TrendingUp) {
        InfoRow("Logged Study + Revision", formatDurationSpent(totalStudyMs))
        InfoRow("Total Focus Sessions", "$totalSessions")
        InfoRow("Total Distractions", "$totalDistractions")
        InfoRow("Tests Attempted", "${userProfile?.totalTestsAttempted ?: tests.size} (synced: ${tests.size})")
        InfoRow("Average Accuracy", String.format(Locale.getDefault(), "%.1f%%", userProfile?.averageAccuracy ?: 0f))
        InfoRow("Performance Score", "${userProfile?.getOverallPerformanceScore() ?: 0}")
    }
}

@Composable
private fun AnalyticsStudyLogsCard(studyLogs: List<StudyLog>) {
    val maxMs = (studyLogs.maxOfOrNull { it.studyTimeMs + it.revisionTimeMs } ?: 1L).coerceAtLeast(1L)
    SectionCard(title = "Recent Study Logs (${studyLogs.size})", icon = Icons.Rounded.Schedule) {
        // Simple horizontal bars
        studyLogs.forEach { log ->
            val totalMs = log.studyTimeMs + log.revisionTimeMs
            val fraction = (totalMs.toFloat() / maxMs.toFloat()).coerceIn(0.03f, 1f)
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(log.dateString.ifBlank { "Unknown" }, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    Text("${formatDurationSpent(totalMs)} • ${log.focusSessions} sessions", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(999.dp))
                            .background(AppPalette.Brand)
                    )
                }
            }
        }
    }
}

@Composable
private fun AnalyticsTestsCard(tests: List<SubjectTest>) {
    SectionCard(title = "Subject Tests (${tests.size})", icon = Icons.Rounded.EmojiEvents) {
        tests.take(25).forEach { test ->
            val pct = if (test.totalMarks > 0f) ((test.marksObtained / test.totalMarks) * 100f).toInt() else 0
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(test.testName.ifBlank { "Mock Test" }, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Text(
                        listOfNotNull(if (test.dateMs > 0) formatDateOnly(test.dateMs) else null, test.remarks.takeIf { it.isNotBlank() }).joinToString(" • "),
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    "${test.marksObtained.toInt()}/${test.totalMarks.toInt()} ($pct%)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = if (pct >= 70) SuccessGreen else if (pct >= 40) WarningAmber else DangerRed
                )
            }
        }
    }
}

@Composable
private fun WalletSummaryCard(
    userProfile: UserProfile?,
    referrals: List<ReferralRecord>,
    withdrawals: List<WithdrawalRequest>
) {
    SectionCard(title = "Economy & Referrals", icon = Icons.Rounded.AccountBalanceWallet) {
        InfoRow("Coin Balance", "${userProfile?.totalCoins ?: 0}")
        InfoRow("Total Withdrawn", "${userProfile?.totalCoinsWithdrawn ?: 0}")
        InfoRow("Referral Code", userProfile?.referralCode?.takeIf { it.isNotBlank() } ?: "—")
        InfoRow("Referral Count", "${userProfile?.referralCount ?: referrals.size} (synced: ${referrals.size})")
        InfoRow("Referral Coins Earned", "${userProfile?.referralCoinsEarned ?: 0}")
        InfoRow("Pending Withdrawals", "${withdrawals.count { it.status.equals("PENDING", true) }}")
    }
}

@Composable
private fun WalletWithdrawalsCard(withdrawals: List<WithdrawalRequest>) {
    SectionCard(title = "Withdrawal Requests (${withdrawals.size})", icon = Icons.Rounded.AccountBalanceWallet) {
        withdrawals.forEach { req ->
            val statusColor = when (req.status.uppercase(Locale.getDefault())) {
                "APPROVED" -> SuccessGreen
                "REJECTED" -> DangerRed
                else -> WarningAmber
            }
            Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("₹${req.amountInInr} (${req.coinsDeducted} coins)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Surface(color = statusColor.copy(alpha = 0.14f), shape = RoundedCornerShape(6.dp)) {
                        Text(req.status, color = statusColor, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                    }
                }
                Text(
                    "${req.method}: ${req.upiId.ifBlank { req.bankAccountNumber }} • ${formatTs(req.createdAtMs)}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (req.rejectReason.isNotBlank()) {
                    Text("Reason: ${req.rejectReason}", fontSize = 11.sp, color = DangerRed)
                }
                HorizontalDivider(modifier = Modifier.padding(top = 8.dp))
            }
        }
    }
}

@Composable
private fun WalletReferralsCard(referrals: List<ReferralRecord>) {
    SectionCard(title = "Referrals (${referrals.size})", icon = Icons.Rounded.GroupAdd) {
        referrals.forEach { ref ->
            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(ref.referredName.ifBlank { ref.referredEmail.ifBlank { "Referred user" } }, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Text("${ref.referredEmail} • ${formatDateOnly(ref.createdAtMs)}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(
                    if (ref.rewardCredited) "Rewarded" else ref.status,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (ref.rewardCredited) SuccessGreen else WarningAmber
                )
            }
        }
    }
}

@Composable
private fun WalletCoinHistoryCard(history: List<CoinTransaction>) {
    SectionCard(title = "Coin Transactions (${history.size})", icon = Icons.Rounded.History) {
        history.forEach { tx ->
            val earned = tx.amount >= 0 && !tx.type.equals("SPENT", true)
            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(tx.description.ifBlank { tx.type }, fontSize = 13.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(formatTs(tx.timestampMs), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(
                    text = "${if (earned) "+" else ""}${tx.amount}",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                    color = if (earned) SuccessGreen else DangerRed
                )
            }
        }
    }
}

@Composable
private fun AuditStatusCard(userProfile: UserProfile?, onBanToggle: () -> Unit) {
    SectionCard(title = "Account Moderation", icon = Icons.Rounded.NotificationsActive) {
        InfoRow(
            "Account Status",
            if (userProfile?.isBanned == true) "BANNED" else "ACTIVE",
            if (userProfile?.isBanned == true) DangerRed else SuccessGreen
        )
        if (userProfile?.isBanned == true && userProfile.banReason.isNotBlank()) {
            InfoRow("Ban Reason", userProfile.banReason, DangerRed)
        }
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedButton(
            onClick = onBanToggle,
            enabled = userProfile != null,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, if (userProfile?.isBanned == true) SuccessGreen else DangerRed)
        ) {
            Text(
                if (userProfile?.isBanned == true) "Unban This User" else "Ban This User",
                color = if (userProfile?.isBanned == true) SuccessGreen else DangerRed,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun AuditLogCard(log: AdminLog) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(log.action, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = AppPalette.Brand)
                Text(formatTs(log.timestampMs), fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(log.details, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
            if (log.adminEmail.isNotBlank()) {
                Text("By: ${log.adminEmail}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun Empty360Card(message: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Text(
            text = message,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 13.sp,
            modifier = Modifier.padding(20.dp)
        )
    }
}

private fun formatTs(ms: Long): String {
    if (ms <= 0L) return "N/A"
    return SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(ms))
}

private fun formatRelativeTime(ms: Long): String {
    if (ms <= 0L) return "Never"
    val diffMs = (System.currentTimeMillis() - ms).coerceAtLeast(0L)
    val minutes = diffMs / 60_000L
    val hours = minutes / 60L
    val days = hours / 24L
    return when {
        minutes < 1L -> "Just now"
        minutes < 60L -> "${minutes}m ago"
        hours < 24L -> "${hours}h ago"
        days < 30L -> "${days}d ago"
        else -> "${days / 30L}mo ago"
    }
}

private fun formatDateOnly(ms: Long): String {
    if (ms <= 0L) return "N/A"
    return SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(ms))
}
