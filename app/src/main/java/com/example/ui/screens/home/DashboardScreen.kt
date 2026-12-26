package com.example.ui.screens.home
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius

import android.content.Context
import android.widget.Toast
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.ExamCountdown
import com.example.data.TopicWithSubjectAndChapter
import com.example.viewmodel.RevisionViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import com.airbnb.lottie.compose.*

val DashPurplePrimary = com.example.ui.theme.AppPalette.accent
val DashPurpleLight: Color
    @Composable get() = com.example.ui.theme.AppPalette.accentSoft
val DashBackground: Color
    @Composable get() = com.example.ui.theme.AppPalette.canvas
val DashTextDark: Color
    @Composable get() = com.example.ui.theme.AppPalette.ink
val DashTextGray: Color
    @Composable get() = com.example.ui.theme.AppPalette.muted

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: RevisionViewModel,
    onNavigateToSubjects: () -> Unit,
    onNavigateToToday: () -> Unit,
    onNavigateToAnalytics: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToTopic: (String) -> Unit,
    onNavigateToTimer: () -> Unit,
    onNavigateToSyllabus: () -> Unit,
    onNavigateToCalendar: () -> Unit,
    onNavigateToTodoList: () -> Unit,
    onNavigateToWallet: () -> Unit,
    onNavigateToStreak: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    
    onLogout: () -> Unit,
    onNavigateToLanguage: () -> Unit = {},
    onNavigateToHelpAndSupport: () -> Unit = {}
) {
    val allExams by viewModel.allExams.collectAsStateWithLifecycle()
    val allTopics by viewModel.allTopics.collectAsStateWithLifecycle(emptyList())
    val allSubjects by viewModel.allSubjects.collectAsStateWithLifecycle(emptyList())
    val allTopicsWithDetails by viewModel.allTopicsWithDetails.collectAsStateWithLifecycle()
    val metrics by viewModel.dashboardMetrics.collectAsStateWithLifecycle()
    val userProfile by viewModel.currentUserProfile.collectAsStateWithLifecycle()
    val analyticsMetrics by viewModel.analyticsMetrics.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    var showAddExamDialog by remember { mutableStateOf(false) }
    var examToEdit by remember { mutableStateOf<ExamCountdown?>(null) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showCongratsGoalDialog by remember { mutableStateOf(false) }
    val unreadNotificationsCount by viewModel.unreadNotificationsCount.collectAsStateWithLifecycle(initialValue = 0)
    var subjectSortOption by remember { mutableStateOf("Highest Progress") }
    var sortExpanded by remember { mutableStateOf(false) }
    
    val infiniteTransition = rememberInfiniteTransition(label = "DashboardPulse")
    val circlePulseScale by infiniteTransition.animateFloat(
        initialValue = 0.97f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "circlePulse"
    )
    val cardPulseScale by infiniteTransition.animateFloat(
        initialValue = 0.985f,
        targetValue = 1.015f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cardPulse"
    )

    // Identify closest exam dynamically
    val now = remember { System.currentTimeMillis() }
    val sortedExams = remember(allExams) {
        allExams.filter { (it.examDateMs ?: Long.MAX_VALUE) >= now }.sortedBy { it.examDateMs ?: Long.MAX_VALUE } +
        allExams.filter { (it.examDateMs ?: Long.MAX_VALUE) < now }.sortedByDescending { it.examDateMs ?: Long.MAX_VALUE }
    }
    val nearestExam = sortedExams.firstOrNull()

    val subjectNearestExamMap = remember(allExams, allTopicsWithDetails) {
        val map = mutableMapOf<String, Long>()
        allTopicsWithDetails.forEach { topic ->
            if (topic.examIds.isNotEmpty()) {
                val dates = topic.examIds.mapNotNull { examId ->
                    allExams.find { it.id == examId }?.examDateMs
                }.filter { it >= now }
                if (dates.isNotEmpty()) {
                    val minDate = dates.minOrNull() ?: Long.MAX_VALUE
                    val current = map[topic.subjectName] ?: Long.MAX_VALUE
                    if (minDate < current) {
                        map[topic.subjectName] = minDate
                    }
                }
            }
        }
        map
    }

    val sortedSubjectProgress = remember(analyticsMetrics.subjectProgress, subjectSortOption, subjectNearestExamMap) {
        if (subjectSortOption == "Upcoming Deadline") {
            analyticsMetrics.subjectProgress.sortedBy { prog ->
                subjectNearestExamMap[prog.name] ?: Long.MAX_VALUE
            }
        } else {
            analyticsMetrics.subjectProgress.sortedByDescending { it.completionPercentage }
        }
    }

    if (showAddExamDialog || examToEdit != null) {
        val isEdit = examToEdit != null
        AddExamDialog(
            initialName = examToEdit?.name ?: "",
            initialHours = examToEdit?.targetStudyHours?.toString() ?: "",
            initialDateMs = examToEdit?.examDateMs,
            onDismiss = {
                showAddExamDialog = false
                examToEdit = null
            },
            onSave = { name, dateMs, hours ->
                if (isEdit) {
                    examToEdit?.copy(name = name, examDateMs = dateMs, targetStudyHours = hours)?.let { updated ->
                        viewModel.updateExam(updated)
                    }
                } else {
                    viewModel.insertExam(name, dateMs, hours)
                }
                showAddExamDialog = false
                examToEdit = null
                Toast.makeText(context, "Exam saved successfully!", Toast.LENGTH_SHORT).show()
            }
        )
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Logout") },
            text = { Text("Are you sure you want to logout?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        viewModel.logout(context) {
                            onLogout()
                        }
                    },
                    modifier = Modifier.testTag("confirm_logout_button")
                ) {
                    Text("Logout", color = com.example.ui.theme.AppPalette.danger)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showLogoutDialog = false },
                    modifier = Modifier.testTag("cancel_logout_button")
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            AppDrawerContent(
                viewModel = viewModel,
                currentRoute = "DashboardRoute",
                closeDrawer = { scope.launch { drawerState.close() } },
                onNavigate = { destination ->
                    when (destination) {
                        DrawerDestination.Home -> Unit
                        DrawerDestination.Subjects -> onNavigateToSubjects()
                        DrawerDestination.Syllabus -> onNavigateToSyllabus()
                        DrawerDestination.Focus -> onNavigateToTimer()
                        DrawerDestination.Tasks -> onNavigateToTodoList()
                        DrawerDestination.Analytics -> onNavigateToAnalytics()
                        DrawerDestination.Profile -> onNavigateToProfile()
                        DrawerDestination.Coins -> onNavigateToWallet()
                        DrawerDestination.Streak -> onNavigateToStreak()
                        DrawerDestination.Settings -> onNavigateToSettings()
                        DrawerDestination.Language -> onNavigateToLanguage()
                        DrawerDestination.Help -> onNavigateToHelpAndSupport()
                    }
                },
                onLogoutClick = { showLogoutDialog = true }
            )
        }
    ) {
        Scaffold(
            containerColor = DashBackground,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = com.example.ui.theme.AppPalette.canvas,
                        scrolledContainerColor = com.example.ui.theme.AppPalette.canvas
                    ),
                    title = {
                        val greetName = userProfile?.name?.takeIf { it.isNotBlank() }?.split(" ")?.get(0) ?: "Aspirant"
                        Column(modifier = Modifier.padding(start = 6.dp)) {
                            Text(
                                text = "Hi, $greetName",
                                style = MaterialTheme.typography.headlineLarge,
                                color = DashTextDark
                            )
                            Text(
                                text = "Ready for today's revision?",
                                style = MaterialTheme.typography.bodySmall,
                                color = DashTextGray
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = { scope.launch { drawerState.open() } },
                            modifier = Modifier
                                .padding(start = 18.dp)
                                .size(40.dp)
                                .background(com.example.ui.theme.AppPalette.surface, RoundedCornerShape(13.dp))
                                .border(com.example.ui.theme.AppBorder.hairline, com.example.ui.theme.AppPalette.line, RoundedCornerShape(13.dp))
                        ) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu", tint = DashTextDark, modifier = Modifier.size(19.dp))
                        }
                    },
                    actions = {
                        // Notification bell
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(com.example.ui.theme.AppPalette.surface, RoundedCornerShape(13.dp))
                                .border(com.example.ui.theme.AppBorder.hairline, com.example.ui.theme.AppPalette.line, RoundedCornerShape(13.dp))
                                .clickable { onNavigateToNotifications() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.Notifications, contentDescription = "Notifications", tint = DashTextDark, modifier = Modifier.size(19.dp))
                            if (unreadNotificationsCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(4.dp)
                                        .size(15.dp)
                                        .clip(CircleShape)
                                        .background(com.example.ui.theme.AppPalette.danger),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (unreadNotificationsCount > 9) "9+" else unreadNotificationsCount.toString(),
                                        color = Color.White,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        // Profile Avatar (uniform 40.dp aligned to 22.dp edge)
                        Box(
                            modifier = Modifier
                                .padding(end = 22.dp)
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(com.example.ui.theme.AppPalette.canvasAlt)
                                .border(com.example.ui.theme.AppBorder.hairline, com.example.ui.theme.AppPalette.line, CircleShape)
                                .clickable { onNavigateToProfile() },
                            contentAlignment = Alignment.Center
                        ) {
                            DashboardProfileAvatar(
                                imageUrl = userProfile?.profilePictureUrl,
                                modifier = Modifier.fillMaxSize(),
                                iconSize = 20.dp
                            )
                        }
                    }
                )
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(top = 8.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. PRIMARY HERO — TODAY'S PLAN (Carbon Black editorial anchor)
                item {
                    val combinedDue = metrics.todayDue + metrics.pendingRevisions
                    val totalTodayTopics = combinedDue.size
                    val estimatedStudyTimeMins = combinedDue.sumOf { it.expectedRevisionTime }
                    val estimatedStudyTimeStr = formatEstimatedTime(estimatedStudyTimeMins)

                    var buttonPressed by remember { mutableStateOf(false) }
                    val buttonScale by animateFloatAsState(
                        targetValue = if (buttonPressed) 0.98f else 1.0f,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
                        label = "buttonScaleAnim"
                    )

                    var isNavigating by remember { mutableStateOf(false) }
                    val startRevisionAction = {
                        if (!isNavigating) {
                            isNavigating = true
                            scope.launch {
                                buttonPressed = true
                                delay(100)
                                buttonPressed = false
                                onNavigateToToday()
                                delay(500)
                                isNavigating = false
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = com.example.ui.theme.AppSpacing.screenHorizontal)
                            .clip(RoundedCornerShape(com.example.ui.theme.AppRadius.cardLarge))
                            .background(com.example.ui.theme.AppPalette.ink)
                            .bounceClick { startRevisionAction() }
                    ) {
                        com.example.ui.theme.ConcentricAura(
                            modifier = Modifier.matchParentSize(),
                            ringCount = 4,
                            ringColor = Color.White.copy(alpha = 0.08f),
                            centerFraction = Offset(0.92f, 0.14f),
                            innerRadiusFraction = 0.24f,
                            stepRadiusFraction = 0.18f,
                            alphaStep = 0.12f
                        )

                        Column(
                            modifier = Modifier
                                .padding(22.dp)
                                .fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "TODAY'S PLAN",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.62f)
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(com.example.ui.theme.AppRadius.pill))
                                        .background(Color.White.copy(alpha = 0.12f))
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = estimatedStudyTimeStr,
                                        style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                                        color = Color.White.copy(alpha = 0.92f)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "$totalTodayTopics",
                                    fontFamily = com.example.ui.theme.Fraunces,
                                    fontWeight = FontWeight.Light,
                                    fontSize = 56.sp,
                                    lineHeight = 56.sp,
                                    letterSpacing = (-1.6).sp,
                                    style = MaterialTheme.typography.displayLarge.copy(fontFeatureSettings = "tnum"),
                                    color = Color.White
                                )
                                Column(modifier = Modifier.padding(bottom = 8.dp)) {
                                    Text(
                                        text = if (totalTodayTopics == 1) "topic due" else "topics due",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White.copy(alpha = 0.90f)
                                    )
                                    Text(
                                        text = if (totalTodayTopics == 0) "All caught up for today" else "Small steps, every single day",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.62f)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            Button(
                                onClick = { startRevisionAction() },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .scale(buttonScale),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = com.example.ui.theme.AppPalette.surface,
                                    contentColor = com.example.ui.theme.AppPalette.ink
                                ),
                                shape = RoundedCornerShape(com.example.ui.theme.AppRadius.button)
                            ) {
                                Text(
                                    text = if (totalTodayTopics == 0) "Open Today's Schedule" else "Start Revision",
                                    style = MaterialTheme.typography.labelLarge
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.Default.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                // 2. QUIET SPACED REPETITION NOTICE (calm, non-pulsing)
                item {
                    val combinedDue = metrics.todayDue + metrics.pendingRevisions
                    if (combinedDue.isNotEmpty()) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = com.example.ui.theme.AppSpacing.screenHorizontal)
                                .bounceClick { onNavigateToToday() },
                            colors = CardDefaults.cardColors(containerColor = com.example.ui.theme.AppPalette.warningSoft),
                            shape = RoundedCornerShape(com.example.ui.theme.AppRadius.cardCompact),
                            border = BorderStroke(com.example.ui.theme.AppBorder.hairline, com.example.ui.theme.AppPalette.warning.copy(alpha = 0.25f)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp).fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(com.example.ui.theme.AppPalette.surface),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.NotificationsActive,
                                        contentDescription = "Alert",
                                        tint = com.example.ui.theme.AppPalette.warning,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Spaced Repetition Alert", style = MaterialTheme.typography.titleSmall, color = com.example.ui.theme.AppPalette.warning)
                                    Text(
                                        "${combinedDue.size} topics ready to review for peak retention.",
                                        style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                                        color = com.example.ui.theme.AppPalette.inkSoft
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Default.ArrowForwardIos,
                                    contentDescription = "Review",
                                    tint = com.example.ui.theme.AppPalette.warning,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }
                }

                // 3. EXAM COUNTDOWN (compact hairline strip when unset, full countdown card when set)
                item {
                    if (nearestExam == null) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = com.example.ui.theme.AppSpacing.screenHorizontal)
                                .clickable { showAddExamDialog = true },
                            colors = CardDefaults.cardColors(containerColor = com.example.ui.theme.AppPalette.surface),
                            shape = RoundedCornerShape(com.example.ui.theme.AppRadius.cardCompact),
                            border = BorderStroke(com.example.ui.theme.AppBorder.hairline, com.example.ui.theme.AppPalette.line),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(13.dp))
                                        .background(com.example.ui.theme.AppPalette.canvasAlt),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.EventBusy, contentDescription = null, tint = com.example.ui.theme.AppPalette.inkSoft, modifier = Modifier.size(20.dp))
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("No Target Exam Set", style = MaterialTheme.typography.titleSmall, color = DashTextDark)
                                    Text("Add an exam date to start countdown.", style = MaterialTheme.typography.bodySmall, color = DashTextGray)
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Button(
                                    onClick = { showAddExamDialog = true },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = com.example.ui.theme.AppPalette.canvasAlt,
                                        contentColor = com.example.ui.theme.AppPalette.ink
                                    ),
                                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                                    modifier = Modifier.height(34.dp),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Set", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    } else {
                        PremiumNearestExamCard(
                            exam = nearestExam,
                            onEdit = { examToEdit = nearestExam },
                            onDelete = { viewModel.deleteExam(nearestExam.id) }
                        )
                    }
                }

                // 4. STUDY TOOLS — BALANCED 3-COLUMN GRID (no awkward horizontal clipping)
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = com.example.ui.theme.AppSpacing.screenHorizontal)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "STUDY TOOLS",
                                style = MaterialTheme.typography.labelSmall,
                                color = com.example.ui.theme.AppPalette.muted
                            )
                            Text(
                                text = "3 TOOLS",
                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                color = com.example.ui.theme.AppPalette.accentDeep,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(com.example.ui.theme.AppRadius.pill))
                                    .background(com.example.ui.theme.AppPalette.accentSoft)
                                    .padding(horizontal = 9.dp, vertical = 3.dp)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            StudyToolCard(
                                modifier = Modifier.weight(1f),
                                icon = Icons.Default.MenuBook,
                                title = "Syllabus",
                                subtitle = "Progress",
                                accent = com.example.ui.theme.AppPalette.accent,
                                softBg = com.example.ui.theme.AppPalette.canvasAlt,
                                onClick = onNavigateToSyllabus
                            )
                            StudyToolCard(
                                modifier = Modifier.weight(1f),
                                icon = Icons.Default.CalendarToday,
                                title = "Calendar",
                                subtitle = "Schedule",
                                accent = com.example.ui.theme.AppPalette.inkSoft,
                                softBg = com.example.ui.theme.AppPalette.canvasAlt,
                                onClick = onNavigateToCalendar
                            )
                            StudyToolCard(
                                modifier = Modifier.weight(1f),
                                icon = Icons.Default.BarChart,
                                title = "Analytics",
                                subtitle = "Reports",
                                accent = com.example.ui.theme.AppPalette.warning,
                                softBg = com.example.ui.theme.AppPalette.warningSoft,
                                onClick = onNavigateToAnalytics
                            )
                        }
                    }
                }

                // 5. DUE TODAY QUEUE
                item {
                    val combinedDue = metrics.todayDue + metrics.pendingRevisions
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = com.example.ui.theme.AppSpacing.screenHorizontal)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "DUE TODAY",
                                style = MaterialTheme.typography.labelSmall,
                                color = com.example.ui.theme.AppPalette.muted
                            )
                            if (combinedDue.isNotEmpty()) {
                                Text(
                                    text = "${combinedDue.size}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                    color = com.example.ui.theme.AppPalette.ink,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(com.example.ui.theme.AppRadius.pill))
                                        .background(com.example.ui.theme.AppPalette.canvasAlt)
                                        .padding(horizontal = 9.dp, vertical = 3.dp)
                                )
                            }
                        }

                        if (combinedDue.isEmpty()) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = com.example.ui.theme.AppPalette.surface),
                                shape = RoundedCornerShape(com.example.ui.theme.AppRadius.cardCompact),
                                border = BorderStroke(com.example.ui.theme.AppBorder.hairline, com.example.ui.theme.AppPalette.line),
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 22.dp, horizontal = 16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "No revisions scheduled for today.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = DashTextGray,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }

                val combinedDue = metrics.todayDue + metrics.pendingRevisions
                if (combinedDue.isNotEmpty()) {
                    items(combinedDue, key = { it.topicId }) { topic ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = com.example.ui.theme.AppSpacing.screenHorizontal)
                                .clickable { onNavigateToTopic(topic.topicId) },
                            colors = CardDefaults.cardColors(containerColor = com.example.ui.theme.AppPalette.surface),
                            shape = RoundedCornerShape(com.example.ui.theme.AppRadius.cardCompact),
                            border = BorderStroke(com.example.ui.theme.AppBorder.hairline, com.example.ui.theme.AppPalette.line),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .padding(16.dp)
                                    .fillMaxWidth()
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(com.example.ui.theme.AppPalette.accent)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = topic.subjectName.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = com.example.ui.theme.AppPalette.accentDeep,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "  ·  ${topic.chapterName}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = DashTextGray,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = topic.topicName,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = DashTextDark
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.AccessTime,
                                            contentDescription = null,
                                            tint = DashTextGray,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "${topic.expectedRevisionTime} min",
                                            style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                                            color = DashTextGray
                                        )
                                    }

                                    Button(
                                        onClick = { onNavigateToTopic(topic.topicId) },
                                        modifier = Modifier.height(34.dp),
                                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = com.example.ui.theme.AppPalette.ink,
                                            contentColor = com.example.ui.theme.AppPalette.surface
                                        ),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text("Start", style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp))
                                    }
                                }
                            }
                        }
                    }
                }

                // 5. WEEKLY VISUALIZATION
                item {
                    WeeklyVisualizationSection(analyticsMetrics)
                }

                // 5.5. RECENT SESSIONS
                item {
                    RecentSessionsListSection(analyticsMetrics)
                }

                // 6. SUBJECT BREAKDOWN
                item {
                    SubjectBreakdownVisualizationSection(analyticsMetrics)
                }


            }
        }
    }

    if (showCongratsGoalDialog) {
        DailyGoalCongratsDialog(
            goalTarget = userProfile?.focusSettings?.dailyFocusGoalMins ?: 120,
            unitName = "minutes of focus",
            streakDays = userProfile?.currentStreak ?: 0,
            onDismiss = { showCongratsGoalDialog = false }
        )
    }
}

@Composable
fun BulletRow(
    icon: ImageVector,
    text: String,
    iconTint: Color = Color.White.copy(alpha = 0.9f),
    textColor: Color = Color.White
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = text,
            color = textColor,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun DividerDivider(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .width(1.dp)
            .height(36.dp)
            .background(MaterialTheme.colorScheme.outlineVariant)
    )
}

@Composable
fun SyllabusMetricColumn(metric: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = metric,
            fontWeight = FontWeight.Black,
            fontSize = 15.sp,
            color = DashTextDark
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            color = DashTextGray,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun StudyToolCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    softBg: Color,
    modifier: Modifier = Modifier,
    pendingCount: Int = 0,
    progress: Float = 0f,
    onClick: () -> Unit
) {
    val tileBg = softBg
    val cardBg = com.example.ui.theme.AppPalette.surface

    Card(
        modifier = modifier
            .height(114.dp)
            .bounceClick { onClick() },
        colors = CardDefaults.cardColors(containerColor = cardBg),
        shape = RoundedCornerShape(com.example.ui.theme.AppRadius.cardCompact),
        border = BorderStroke(com.example.ui.theme.AppBorder.hairline, com.example.ui.theme.AppPalette.line),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(tileBg),
                    contentAlignment = Alignment.Center
                ) {
                    if (progress > 0f) {
                        CircularProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxSize().padding(2.dp),
                            color = accent,
                            trackColor = Color.Transparent,
                            strokeWidth = 2.5.dp
                        )
                    }
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                    if (pendingCount > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = 3.dp, y = (-3).dp)
                                .size(15.dp)
                                .clip(CircleShape)
                                .background(com.example.ui.theme.AppPalette.danger),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = pendingCount.toString(),
                                color = Color.White,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Icon(
                    imageVector = Icons.Default.ArrowOutward,
                    contentDescription = null,
                    tint = com.example.ui.theme.AppPalette.mutedLight,
                    modifier = Modifier.size(14.dp)
                )
            }

            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = DashTextDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = DashTextGray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun ThreeDTargetCanvas() {
    Canvas(
        modifier = Modifier
            .size(120.dp)
            .padding(8.dp)
    ) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val maxRad = size.minDimension / 2f

        // Shadow Outer
        drawCircle(
            color = Color.Black.copy(alpha = 0.08f),
            radius = maxRad,
            center = Offset(center.x + 4f, center.y + 4f)
        )

        // Outer white ring
        drawCircle(
            color = Color.White,
            radius = maxRad,
            center = center
        )

        // Purple outer ring
        drawCircle(
            color = Color(0xFFDCD6FF),
            radius = maxRad * 0.85f,
            center = center
        )

        // White ring
        drawCircle(
            color = Color.White,
            radius = maxRad * 0.65f,
            center = center
        )

        // Magenta/Purple inner
        drawCircle(
            color = Color(0xFF1F8A68),
            radius = maxRad * 0.45f,
            center = center
        )

        // White mini ring
        drawCircle(
            color = Color.White,
            radius = maxRad * 0.28f,
            center = center
        )

        // Gold Bullseye
        drawCircle(
            color = Color(0xFFFFB300),
            radius = maxRad * 0.15f,
            center = center
        )

        // Draw targets cross lines
        drawLine(
            color = Color.White.copy(alpha = 0.4f),
            start = Offset(center.x, center.y - maxRad),
            end = Offset(center.x, center.y + maxRad),
            strokeWidth = 3f
        )
        drawLine(
            color = Color.White.copy(alpha = 0.4f),
            start = Offset(center.x - maxRad, center.y),
            end = Offset(center.x + maxRad, center.y),
            strokeWidth = 3f
        )

        // 3D dart hitting center
        drawLine(
            color = Color.White,
            start = Offset(center.x - maxRad, center.y - maxRad),
            end = Offset(center.x + maxRad * 0.1f, center.y + maxRad * 0.1f),
            strokeWidth = 6f
        )

        // Red flight of arrow
        drawCircle(
            color = Color(0xFFB8422B),
            radius = 6f,
            center = Offset(center.x - maxRad * 0.95f, center.y - maxRad * 0.95f)
        )
    }
}

@Composable
fun PremiumNearestExamCard(
    exam: ExamCountdown,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var currentTimeMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var menuExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(exam.examDateMs) {
        while (true) {
            currentTimeMs = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val diff = (exam.examDateMs ?: 0L) - currentTimeMs
    val isLive = diff > 0 && (exam.examDateMs ?: 0L) > 0L

    val days = if (isLive) (diff / (1000 * 60 * 60 * 24)).toInt() else 0
    val hours = if (isLive) ((diff / (1000 * 60 * 60)) % 24).toInt() else 0
    val minutes = if (isLive) ((diff / (1000 * 60)) % 60).toInt() else 0
    val seconds = if (isLive) ((diff / 1000) % 60).toInt() else 0

    val df = SimpleDateFormat("dd MMM, yyyy", Locale.getDefault())
    val dateString = if ((exam.examDateMs ?: 0L) > 0L) df.format(Date(exam.examDateMs ?: 0L)) else "No Date Set"

    val examProgressTarget = (exam.progress / 100f).coerceIn(0.001f, 1f)
    val animatedExamProgress by animateFloatAsState(
        targetValue = examProgressTarget,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "premium_nearest_exam_progress"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = com.example.ui.theme.AppSpacing.screenHorizontal, vertical = 5.dp),
        colors = CardDefaults.cardColors(containerColor = com.example.ui.theme.AppPalette.surface),
        shape = RoundedCornerShape(com.example.ui.theme.AppRadius.card),
        border = BorderStroke(com.example.ui.theme.AppBorder.hairline, com.example.ui.theme.AppPalette.line),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(18.dp)) {
                // Logo, Name, Date
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(com.example.ui.theme.AppPalette.canvasAlt),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                            Icon(Icons.Default.School, contentDescription = null, tint = com.example.ui.theme.AppPalette.accent, modifier = Modifier.size(18.dp))
                            Text(
                                text = if (exam.name.length >= 3) exam.name.take(3).uppercase() else "EXM",
                                color = com.example.ui.theme.AppPalette.accentDeep,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 9.sp,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(13.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = exam.name,
                            style = MaterialTheme.typography.headlineSmall,
                            color = DashTextDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CalendarToday, contentDescription = null, tint = DashTextGray, modifier = Modifier.size(11.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(dateString, style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"), color = DashTextGray)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Live Countdown Box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(com.example.ui.theme.AppPalette.canvasAlt)
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.HourglassTop,
                                contentDescription = null,
                                tint = com.example.ui.theme.AppPalette.accent,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = String.format("%dD %02dH %02dM %02dS", days, hours, minutes, seconds),
                                    style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
                                    color = com.example.ui.theme.AppPalette.ink
                                )
                                Text("REMAINING", style = MaterialTheme.typography.labelSmall, color = com.example.ui.theme.AppPalette.muted)
                            }
                        }

                        com.example.ui.theme.LiveSignalPill(label = "LIVE")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Progress Banner
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Overall Progress", style = MaterialTheme.typography.labelMedium, color = com.example.ui.theme.AppPalette.inkSoft)
                        Text("${exam.progress.toInt()}%", style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"), color = com.example.ui.theme.AppPalette.accent)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(com.example.ui.theme.AppRadius.pill)).background(com.example.ui.theme.AppPalette.line)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animatedExamProgress)
                                .height(5.dp)
                                .clip(RoundedCornerShape(com.example.ui.theme.AppRadius.pill))
                                .background(com.example.ui.theme.AppPalette.accent)
                        )
                    }
                }
            }

            // Menu Options on Top-Right Corner
            Box(modifier = Modifier.align(Alignment.TopEnd).padding(14.dp)) {
                IconButton(onClick = { menuExpanded = true }, modifier = Modifier.size(24.dp)) {
                    Icon(Icons.Default.MoreVert, contentDescription = "Menu", tint = DashTextGray, modifier = Modifier.size(18.dp))
                }
                DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }, modifier = Modifier.background(com.example.ui.theme.AppPalette.surface)) {
                    DropdownMenuItem(
                        text = { Text("Edit") },
                        onClick = { menuExpanded = false; onEdit() },
                        leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) }
                    )
                    DropdownMenuItem(
                        text = { Text("Delete", color = com.example.ui.theme.AppPalette.danger) },
                        onClick = { menuExpanded = false; onDelete() },
                        leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, tint = com.example.ui.theme.AppPalette.danger) }
                    )
                }
            }
        }
    }
}

@Composable
fun MiniStatItem(label: String, valStr: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(valStr, fontWeight = FontWeight.Black, fontSize = 13.sp, color = DashPurplePrimary)
        Spacer(modifier = Modifier.height(2.dp))
        Text(label, fontSize = 10.sp, color = DashTextGray)
    }
}

@Composable
fun PerformanceCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    bgColor: Color,
    iconColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .shadow(0.dp, RoundedCornerShape(16.dp), spotColor = Color.Black.copy(alpha = 0.03f)),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(title, color = DashTextDark.copy(alpha = 0.8f), fontSize = 11.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, lineHeight = 14.sp)
            Spacer(modifier = Modifier.height(6.dp))
            Text(value, fontWeight = FontWeight.Black, fontSize = 20.sp, color = DashPurplePrimary)
            Spacer(modifier = Modifier.height(2.dp))
            Text(subtitle, color = DashTextGray, fontSize = 10.sp)
        }
    }
}

@Composable
fun QuickActionItem(
    icon: ImageVector,
    label: String,
    description: String,
    bgColor: Color,
    iconColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .bounceClick { onClick() }
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(bgColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = iconColor, modifier = Modifier.size(24.dp))
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Black,
            color = DashTextDark,
            textAlign = TextAlign.Center
        )
        Text(
            text = description,
            fontSize = 9.sp,
            color = DashTextGray,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExamDialog(
    initialName: String = "",
    initialHours: String = "",
    initialDateMs: Long? = null,
    onDismiss: () -> Unit,
    onSave: (String, Long?, Int?) -> Unit
) {
    var examName by remember { mutableStateOf(initialName) }
    var targetHours by remember { mutableStateOf(initialHours) }
    var examDateMs by remember { mutableStateOf(initialDateMs) }
    var showDatePicker by remember { mutableStateOf(false) }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = examDateMs ?: System.currentTimeMillis())
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    examDateMs = datePickerState.selectedDateMillis
                    showDatePicker = false
                }) {
                    Text("OK", color = DashPurplePrimary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel", color = DashTextGray)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialName.isEmpty()) "Add Target Exam" else "Edit Exam",
                fontWeight = FontWeight.Black,
                color = DashTextDark,
                fontSize = 18.sp
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                OutlinedTextField(
                    value = examName,
                    onValueChange = { examName = it },
                    label = { Text("Exam Name (e.g. UPSC / SSC CGL)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = DashPurplePrimary,
                        cursorColor = DashPurplePrimary
                    )
                )
                
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showDatePicker = true }
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                        .padding(horizontal = 14.dp, vertical = 14.dp)
                ) {
                    Icon(Icons.Default.CalendarToday, contentDescription = "Select Date", tint = DashPurplePrimary)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = examDateMs?.let { SimpleDateFormat("dd MMM, yyyy", Locale.getDefault()).format(Date(it)) } ?: "Select Exam Date",
                        color = if (examDateMs != null) DashTextDark else DashTextGray,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                OutlinedTextField(
                    value = targetHours,
                    onValueChange = { targetHours = it },
                    label = { Text("Target Study Hours (e.g. 500)") },
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = DashPurplePrimary,
                        cursorColor = DashPurplePrimary
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmed = examName.trim()
                    if (trimmed.isNotEmpty()) {
                        onSave(trimmed, examDateMs ?: (System.currentTimeMillis() + 86400000L * 30), targetHours.toIntOrNull() ?: 300)
                    }
                },
                enabled = examName.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = DashPurplePrimary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Save", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = DashTextGray)
            }
        },
        containerColor = MaterialTheme.colorScheme.surface
    )
}

@Composable
fun DashboardDrawerContent(
    viewModel: RevisionViewModel,
    closeDrawer: () -> Unit,
    onNavigateToAnalytics: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToWallet: () -> Unit,
    onNavigateToStreak: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onLogoutClick: () -> Unit,
    onNavigateToLanguage: () -> Unit,
    onNavigateToHelpAndSupport: () -> Unit
) {
    val globalConfig by viewModel.globalConfig.collectAsStateWithLifecycle()
    val userProfile by viewModel.currentUserProfile.collectAsStateWithLifecycle()
    val allUsers by viewModel.adminAllUsers.collectAsStateWithLifecycle(initialValue = emptyList())
    val userName = userProfile?.name?.takeIf { it.isNotBlank() } ?: "Aspirant"
    val streak = if (globalConfig.isStreakSystemEnabled) (userProfile?.currentStreak ?: 0) else 0
    val coins = userProfile?.totalCoins ?: 0
    
    val currentRankInt = remember(allUsers, userProfile) {
        val realAllUsers = allUsers ?: emptyList()
        val sorted = realAllUsers.filter { !it.isBanned }.sortedByDescending { it.getOverallPerformanceScore() }
        val index = sorted.indexOfFirst { it.id == userProfile?.id }
        if (index != -1) index + 1 else null
    }
    
    ModalDrawerSheet(
        drawerContainerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.width(340.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = Color(0xFFF3E8FF).copy(alpha = 0.5f),
                    radius = 300.dp.toPx(),
                    center = Offset(0f, 0f)
                )
                drawCircle(
                    color = Color(0xFFE4DBFF).copy(alpha = 0.25f),
                    radius = 200.dp.toPx(),
                    center = Offset(size.width, 200.dp.toPx())
                )
            }
            
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Close button top right
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    IconButton(
                        onClick = closeDrawer,
                        modifier = Modifier
                            .size(36.dp)
                            .shadow(0.dp, CircleShape)
                            .background(MaterialTheme.colorScheme.surface, CircleShape)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = DashPurplePrimary, modifier = Modifier.size(20.dp))
                    }
                }

                // Avatar with camera badge
                Box(
                    modifier = Modifier.size(110.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(modifier = Modifier.size(110.dp).border(2.dp, MaterialTheme.colorScheme.primaryContainer, CircleShape))
                    Box(modifier = Modifier.size(90.dp).clip(CircleShape).background(DashPurpleLight), contentAlignment = Alignment.Center) {
                        DashboardProfileAvatar(imageUrl = userProfile?.profilePictureUrl, modifier = Modifier.fillMaxSize(), iconSize = 40.dp)
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(bottom = 6.dp, end = 6.dp)
                            .size(28.dp)
                            .background(DashPurplePrimary, CircleShape)
                            .border(2.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.PhotoCamera, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(userName, fontWeight = FontWeight.Black, fontSize = 22.sp, color = DashTextDark)
                
                Spacer(modifier = Modifier.height(12.dp))
                
                Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                    Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = Color(0xFF9E6312), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            if (currentRankInt != null) "AIR #${String.format("%,d", currentRankInt)}" else "Unranked",
                            color = DashPurplePrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Cards Row
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f).clickable { onNavigateToWallet(); closeDrawer() }) {
                            Box(modifier = Modifier.size(48.dp).clip(CircleShape).background(Color(0xFFFBF2E1)), contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Paid, contentDescription = null, tint = Color(0xFF9E6312), modifier = Modifier.size(24.dp))
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(String.format("%,d", coins), fontWeight = FontWeight.Black, fontSize = 20.sp, color = DashPurplePrimary)
                            Text("Coins", fontSize = 13.sp, color = DashTextGray)
                        }
                        
                        Box(modifier = Modifier.width(1.dp).height(60.dp).background(MaterialTheme.colorScheme.surfaceVariant))
                        
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f).clickable { onNavigateToStreak(); closeDrawer() }) {
                            Box(modifier = Modifier.size(48.dp).clip(CircleShape).background(Color(0xFFFBF2E1)), contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.LocalFireDepartment, contentDescription = null, tint = Color(0xFF9E6312), modifier = Modifier.size(24.dp))
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(streak.toString(), fontWeight = FontWeight.Black, fontSize = 20.sp, color = DashPurplePrimary)
                            Text("Day Streak", fontSize = 13.sp, color = DashTextGray)
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(32.dp))
                
                // Menu Items
                Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                    Text(
                        "ACCOUNT",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = DashTextGray,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(start = 8.dp, bottom = 8.dp)
                    )
                    DrawerMenuItem2(icon = Icons.Default.Language, iconTint = DashPurplePrimary, iconBg = MaterialTheme.colorScheme.primaryContainer, title = "Language", subtitle = "English", onClick = { onNavigateToLanguage(); closeDrawer() })
                    DrawerMenuItem2(icon = Icons.Default.HeadsetMic, iconTint = Color(0xFF0E5A46), iconBg = Color(0xFFEAF2EF), title = "Help & Support", subtitle = "Get help and support", onClick = { onNavigateToHelpAndSupport(); closeDrawer() })

                    DrawerMenuItem2(icon = Icons.Default.Settings, iconTint = Color(0xFF7D7C76), iconBg = Color(0xFFF1EFEA), title = "Settings", subtitle = "App preferences", onClick = { onNavigateToSettings(); closeDrawer() })

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outlineVariant, thickness = 0.5.dp)

                    Text(
                        "ACCOUNT ACTIONS",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = DashTextGray,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(start = 8.dp, bottom = 8.dp)
                    )
                    DrawerMenuItem2(icon = Icons.Default.Logout, iconTint = Color(0xFFB8422B), iconBg = Color(0xFFFFE4E6), title = "Logout", subtitle = "Sign out from your account", onClick = { onLogoutClick(); closeDrawer() })
                }
                
                Spacer(modifier = Modifier.height(32.dp))
                
                // Bottom Illustration Area
                Box(modifier = Modifier.fillMaxWidth().height(140.dp), contentAlignment = Alignment.BottomCenter) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawRoundRect(
                            color = Color(0xFFE5E0FF).copy(alpha = 0.5f),
                            topLeft = Offset(20.dp.toPx(), size.height - 50.dp.toPx()),
                            size = Size(size.width - 40.dp.toPx(), 40.dp.toPx()),
                            cornerRadius = CornerRadius(20.dp.toPx(), 20.dp.toPx())
                        )
                        drawRoundRect(
                            color = Color(0xFFE5E0FF).copy(alpha = 0.3f),
                            topLeft = Offset(10.dp.toPx(), size.height - 25.dp.toPx()),
                            size = Size(size.width - 20.dp.toPx(), 20.dp.toPx()),
                            cornerRadius = CornerRadius(20.dp.toPx(), 20.dp.toPx())
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 32.dp, vertical = 24.dp),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
                            Icon(Icons.Default.School, contentDescription = null, tint = DashPurplePrimary, modifier = Modifier.size(50.dp).offset(y = 10.dp))
                            Box(modifier = Modifier.width(60.dp).height(14.dp).background(Color(0xFF1F8A68), RoundedCornerShape(4.dp)))
                            Spacer(modifier = Modifier.height(2.dp))
                            Box(modifier = Modifier.width(70.dp).height(18.dp).background(Color(0xFF093E30), RoundedCornerShape(4.dp)))
                        }
                        Column(horizontalAlignment = Alignment.End, modifier = Modifier.padding(bottom = 12.dp)) {
                            Text("Keep Learning,", fontSize = 13.sp, color = DashTextDark, fontWeight = FontWeight.Bold)
                            Text("Keep Growing!", fontSize = 16.sp, color = DashPurplePrimary, fontWeight = FontWeight.Black)
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                Spacer(modifier = Modifier.windowInsetsBottomHeight(WindowInsets.safeDrawing))
            }
        }
    }
}

@Composable
fun DrawerMenuItem2(icon: ImageVector, iconTint: Color, iconBg: Color, title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(vertical = 12.dp, horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(iconBg), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(24.dp))
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Black, fontSize = 16.sp, color = DashTextDark)
            Spacer(modifier = Modifier.height(2.dp))
            Text(subtitle, fontSize = 12.sp, color = DashTextGray)
        }
        Icon(Icons.Default.KeyboardArrowRight, contentDescription = null, tint = DashPurplePrimary, modifier = Modifier.size(22.dp))
    }
}

@Composable
fun DrawerMenuItem(icon: ImageVector, iconBg: Color, iconTint: Color, title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(vertical = 10.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(iconBg), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = DashTextDark)
            Text(subtitle, fontSize = 11.sp, color = DashTextGray)
        }
        Icon(Icons.Default.KeyboardArrowRight, contentDescription = null, tint = DashTextGray, modifier = Modifier.size(20.dp))
    }
}

@Composable
fun DashboardProfileAvatar(
    imageUrl: String?,
    modifier: Modifier = Modifier,
    iconSize: androidx.compose.ui.unit.Dp = 24.dp
) {
    if (!imageUrl.isNullOrBlank()) {
        if (imageUrl.startsWith("data:image")) {
            val bitmap = remember(imageUrl) {
                val base64String = imageUrl.substringAfter("base64,")
                try {
                    val imageBytes = android.util.Base64.decode(base64String, android.util.Base64.DEFAULT)
                    val androidBitmap = android.graphics.BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
                    androidBitmap?.asImageBitmap()
                } catch (e: Exception) {
                    e.printStackTrace()
                    null
                }
            }
            if (bitmap != null) {
                androidx.compose.foundation.Image(
                    bitmap = bitmap,
                    contentDescription = "Profile Photo",
                    modifier = modifier,
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                )
                return
            }
        } else {
            coil.compose.AsyncImage(
                model = imageUrl,
                contentDescription = "Profile Photo",
                modifier = modifier,
                contentScale = androidx.compose.ui.layout.ContentScale.Crop
            )
            return
        }
    }
    
    // Fallback Icon
    Icon(
        imageVector = Icons.Default.Person,
        contentDescription = "Profile",
        tint = Color.White,
        modifier = Modifier.size(iconSize)
    )
}

@Composable
fun WeeklyVisualizationSection(metrics: com.example.data.AnalyticsMetrics) {
    val weeklyData = metrics.weeklyActivity
    val totalSessions = weeklyData.sumOf { it.sessions }
    val activeDays = weeklyData.count { it.sessions > 0 }
    val maxSessions = (weeklyData.maxOfOrNull { it.sessions } ?: 0).coerceAtLeast(1)

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = com.example.ui.theme.AppSpacing.screenHorizontal)
                .padding(bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "THIS WEEK",
                style = MaterialTheme.typography.labelSmall,
                color = com.example.ui.theme.AppPalette.muted
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(com.example.ui.theme.AppRadius.pill))
                    .background(com.example.ui.theme.AppPalette.accentSoft)
                    .padding(horizontal = 10.dp, vertical = 3.dp)
            ) {
                Text(
                    "$totalSessions SESSIONS",
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = com.example.ui.theme.AppPalette.accentDeep
                )
            }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = com.example.ui.theme.AppSpacing.screenHorizontal),
            colors = CardDefaults.cardColors(containerColor = com.example.ui.theme.AppPalette.surface),
            shape = RoundedCornerShape(com.example.ui.theme.AppRadius.card),
            border = BorderStroke(com.example.ui.theme.AppBorder.hairline, com.example.ui.theme.AppPalette.line),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
                if (weeklyData.isEmpty()) {
                    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp), contentAlignment = Alignment.Center) {
                        Text("No study data for this period", style = MaterialTheme.typography.bodyMedium, color = DashTextGray)
                    }
                    return@Column
                }

                // Summary row (Fraunces tabular counters)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("TOTAL", style = MaterialTheme.typography.labelSmall, color = DashTextGray)
                        Text(
                            "$totalSessions",
                            fontFamily = com.example.ui.theme.Fraunces,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Normal,
                            style = MaterialTheme.typography.headlineLarge.copy(fontFeatureSettings = "tnum"),
                            color = DashTextDark
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("ACTIVE DAYS", style = MaterialTheme.typography.labelSmall, color = DashTextGray)
                        Text(
                            "$activeDays / ${weeklyData.size}",
                            fontFamily = com.example.ui.theme.Fraunces,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Normal,
                            style = MaterialTheme.typography.headlineLarge.copy(fontFeatureSettings = "tnum"),
                            color = com.example.ui.theme.AppPalette.accent
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Bar chart
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    weeklyData.forEach { day ->
                        val fraction = (day.sessions.toFloat() / maxSessions).coerceIn(0f, 1f)
                        val animated by animateFloatAsState(
                            targetValue = fraction,
                            animationSpec = tween(700, easing = FastOutSlowInEasing),
                            label = "bar_${day.day}"
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom
                        ) {
                            if (day.sessions > 0) {
                                Text(
                                    text = day.sessions.toString(),
                                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                    color = com.example.ui.theme.AppPalette.muted,
                                    modifier = Modifier.padding(bottom = 4.dp)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.64f)
                                    .height((120.dp * animated).coerceAtLeast(if (day.sessions > 0) 6.dp else 3.dp))
                                    .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 2.dp, bottomEnd = 2.dp))
                                    .background(
                                        if (day.sessions > 0)
                                            com.example.ui.theme.AppPalette.accent
                                        else
                                            com.example.ui.theme.AppPalette.line
                                    )
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = day.day.take(3).uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (day.sessions > 0) com.example.ui.theme.AppPalette.ink else com.example.ui.theme.AppPalette.mutedLight
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SubjectBreakdownVisualizationSection(metrics: com.example.data.AnalyticsMetrics) {
    if (metrics.studyTimeBreakdown.isEmpty()) return

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = com.example.ui.theme.AppSpacing.screenHorizontal)
                .padding(bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "STUDY HOURS PER SUBJECT",
                style = MaterialTheme.typography.labelSmall,
                color = com.example.ui.theme.AppPalette.muted
            )
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = com.example.ui.theme.AppSpacing.screenHorizontal),
            colors = CardDefaults.cardColors(containerColor = com.example.ui.theme.AppPalette.surface),
            shape = RoundedCornerShape(com.example.ui.theme.AppRadius.card),
            border = BorderStroke(com.example.ui.theme.AppBorder.hairline, com.example.ui.theme.AppPalette.line),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                val totalPercentage = metrics.studyTimeBreakdown.sumOf { it.percentage }.coerceAtLeast(1)

                metrics.studyTimeBreakdown.take(5).forEach { subject ->
                    Column(modifier = Modifier.fillMaxWidth()) {
                        val parsedColor = runCatching { Color(android.graphics.Color.parseColor(subject.colorCode)) }.getOrDefault(com.example.ui.theme.AppPalette.accent)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(parsedColor))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(subject.name, style = MaterialTheme.typography.titleSmall, color = DashTextDark)
                            }
                            Text(
                                subject.timeStr,
                                style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                                color = DashTextGray
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        val fract = (subject.percentage.toFloat() / totalPercentage).coerceIn(0f, 1f)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(com.example.ui.theme.AppRadius.pill))
                                .background(com.example.ui.theme.AppPalette.line)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(fract)
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(com.example.ui.theme.AppRadius.pill))
                                    .background(parsedColor)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DashboardSubjectCard(
    subjectProgress: com.example.data.SubjectProgress,
    onClick: () -> Unit
) {
    val themeColor = runCatching { Color(android.graphics.Color.parseColor(subjectProgress.colorCode)) }.getOrDefault(DashPurplePrimary)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = com.example.ui.theme.AppSpacing.screenHorizontal, vertical = 5.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = com.example.ui.theme.AppPalette.surface),
        shape = RoundedCornerShape(com.example.ui.theme.AppRadius.cardCompact),
        border = BorderStroke(com.example.ui.theme.AppBorder.hairline, com.example.ui.theme.AppPalette.line),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(com.example.ui.theme.AppPalette.canvasAlt),
                contentAlignment = Alignment.Center
            ) {
                if (subjectProgress.name.lowercase().contains("math")) {
                    Icon(Icons.Default.Calculate, contentDescription = null, tint = themeColor)
                } else if (subjectProgress.name.lowercase().contains("sci")) {
                    Icon(Icons.Default.Science, contentDescription = null, tint = themeColor)
                } else {
                    Text(
                        subjectProgress.name.take(1).uppercase(),
                        fontFamily = com.example.ui.theme.Fraunces,
                        fontWeight = FontWeight.Medium,
                        fontSize = 20.sp,
                        color = themeColor
                    )
                }
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = subjectProgress.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = DashTextDark
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Completion  ", style = MaterialTheme.typography.bodySmall, color = DashTextGray)
                    Text(
                        "${subjectProgress.completionPercentage}%",
                        style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum", fontSize = 12.sp),
                        color = themeColor
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Box(contentAlignment = Alignment.Center) {
                androidx.compose.material3.CircularProgressIndicator(
                    progress = { 1f },
                    color = com.example.ui.theme.AppPalette.line,
                    modifier = Modifier.size(36.dp),
                    strokeWidth = 3.5.dp
                )
                AnimatedCircularProgress(
                    progress = subjectProgress.completionPercentage / 100f,
                    color = themeColor,
                    strokeCap = androidx.compose.ui.graphics.StrokeCap.Round,
                    modifier = Modifier.size(36.dp),
                    strokeWidth = 3.5.dp
                )
                Icon(Icons.Default.KeyboardArrowRight, contentDescription = null, tint = DashTextGray, modifier = Modifier.size(14.dp))
            }
        }
    }
}

@Composable
fun DashboardDeadlineCard(
    exam: ExamCountdown
) {
    val dateMs = exam.examDateMs ?: System.currentTimeMillis()
    val daysLeft = ((dateMs - System.currentTimeMillis()) / (1000 * 60 * 60 * 24)).coerceAtLeast(0)
    val color = if (daysLeft < 7) com.example.ui.theme.AppPalette.danger else if (daysLeft < 30) com.example.ui.theme.AppPalette.warning else com.example.ui.theme.AppPalette.accent
    val bgTint = if (daysLeft < 7) com.example.ui.theme.AppPalette.dangerSoft else if (daysLeft < 30) com.example.ui.theme.AppPalette.warningSoft else com.example.ui.theme.AppPalette.accentSoft
    val dateFormatted = java.text.SimpleDateFormat("dd MMM, yyyy", java.util.Locale.getDefault()).format(java.util.Date(dateMs))

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = com.example.ui.theme.AppSpacing.screenHorizontal, vertical = 5.dp),
        colors = CardDefaults.cardColors(containerColor = com.example.ui.theme.AppPalette.surface),
        shape = RoundedCornerShape(com.example.ui.theme.AppRadius.cardCompact),
        border = BorderStroke(com.example.ui.theme.AppBorder.hairline, com.example.ui.theme.AppPalette.line),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(bgTint),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Text(
                        text = daysLeft.toString(),
                        fontFamily = com.example.ui.theme.Fraunces,
                        fontWeight = FontWeight.Medium,
                        fontSize = 19.sp,
                        style = MaterialTheme.typography.headlineSmall.copy(fontFeatureSettings = "tnum"),
                        color = color
                    )
                    Text(
                        text = "DAYS",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.6.sp,
                        color = color
                    )
                }
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = exam.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = DashTextDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.DateRange, contentDescription = null, tint = DashTextGray, modifier = Modifier.size(12.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(dateFormatted, fontSize = 12.sp, color = DashTextGray)
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = if (daysLeft < 7) color else color.copy(alpha = 0.5f), modifier = Modifier.size(20.dp))
        }
    }
}


@Composable
fun RecentSessionsListSection(metrics: com.example.data.AnalyticsMetrics) {
    if (metrics.recentSessions.isEmpty()) return

    Column(modifier = Modifier.padding(vertical = 12.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.History, contentDescription = null, tint = DashPurplePrimary, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("RECENT SESSIONS", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = DashTextDark)
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                metrics.recentSessions.take(5).forEachIndexed { index, session ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = session.topicName,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = DashTextDark,
                                maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault()).format(java.util.Date(session.completedDateMs)),
                                fontSize = 12.sp,
                                color = DashTextGray
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Card(
                            colors = CardDefaults.cardColors(containerColor = DashPurplePrimary.copy(alpha = 0.1f)),
                            shape = RoundedCornerShape(8.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                        ) {
                            Text(
                                text = "${session.durationMs / 60000}m",
                                color = DashPurplePrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    if (index < minOf(metrics.recentSessions.size, 5) - 1) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                    }
                }
            }
        }
    }
}
