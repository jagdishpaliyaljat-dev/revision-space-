package com.example.ui.screens.revision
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

import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.testTag
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Coffee
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.LibraryBooks
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.navigation.toRoute
import com.example.data.FocusSettings
import com.example.data.Chapter
import com.example.viewmodel.RevisionViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

val FocusBgLight: Color
    @Composable get() = MaterialTheme.colorScheme.background
val FocusPurple = Color(0xFF0E5A46)
val FocusPurpleLight: Color
    @Composable get() = MaterialTheme.colorScheme.primaryContainer
val FocusTextDark: Color
    @Composable get() = MaterialTheme.colorScheme.onSurface
val FocusTextGray: Color
    @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant

@Composable
fun TimerScreenWrapper(viewModel: RevisionViewModel, navController: NavController, backStackEntry: NavBackStackEntry) {
    val route = backStackEntry.toRoute<TimerRoute>()
    TimerScreen(
        viewModel = viewModel,
        navController = navController,
        topicId = route.topicId,
        isRevision = route.isRevision,
        subjectId = route.subjectId,
        subjectName = route.subjectName,
        chapterId = route.chapterId,
        chapterName = route.chapterName,
        onSessionComplete = { elapsedMins, topicsRev, coins ->
            navController.navigate(SessionCompleteRoute(elapsedMins, topicsRev, coins)) {
                popUpTo(TimerRoute(route.topicId, route.isRevision, route.subjectId, route.subjectName, route.chapterId, route.chapterName)) { inclusive = true }
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimerScreen(
    viewModel: RevisionViewModel, 
    navController: NavController, 
    topicId: String, 
    isRevision: Boolean,
    subjectId: String = "",
    subjectName: String = "",
    chapterId: String = "",
    chapterName: String = "",
    onSessionComplete: (Int, Int, Int) -> Unit
) {
    val globalConfig by viewModel.globalConfig.collectAsStateWithLifecycle()
    var showTopicSelectionSheet by remember { mutableStateOf(false) }
    
    val activeSavedTopicId by viewModel.activeTimerTopicId.collectAsStateWithLifecycle()
    val activeSavedChapterId by viewModel.activeTimerChapterId.collectAsStateWithLifecycle()
    val activeSavedChapterName by viewModel.activeTimerChapterName.collectAsStateWithLifecycle()
    val activeSavedSubjectId by viewModel.activeTimerSubjectId.collectAsStateWithLifecycle()
    val activeSavedSubjectName by viewModel.activeTimerSubjectName.collectAsStateWithLifecycle()
    val useActiveSession = (viewModel.isTimerRunning.value || viewModel.timerElapsedMs.value > 0) &&
        (topicId.isEmpty() || topicId == activeSavedTopicId)
    val effectiveTopicId = if (topicId.isNotEmpty()) topicId else activeSavedTopicId

    var currentSubjectId by remember(topicId, subjectId) {
        mutableStateOf(if (useActiveSession) activeSavedSubjectId.ifEmpty { subjectId } else subjectId)
    }
    var currentSubjectName by remember(topicId, subjectName) {
        mutableStateOf(if (useActiveSession) activeSavedSubjectName.ifEmpty { subjectName } else subjectName)
    }
    var currentChapterId by remember(topicId, chapterId) {
        mutableStateOf(if (useActiveSession) activeSavedChapterId.ifEmpty { chapterId } else chapterId)
    }
    var currentChapterName by remember(topicId, chapterName) {
        mutableStateOf(if (useActiveSession) activeSavedChapterName.ifEmpty { chapterName } else chapterName)
    }

    val allTopics by viewModel.allTopicsWithDetails.collectAsStateWithLifecycle()
    val allChapters by viewModel.allChapters.collectAsStateWithLifecycle(emptyList())
    val allSubjects by viewModel.allSubjects.collectAsStateWithLifecycle(emptyList())

    LaunchedEffect(effectiveTopicId, allTopics) {
        if (effectiveTopicId.isNotEmpty()) {
            val topicItem = allTopics.find { it.topicId == effectiveTopicId }
            if (topicItem != null) {
                if (currentSubjectId.isEmpty()) currentSubjectId = topicItem.subjectId
                if (currentSubjectName.isEmpty()) currentSubjectName = topicItem.subjectName
                if (currentChapterId.isEmpty()) currentChapterId = topicItem.chapterId
                if (currentChapterName.isEmpty()) currentChapterName = topicItem.chapterName
            }
        }
    }

    val userProfile by viewModel.currentUserProfile.collectAsStateWithLifecycle()
    val settings = userProfile?.focusSettings ?: FocusSettings()

    val isRunning by viewModel.isTimerRunning.collectAsStateWithLifecycle()
    val isPaused by viewModel.isPaused.collectAsStateWithLifecycle()
    var isSavingCompletion by remember { mutableStateOf(false) }

    // Real-time fallback ticker if ForegroundService does not tick (e.g. background restriction or test environment)
    LaunchedEffect(isRunning, isPaused) {
        while (isRunning && !isPaused) {
            val before = viewModel.timerElapsedMs.value
            kotlinx.coroutines.delay(1000L)
            if (viewModel.isTimerRunning.value && !viewModel.isPaused.value && viewModel.timerElapsedMs.value == before) {
                viewModel.timerElapsedMs.value = before + 1000L
            }
        }
    }

    LaunchedEffect(isRunning, settings.ambientSound, settings.soundEnabled) {
        AmbientSoundPlayer.setSound(settings.ambientSound)
        if (isRunning && settings.soundEnabled && settings.ambientSound != "None") {
            AmbientSoundPlayer.play()
        } else {
            AmbientSoundPlayer.stop()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            AmbientSoundPlayer.stop()
        }
    }

    val elapsedMs by viewModel.timerElapsedMs.collectAsStateWithLifecycle()
    val sessionCount by viewModel.activeTimerSessionCount.collectAsStateWithLifecycle()
    
    // Save indicator state variables
    var isSavingMode by remember { mutableStateOf(false) }
    var saveSuccess by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    val coroutineScope = rememberCoroutineScope()

    val currentSessionTypeState by viewModel.currentSessionType.collectAsStateWithLifecycle()
    val isCompletedState by viewModel.isCompleted.collectAsStateWithLifecycle()
    val hasShownCompletionDialogState by viewModel.hasShownCompletionDialog.collectAsStateWithLifecycle()

    // Dynamically retrieve stored study mode settings
    val activeMode = settings.selectedStudyMode
    val isRevisionActive = activeMode == "Revision Mode"

    // Configuration for focus session based on active mode or break mode
    val focusDurationMins = if (currentSessionTypeState == "Break") {
        settings.shortBreakDuration
    } else {
        when (activeMode) {
            "Study Mode" -> settings.studyModeDurationMins
            "Revision Mode" -> settings.revisionModeDurationMins
            "Practice Mode" -> settings.practiceModeDurationMins
            "Mock Test Mode" -> settings.mockTestModeDurationMins
            "Writing Practice Mode" -> settings.writingPracticeModeDurationMins
            else -> 45
        }
    }
    
    val focusMs = focusDurationMins * 60 * 1000L
    val progress = if (focusMs > 0) (elapsedMs.toFloat() / focusMs).coerceIn(0f, 1f) else 0f

    // ----- Today's focus stats (shared by goal card + summary card) -----
    val logs by viewModel.allStudyLogs.collectAsStateWithLifecycle()
    val chaptersList by viewModel.allChapters.collectAsStateWithLifecycle(emptyList())
    val testsList by viewModel.allSubjectTests.collectAsStateWithLifecycle(emptyList())

    val startOfToday = java.util.Calendar.getInstance().apply {
        set(java.util.Calendar.HOUR_OF_DAY, 0)
        set(java.util.Calendar.MINUTE, 0)
        set(java.util.Calendar.SECOND, 0)
        set(java.util.Calendar.MILLISECOND, 0)
    }.timeInMillis
    val todayStr = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())
    val todayLog = logs.find { it.dateString == todayStr }
    val todayStudyTimeMs = (todayLog?.studyTimeMs ?: 0L) + (todayLog?.revisionTimeMs ?: 0L)

    val totalTodayMins = kotlin.math.ceil(todayStudyTimeMs / 60000.0).toInt()
    val hToday = totalTodayMins / 60
    val mToday = totalTodayMins % 60
    val todayStudyTimeStr = if (hToday > 0) "${hToday}h ${mToday}m" else "${mToday}m"

    val focusSessionsToday = todayLog?.focusSessions ?: 0
    val chaptersCompletedToday = chaptersList.count { (it.firstStudyDateMs ?: 0L) >= startOfToday }

    val totalObtained = testsList.sumOf { it.marksObtained.toDouble() }
    val totalMax = testsList.sumOf { it.totalMarks.toDouble() }
    val accuracyValue = if (totalMax > 0.0) "${(totalObtained / totalMax * 100).toInt()}%" else "--"

    var showSettingsSheet by remember { mutableStateOf(false) }
    var showAmbientSoundSheet by remember { mutableStateOf(false) }

    // Save selected mode both locally and to Firebase Firestore
    val changeMode: (String) -> Unit = { targetMode ->
        if (!isSavingMode) {
            coroutineScope.launch {
                try {
                    isSavingMode = true
                    errorMessage = ""
                    userProfile?.let { profile ->
                        val updatedSettings = settings.copy(
                            selectedStudyMode = targetMode,
                            lastUsedMode = targetMode,
                            focusDuration = when (targetMode) {
                                "Study Mode" -> settings.studyModeDurationMins
                                "Revision Mode" -> settings.revisionModeDurationMins
                                "Practice Mode" -> settings.practiceModeDurationMins
                                "Mock Test Mode" -> settings.mockTestModeDurationMins
                                "Writing Practice Mode" -> settings.writingPracticeModeDurationMins
                                else -> 45
                            }
                        )
                        viewModel.updateUserProfile(profile.copy(focusSettings = updatedSettings))
                    }
                    delay(500) // Premium feel validation delay
                    isSavingMode = false
                    saveSuccess = true
                    delay(1200)
                    saveSuccess = false
                } catch (e: Exception) {
                    isSavingMode = false
                    errorMessage = "Firestore Sync Error"
                    delay(1500)
                    errorMessage = ""
                }
            }
        }
    }

    // NEW: quick duration presets use the exact same profile-update path as settings.
    val updateActiveDuration: (Int) -> Unit = { mins ->
        userProfile?.let { profile ->
            val updated = settings.copy(
                focusDuration = mins,
                studyModeDurationMins = if (activeMode == "Study Mode") mins else settings.studyModeDurationMins,
                revisionModeDurationMins = if (activeMode == "Revision Mode") mins else settings.revisionModeDurationMins,
                practiceModeDurationMins = if (activeMode == "Practice Mode") mins else settings.practiceModeDurationMins,
                mockTestModeDurationMins = if (activeMode == "Mock Test Mode") mins else settings.mockTestModeDurationMins,
                writingPracticeModeDurationMins = if (activeMode == "Writing Practice Mode") mins else settings.writingPracticeModeDurationMins
            )
            viewModel.updateUserProfile(profile.copy(focusSettings = updated))
        }
    }

    val showDialog = isCompletedState && !hasShownCompletionDialogState && 
        ((currentSessionTypeState == "Focus" && !settings.autoStartBreak) || 
         (currentSessionTypeState == "Break" && !settings.autoStartFocus))

    if (showDialog) {
        AlertDialog(
            onDismissRequest = {
                viewModel.hasShownCompletionDialog.value = true
                viewModel.isCompleted.value = false
                viewModel.cancelCompletionNotification()
            },
            title = {
                Text(
                    text = if (currentSessionTypeState == "Break") "Break Completed" else "Session Completed",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = FocusTextDark
                )
            },
            text = {
                Text(
                    text = if (currentSessionTypeState == "Break") {
                        "Your break has ended. Ready to start your next focus session?"
                    } else {
                        "Your focus session has ended. What would you like to do next?"
                    },
                    fontSize = 15.sp,
                    color = FocusTextGray
                )
            },
            confirmButton = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (currentSessionTypeState == "Break") {
                        Button(
                            onClick = {
                                viewModel.hasShownCompletionDialog.value = true
                                viewModel.isCompleted.value = false
                                viewModel.cancelCompletionNotification()
                                viewModel.startTimer(
                                    chapterId = currentChapterId,
                                    subjectId = currentSubjectId,
                                    subjectName = currentSubjectName,
                                    chapterName = currentChapterName
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Start Focus Session", fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Button(
                            onClick = {
                                viewModel.hasShownCompletionDialog.value = true
                                viewModel.isCompleted.value = false
                                viewModel.cancelCompletionNotification()
                                val breakDuration = settings.shortBreakDuration
                                viewModel.startBreakTimer(breakDuration)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Start Break", fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                viewModel.hasShownCompletionDialog.value = true
                                viewModel.isCompleted.value = false
                                viewModel.cancelCompletionNotification()
                                viewModel.incrementSessionCount()
                                viewModel.startTimer(
                                    chapterId = currentChapterId,
                                    subjectId = currentSubjectId,
                                    subjectName = currentSubjectName,
                                    chapterName = currentChapterName
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Next Session", fontWeight = FontWeight.Bold)
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            viewModel.hasShownCompletionDialog.value = true
                            viewModel.isCompleted.value = false
                            viewModel.cancelCompletionNotification()
                            viewModel.resetTimer()
                        },
                        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = FocusTextDark)
                    ) {
                        Text("Close", fontWeight = FontWeight.Bold)
                    }
                }
            }
        )
    }

    if (showTopicSelectionSheet) {
        ChapterSelectionBottomSheet(
            allSubjects = allSubjects,
            allChapters = allChapters,
            onChapterSelected = { subject, chapter ->
                currentSubjectId = subject.id
                currentSubjectName = subject.name
                currentChapterId = chapter.id
                currentChapterName = chapter.name
                showTopicSelectionSheet = false
            },
            onDismiss = { showTopicSelectionSheet = false }
        )
    }

    if (showSettingsSheet) {
        FocusSettingsBottomSheet(
            currentSettings = settings,
            activeMode = activeMode,
            onDismiss = { showSettingsSheet = false },
            onSave = { updatedSettings ->
                userProfile?.let {
                    viewModel.updateUserProfile(it.copy(focusSettings = updatedSettings))
                }
                showSettingsSheet = false
            }
        )
    }

    if (showAmbientSoundSheet) {
        AmbientSoundBottomSheet(
            currentSound = settings.ambientSound,
            onDismiss = { showAmbientSoundSheet = false },
            onSelect = { newSound ->
                userProfile?.let {
                    val newSettings = settings.copy(ambientSound = newSound, soundEnabled = true)
                    viewModel.updateUserProfile(it.copy(focusSettings = newSettings))
                }
                showAmbientSoundSheet = false
            }
        )
    }

    var showStopDialog by remember { mutableStateOf(false) }

    val statusLabel = when (activeMode) {
        "Study Mode" -> "STUDYING"
        "Revision Mode" -> "REVISING"
        "Practice Mode" -> "PRACTICING"
        "Mock Test Mode" -> "TESTING"
        "Writing Practice Mode" -> "WRITING"
        else -> "FOCUSING"
    }
    val isBreakSession = currentSessionTypeState == "Break"

    val isSessionActive = isRunning || isPaused || elapsedMs > 0L
    val hasChapterSelected = currentChapterId.isNotEmpty() || effectiveTopicId.isNotEmpty()
    val liveStatusText = when {
        isBreakSession && isPaused -> "BREAK PAUSED"
        isBreakSession -> "BREAK"
        isPaused -> "PAUSED"
        isRunning -> statusLabel
        else -> "READY"
    }
    val liveDotColor = when {
        isBreakSession || isPaused -> com.example.ui.theme.AppPalette.warning
        isRunning -> com.example.ui.theme.AppPalette.signal
        else -> com.example.ui.theme.AppPalette.mutedLight
    }
    val isAmbientActive = settings.soundEnabled && settings.ambientSound != "None"

    Scaffold(
        containerColor = com.example.ui.theme.AppPalette.canvas,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = com.example.ui.theme.AppPalette.canvas,
                    scrolledContainerColor = com.example.ui.theme.AppPalette.canvas
                ),
                navigationIcon = {
                    val appDrawer = LocalAppDrawer.current
                    val openedFromTopic = topicId.isNotEmpty()
                    IconButton(
                        onClick = {
                            if (openedFromTopic) navController.popBackStack() else appDrawer.open()
                        },
                        modifier = Modifier
                            .padding(start = 18.dp)
                            .size(40.dp)
                            .background(com.example.ui.theme.AppPalette.surface, RoundedCornerShape(13.dp))
                            .border(com.example.ui.theme.AppBorder.hairline, com.example.ui.theme.AppPalette.line, RoundedCornerShape(13.dp))
                    ) {
                        Icon(
                            imageVector = if (openedFromTopic) Icons.Default.ArrowBack else Icons.Default.Menu,
                            contentDescription = if (openedFromTopic) "Back" else "Menu",
                            tint = com.example.ui.theme.AppPalette.ink,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                },
                title = {
                    Text(
                        text = "Focus",
                        style = MaterialTheme.typography.headlineMedium,
                        color = com.example.ui.theme.AppPalette.ink,
                        modifier = Modifier.padding(start = 6.dp)
                    )
                },
                actions = {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(
                                if (isAmbientActive) com.example.ui.theme.AppPalette.accentSoft
                                else com.example.ui.theme.AppPalette.surface
                            )
                            .border(
                                com.example.ui.theme.AppBorder.hairline,
                                if (isAmbientActive) com.example.ui.theme.AppPalette.accent.copy(alpha = 0.35f)
                                else com.example.ui.theme.AppPalette.line,
                                RoundedCornerShape(13.dp)
                            )
                            .clickable { showAmbientSoundSheet = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.MusicNote,
                            contentDescription = "Music",
                            tint = if (isAmbientActive) com.example.ui.theme.AppPalette.accent else com.example.ui.theme.AppPalette.inkSoft,
                            modifier = Modifier.size(19.dp)
                        )
                        if (isAmbientActive) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(7.dp)
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(com.example.ui.theme.AppPalette.signal)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .padding(end = 22.dp)
                            .size(40.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(com.example.ui.theme.AppPalette.surface)
                            .border(com.example.ui.theme.AppBorder.hairline, com.example.ui.theme.AppPalette.line, RoundedCornerShape(13.dp))
                            .clickable { showSettingsSheet = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = "Settings",
                            tint = com.example.ui.theme.AppPalette.ink,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = com.example.ui.theme.AppSpacing.screenHorizontal),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(6.dp))

            // ---------- 1. CHAPTER CONTEXT PILL ----------
            com.example.ui.theme.AppSurfaceCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(enabled = !isRunning) { showTopicSelectionSheet = true },
                cornerRadius = 18.dp,
                containerColor = com.example.ui.theme.AppPalette.surface,
                borderColor = if (hasChapterSelected) com.example.ui.theme.AppPalette.line else com.example.ui.theme.AppPalette.accent.copy(alpha = 0.35f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(
                                if (hasChapterSelected) com.example.ui.theme.AppPalette.accentSoft
                                else com.example.ui.theme.AppPalette.canvasAlt
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.MenuBook,
                            contentDescription = null,
                            tint = if (hasChapterSelected) com.example.ui.theme.AppPalette.accent else com.example.ui.theme.AppPalette.inkSoft,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (currentChapterName.isNotEmpty()) currentChapterName else "Choose a chapter",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = com.example.ui.theme.AppPalette.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(1.dp))
                        Text(
                            text = when {
                                currentSubjectName.isNotEmpty() -> currentSubjectName
                                hasChapterSelected -> activeMode.replace(" Mode", "")
                                else -> "Tap to pick a chapter before starting"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = com.example.ui.theme.AppPalette.muted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        tint = if (!isRunning) com.example.ui.theme.AppPalette.muted else com.example.ui.theme.AppPalette.mutedLight,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // ---------- 2. CALM SEGMENTED MODE SWITCHER ----------
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(com.example.ui.theme.AppRadius.pill))
                    .background(com.example.ui.theme.AppPalette.canvasAlt)
                    .padding(4.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val modeOptions = listOf(
                    "Study Mode",
                    "Revision Mode",
                    "Practice Mode",
                    "Mock Test Mode",
                    "Writing Practice Mode"
                )
                modeOptions.forEach { mode ->
                    ModePill(
                        label = mode.replace(" Mode", ""),
                        selected = mode == activeMode,
                        enabled = !isSavingMode && !isRunning && !isPaused,
                        onClick = { changeMode(mode) }
                    )
                }
            }

            AnimatedVisibility(
                visible = isSavingMode || saveSuccess || errorMessage.isNotEmpty(),
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Row(
                    modifier = Modifier.padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    if (saveSuccess) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = com.example.ui.theme.AppPalette.signal,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                    Text(
                        text = when {
                            errorMessage.isNotEmpty() -> errorMessage
                            isSavingMode -> "Saving mode..."
                            else -> "Mode saved"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = if (errorMessage.isNotEmpty()) com.example.ui.theme.AppPalette.danger else com.example.ui.theme.AppPalette.muted
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // ---------- 3. SESSION PROGRESS DOTS ----------
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                val currentSession = sessionCount.coerceIn(1, 4)
                for (i in 1..4) {
                    Box(
                        modifier = Modifier
                            .width(if (i == currentSession) 24.dp else 10.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(com.example.ui.theme.AppRadius.pill))
                            .background(
                                if (i <= currentSession) com.example.ui.theme.AppPalette.accent
                                else com.example.ui.theme.AppPalette.line
                            )
                    )
                    if (i < 4) Spacer(modifier = Modifier.width(5.dp))
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "SESSION $currentSession OF 4",
                    style = MaterialTheme.typography.labelSmall,
                    color = com.example.ui.theme.AppPalette.muted
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // ---------- 4. HERO TIMER STAGE ----------
            val auraTransition = rememberInfiniteTransition(label = "timer_aura_pulse")
            val auraScale by auraTransition.animateFloat(
                initialValue = 1f,
                targetValue = if (isRunning && !isPaused) 1.035f else 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "aura_scale"
            )
            val smoothProgress by animateFloatAsState(
                targetValue = progress,
                animationSpec = tween(durationMillis = 450, easing = FastOutSlowInEasing),
                label = "timer_ring_progress"
            )

            Box(
                modifier = Modifier.size(276.dp),
                contentAlignment = Alignment.Center
            ) {
                com.example.ui.theme.ConcentricAura(
                    modifier = Modifier
                        .size(276.dp)
                        .graphicsLayer {
                            scaleX = auraScale
                            scaleY = auraScale
                        },
                    ringCount = 3,
                    ringColor = com.example.ui.theme.AppPalette.line,
                    innerRadiusFraction = 0.39f,
                    stepRadiusFraction = 0.065f,
                    alphaStep = 0.16f
                )
                Box(
                    modifier = Modifier.size(236.dp),
                    contentAlignment = Alignment.Center
                ) {
                    PremiumTimerRing(
                        progress = smoothProgress,
                        isBreak = isBreakSession,
                        modifier = Modifier.fillMaxSize()
                    )

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        // Calm status pill
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(com.example.ui.theme.AppRadius.pill))
                                .background(
                                    when {
                                        isBreakSession || isPaused -> com.example.ui.theme.AppPalette.warningSoft
                                        isRunning -> com.example.ui.theme.AppPalette.accentSoft
                                        else -> com.example.ui.theme.AppPalette.canvasAlt
                                    }
                                )
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(liveDotColor)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = liveStatusText,
                                style = MaterialTheme.typography.labelSmall,
                                color = when {
                                    isBreakSession || isPaused -> com.example.ui.theme.AppPalette.warning
                                    isRunning -> com.example.ui.theme.AppPalette.accentDeep
                                    else -> com.example.ui.theme.AppPalette.inkSoft
                                }
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        val remainingMs = (focusMs - elapsedMs).coerceAtLeast(0L)
                        val minsLeft = (remainingMs / 1000) / 60
                        val secsLeft = (remainingMs / 1000) % 60
                        Text(
                            text = String.format("%02d:%02d", minsLeft, secsLeft),
                            fontFamily = com.example.ui.theme.Fraunces,
                            fontWeight = FontWeight.Light,
                            fontSize = 60.sp,
                            lineHeight = 62.sp,
                            color = com.example.ui.theme.AppPalette.ink,
                            letterSpacing = (-1.6).sp,
                            style = MaterialTheme.typography.displayLarge.copy(fontFeatureSettings = "tnum")
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        val elapsedM = (elapsedMs / 1000) / 60
                        val elapsedS = (elapsedMs / 1000) % 60
                        Text(
                            text = String.format("Elapsed %02d:%02d", elapsedM, elapsedS),
                            style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                            color = com.example.ui.theme.AppPalette.muted,
                            modifier = Modifier.testTag("timer_elapsed_text")
                        )

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$focusDurationMins min target",
                            style = MaterialTheme.typography.labelMedium,
                            color = com.example.ui.theme.AppPalette.mutedLight
                        )
                    }
                }
            }

            // ---------- 5. QUICK DURATION PRESETS (visible above fold before starting) ----------
            AnimatedVisibility(
                visible = !isRunning && !isPaused && !isBreakSession,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(15, 25, 45, 60, 90).forEach { mins ->
                        val isSelected = mins == focusDurationMins
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                                .clip(RoundedCornerShape(com.example.ui.theme.AppRadius.pill))
                                .background(
                                    if (isSelected) com.example.ui.theme.AppPalette.ink
                                    else com.example.ui.theme.AppPalette.surface
                                )
                                .border(
                                    com.example.ui.theme.AppBorder.hairline,
                                    if (isSelected) com.example.ui.theme.AppPalette.ink
                                    else com.example.ui.theme.AppPalette.line,
                                    RoundedCornerShape(com.example.ui.theme.AppRadius.pill)
                                )
                                .clickable { updateActiveDuration(mins) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${mins}m",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = if (isSelected) com.example.ui.theme.AppPalette.surface else com.example.ui.theme.AppPalette.inkSoft,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            // ---------- 6. PRIMARY CONTROLS ----------
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val controlsEnabled = hasChapterSelected && !isSavingCompletion

                // Stop / Back
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    val stopClickable = !isSavingCompletion
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(com.example.ui.theme.AppPalette.surface)
                            .border(com.example.ui.theme.AppBorder.hairline, com.example.ui.theme.AppPalette.line, CircleShape)
                            .clickable(enabled = stopClickable) {
                                if (elapsedMs > 0 || isRunning || isPaused) showStopDialog = true else navController.popBackStack()
                            }
                            .testTag("timer_stop_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isSessionActive) Icons.Default.Stop else Icons.Default.ArrowBack,
                            contentDescription = "Stop",
                            tint = if (stopClickable) com.example.ui.theme.AppPalette.ink else com.example.ui.theme.AppPalette.mutedLight,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (isSessionActive) "End" else "Back",
                        style = MaterialTheme.typography.labelMedium,
                        color = com.example.ui.theme.AppPalette.muted
                    )
                }

                Spacer(modifier = Modifier.width(30.dp))

                // Play / Pause primary CTA (never looks dead/broken when chapter is unselected)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    val primaryBg = when {
                        isRunning && !isPaused -> com.example.ui.theme.AppPalette.accent
                        else -> com.example.ui.theme.AppPalette.ink
                    }
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                            .background(primaryBg)
                            .clickable(enabled = !isSavingCompletion) {
                                if (!hasChapterSelected) {
                                    showTopicSelectionSheet = true
                                } else if (isRunning && !isPaused) {
                                    viewModel.pauseTimer()
                                } else if (isPaused) {
                                    viewModel.resumeTimer()
                                } else {
                                    viewModel.startTimer(
                                        chapterId = currentChapterId,
                                        subjectId = currentSubjectId,
                                        subjectName = currentSubjectName,
                                        chapterName = currentChapterName,
                                        topicId = effectiveTopicId
                                    )
                                }
                            }
                            .testTag("timer_play_pause_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = when {
                                !hasChapterSelected -> Icons.Outlined.MenuBook
                                isRunning && !isPaused -> Icons.Default.Pause
                                else -> Icons.Default.PlayArrow
                            },
                            contentDescription = if (isRunning && !isPaused) "Pause" else "Start or Resume",
                            tint = com.example.ui.theme.AppPalette.surface,
                            modifier = Modifier.size(if (!hasChapterSelected) 28.dp else 36.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = when {
                            !hasChapterSelected -> "Pick Chapter"
                            isRunning && !isPaused -> "Pause"
                            isPaused || elapsedMs > 0 -> "Resume"
                            else -> "Start"
                        },
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = com.example.ui.theme.AppPalette.ink
                    )
                }

                Spacer(modifier = Modifier.width(30.dp))

                // Skip
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    val skipClickable = controlsEnabled
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .alpha(if (skipClickable) 1f else 0.45f)
                            .background(com.example.ui.theme.AppPalette.surface)
                            .border(com.example.ui.theme.AppBorder.hairline, com.example.ui.theme.AppPalette.line, CircleShape)
                            .clickable(enabled = skipClickable) {
                                viewModel.skipSession(
                                    chapterId = currentChapterId,
                                    elapsedMs = elapsedMs,
                                    focusMs = focusMs,
                                    isRevisionActive = isRevisionActive,
                                    subjectId = currentSubjectId,
                                    subjectName = currentSubjectName,
                                    chapterName = currentChapterName
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.SkipNext,
                            contentDescription = "Skip",
                            tint = if (skipClickable) com.example.ui.theme.AppPalette.ink else com.example.ui.theme.AppPalette.muted,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Skip",
                        style = MaterialTheme.typography.labelMedium,
                        color = com.example.ui.theme.AppPalette.muted
                    )
                }
            }

            // ---------- 7. STOP DIALOG (logic & testTags unchanged) ----------
            if (showStopDialog) {
                AlertDialog(
                    containerColor = com.example.ui.theme.AppPalette.surface,
                    shape = RoundedCornerShape(com.example.ui.theme.AppRadius.card),
                    onDismissRequest = { showStopDialog = false },
                    title = {
                        Text(
                            "End Study Session?",
                            style = MaterialTheme.typography.headlineSmall,
                            color = com.example.ui.theme.AppPalette.ink
                        )
                    },
                    text = {
                        Text(
                            "Would you like to save and complete this revision session, or discard it without changing your revision count?",
                            style = MaterialTheme.typography.bodyMedium,
                            color = com.example.ui.theme.AppPalette.muted
                        )
                    },
                    confirmButton = {
                        TextButton(
                            enabled = !isSavingCompletion,
                            onClick = {
                                if (isSavingCompletion) return@TextButton
                                isSavingCompletion = true
                                showStopDialog = false
                                viewModel.pauseTimer()
                                val actualElapsedMs = if (elapsedMs > focusMs && focusMs > 0) focusMs else elapsedMs.coerceAtLeast(60000L)
                                val mins = kotlin.math.ceil(actualElapsedMs / 60000.0).toInt().coerceAtLeast(1)
                                coroutineScope.launch {
                                    try {
                                        val earnedBaseCoins = (mins * globalConfig.coinsPerBaselineTime) / maxOf(1, globalConfig.activeTimeBaselineMinutes)
                                        if (effectiveTopicId.isNotEmpty()) {
                                            val saved = viewModel.completeTopicTimerSessionSuspend(effectiveTopicId, actualElapsedMs)
                                            if (!saved) {
                                                android.widget.Toast.makeText(
                                                    navController.context,
                                                    "Could not save session. Please try again.",
                                                    android.widget.Toast.LENGTH_SHORT
                                                ).show()
                                                return@launch
                                            }
                                            if (earnedBaseCoins > 0) {
                                                val sessionId = "topic_${viewModel.activeTimerSessionId.value.ifEmpty { java.util.UUID.randomUUID().toString() }}"
                                                viewModel.awardCoins(earnedBaseCoins, "Study Session (${mins} mins)", sessionId)
                                            }
                                        } else {
                                            viewModel.savePomodoroSession("Completed", actualElapsedMs, true, "Focus", recordUnlinkedStudyTime = true)
                                            viewModel.resetTimer()
                                        }
                                        onSessionComplete(mins, 1, earnedBaseCoins)
                                    } finally {
                                        isSavingCompletion = false
                                    }
                                }
                            },
                            modifier = Modifier.testTag("confirm_complete_session_button")
                        ) {
                            Text("Complete & Save", color = com.example.ui.theme.AppPalette.accent, fontWeight = FontWeight.SemiBold)
                        }
                    },
                    dismissButton = {
                        Row {
                            TextButton(
                                onClick = {
                                    showStopDialog = false
                                    viewModel.resetTimer()
                                    navController.popBackStack()
                                },
                                modifier = Modifier.testTag("discard_session_button")
                            ) {
                                Text("Discard", color = com.example.ui.theme.AppPalette.danger)
                            }
                            TextButton(onClick = { showStopDialog = false }) {
                                Text("Cancel", color = com.example.ui.theme.AppPalette.muted)
                            }
                        }
                    }
                )
            }

            // ---------- 8. COMPLETE & SAVE BUTTON (topic-linked sessions) ----------
            if (effectiveTopicId.isNotEmpty()) {
                Spacer(modifier = Modifier.height(22.dp))
                Button(
                    onClick = {
                        if (isSavingCompletion) return@Button
                        if (elapsedMs <= 0L) {
                            android.widget.Toast.makeText(
                                navController.context,
                                "Start the timer before completing this session.",
                                android.widget.Toast.LENGTH_SHORT
                            ).show()
                            return@Button
                        }
                        isSavingCompletion = true
                        viewModel.pauseTimer()
                        val actualElapsedMs = elapsedMs
                        coroutineScope.launch {
                            try {
                                val saved = viewModel.completeTopicTimerSessionSuspend(effectiveTopicId, actualElapsedMs)
                                if (saved) {
                                    android.widget.Toast.makeText(
                                        navController.context,
                                        "Revision completed and saved!",
                                        android.widget.Toast.LENGTH_SHORT
                                    ).show()
                                    navController.popBackStack()
                                }
                            } finally {
                                isSavingCompletion = false
                            }
                        }
                    },
                    enabled = !isSavingCompletion,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("complete_session_button"),
                    shape = RoundedCornerShape(com.example.ui.theme.AppRadius.button),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = com.example.ui.theme.AppPalette.accent,
                        contentColor = com.example.ui.theme.AppPalette.surface
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isSavingCompletion) "Saving..." else "Complete & save",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // ---------- 9. AMBIENT SOUND STRIP ----------
            com.example.ui.theme.AppSurfaceCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(com.example.ui.theme.AppRadius.cardCompact))
                    .clickable { showAmbientSoundSheet = true },
                cornerRadius = com.example.ui.theme.AppRadius.cardCompact,
                containerColor = com.example.ui.theme.AppPalette.surface,
                borderColor = com.example.ui.theme.AppPalette.line
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    com.example.ui.theme.AppIconBadge(
                        icon = if (isAmbientActive) Icons.Outlined.MusicNote else Icons.Default.VolumeOff,
                        tint = if (isAmbientActive) com.example.ui.theme.AppPalette.accent else com.example.ui.theme.AppPalette.inkSoft,
                        backgroundColor = if (isAmbientActive) com.example.ui.theme.AppPalette.accentSoft else com.example.ui.theme.AppPalette.canvasAlt,
                        size = 38.dp,
                        iconSize = 18.dp,
                        cornerRadius = 11.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Ambient sound",
                            style = MaterialTheme.typography.titleSmall,
                            color = com.example.ui.theme.AppPalette.ink
                        )
                        Text(
                            text = if (!isAmbientActive) "Off · Silent studio" else settings.ambientSound,
                            style = MaterialTheme.typography.bodySmall,
                            color = com.example.ui.theme.AppPalette.muted
                        )
                    }
                    Text(
                        text = if (isAmbientActive) "Change" else "On",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = com.example.ui.theme.AppPalette.accent
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowRight,
                        contentDescription = null,
                        tint = com.example.ui.theme.AppPalette.mutedLight,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // ---------- 10. TODAY'S PROGRESS (clean 2x2 hairline grid) ----------
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    com.example.ui.theme.Eyebrow(text = "Today", color = com.example.ui.theme.AppPalette.muted)
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { navController.navigate(AnalyticsRoute) { popUpTo(DashboardRoute) } }
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Details",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = com.example.ui.theme.AppPalette.accent
                        )
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowRight,
                            contentDescription = null,
                            tint = com.example.ui.theme.AppPalette.accent,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }

                com.example.ui.theme.AppSurfaceCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = com.example.ui.theme.AppRadius.cardCompact,
                    containerColor = com.example.ui.theme.AppPalette.surface,
                    borderColor = com.example.ui.theme.AppPalette.line
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                    ) {
                        SummaryColumnItem(
                            title = "Study time",
                            value = todayStudyTimeStr,
                            modifier = Modifier.weight(1f)
                        )
                        Box(
                            modifier = Modifier
                                .width(com.example.ui.theme.AppBorder.hairline)
                                .fillMaxHeight()
                                .background(com.example.ui.theme.AppPalette.lineSoft)
                        )
                        SummaryColumnItem(
                            title = "Sessions",
                            value = "$focusSessionsToday",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    com.example.ui.theme.Hairline(color = com.example.ui.theme.AppPalette.lineSoft)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                    ) {
                        SummaryColumnItem(
                            title = "Chapters",
                            value = "$chaptersCompletedToday",
                            modifier = Modifier.weight(1f)
                        )
                        Box(
                            modifier = Modifier
                                .width(com.example.ui.theme.AppBorder.hairline)
                                .fillMaxHeight()
                                .background(com.example.ui.theme.AppPalette.lineSoft)
                        )
                        SummaryColumnItem(
                            title = "Accuracy",
                            value = accuracyValue,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // ---------- 11. ROTATING FOCUS TIP ----------
            FocusTipCard()

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun SummaryColumnItem(title: String, value: String, modifier: Modifier = Modifier) {
    Column(
        horizontalAlignment = Alignment.Start,
        modifier = modifier.padding(horizontal = 18.dp, vertical = 16.dp)
    ) {
        Text(
            text = value,
            fontFamily = com.example.ui.theme.Fraunces,
            fontWeight = FontWeight.Medium,
            fontSize = 22.sp,
            lineHeight = 25.sp,
            letterSpacing = (-0.4).sp,
            color = com.example.ui.theme.AppPalette.ink,
            style = MaterialTheme.typography.headlineSmall.copy(fontFeatureSettings = "tnum"),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodySmall,
            color = com.example.ui.theme.AppPalette.muted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FocusSettingsBottomSheet(
    currentSettings: FocusSettings,
    activeMode: String,
    onDismiss: () -> Unit,
    onSave: (FocusSettings) -> Unit
) {
    var draftSettings by remember { mutableStateOf(currentSettings.copy()) }

    val activeDuration = when (activeMode) {
        "Study Mode" -> draftSettings.studyModeDurationMins
        "Revision Mode" -> draftSettings.revisionModeDurationMins
        "Practice Mode" -> draftSettings.practiceModeDurationMins
        "Mock Test Mode" -> draftSettings.mockTestModeDurationMins
        "Writing Practice Mode" -> draftSettings.writingPracticeModeDurationMins
        else -> draftSettings.focusDuration
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.background,
        dragHandle = { BottomSheetDefaults.DragHandle(color = MaterialTheme.colorScheme.outlineVariant) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            // Premium sheet header
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Tune, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(19.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("Focus settings", fontWeight = FontWeight.SemiBold, fontSize = 19.sp, color = FocusTextDark)
                    Text("For $activeMode", fontSize = 11.sp, color = FocusTextGray)
                }
            }
            Spacer(modifier = Modifier.height(20.dp))

            // Focus duration
            SettingsSectionCard(title = "FOCUS DURATION", icon = Icons.Default.Timer) {
                DurationSelector(
                    options = listOf(5, 10, 15, 20, 25, 30, 45, 60, 90, 120, 180),
                    selected = activeDuration,
                    onSelect = { newDuration ->
                        draftSettings = when (activeMode) {
                            "Study Mode" -> draftSettings.copy(studyModeDurationMins = newDuration, focusDuration = newDuration)
                            "Revision Mode" -> draftSettings.copy(revisionModeDurationMins = newDuration, focusDuration = newDuration)
                            "Practice Mode" -> draftSettings.copy(practiceModeDurationMins = newDuration, focusDuration = newDuration)
                            "Mock Test Mode" -> draftSettings.copy(mockTestModeDurationMins = newDuration, focusDuration = newDuration)
                            "Writing Practice Mode" -> draftSettings.copy(writingPracticeModeDurationMins = newDuration, focusDuration = newDuration)
                            else -> draftSettings.copy(focusDuration = newDuration)
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Breaks
            SettingsSectionCard(title = "SHORT BREAK", icon = Icons.Outlined.Coffee) {
                DurationSelector(
                    options = listOf(1, 2, 3, 5, 10, 15, 20, 30),
                    selected = draftSettings.shortBreakDuration,
                    onSelect = { draftSettings = draftSettings.copy(shortBreakDuration = it) }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            SettingsSectionCard(title = "LONG BREAK", icon = Icons.Outlined.Eco) {
                DurationSelector(
                    options = listOf(5, 10, 15, 20, 30, 45, 60),
                    selected = draftSettings.longBreakDuration,
                    onSelect = { draftSettings = draftSettings.copy(longBreakDuration = it) }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Automation + feedback
            SettingsSectionCard(title = "AUTOMATION & FEEDBACK", icon = Icons.Default.Refresh) {
                SwitchSettingItem(
                    title = "Auto Start Focus",
                    subtitle = "Begin the next session automatically",
                    checked = draftSettings.autoStartFocus,
                    onCheckedChange = { draftSettings = draftSettings.copy(autoStartFocus = it) }
                )
                Spacer(modifier = Modifier.height(8.dp))
                SwitchSettingItem(
                    title = "Enable Vibration",
                    subtitle = "Haptic cue when a session ends",
                    checked = draftSettings.vibrationEnabled,
                    onCheckedChange = { draftSettings = draftSettings.copy(vibrationEnabled = it) }
                )
                Spacer(modifier = Modifier.height(8.dp))
                SwitchSettingItem(
                    title = "Completion Sound",
                    subtitle = "Alarm sound when a session ends (voice takes priority)",
                    checked = draftSettings.completionSoundEnabled,
                    onCheckedChange = { draftSettings = draftSettings.copy(completionSoundEnabled = it) }
                )
                Spacer(modifier = Modifier.height(8.dp))
                SwitchSettingItem(
                    title = "Voice Announcement",
                    subtitle = "Speak a message when a session ends",
                    checked = draftSettings.voiceAnnouncementEnabled,
                    onCheckedChange = { draftSettings = draftSettings.copy(voiceAnnouncementEnabled = it) }
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = { onSave(draftSettings) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(12.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
            ) {
                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Save preferences", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
            Spacer(modifier = Modifier.height(28.dp))
        }
    }
}

/** White card wrapper used by every section in the focus settings sheet. */
@Composable
private fun SettingsSectionCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(title, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.1.sp, color = FocusTextGray)
            }
            Spacer(modifier = Modifier.height(14.dp))
            content()
        }
    }
}

@Composable
fun DurationSelector(options: List<Int>, selected: Int, onSelect: (Int) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        items(options) { opt ->
            val isSelected = opt == selected
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent)
                    .border(
                        1.dp,
                        if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                        RoundedCornerShape(10.dp)
                    )
                    .clickable { onSelect(opt) }
                    .padding(horizontal = 14.dp, vertical = 9.dp)
            ) {
                Text(
                    "$opt m",
                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else FocusTextGray,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
fun SwitchSettingItem(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    subtitle: String = ""
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = FocusTextDark, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            if (subtitle.isNotEmpty()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(subtitle, color = FocusTextGray, fontSize = 11.sp)
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                checkedTrackColor = MaterialTheme.colorScheme.primary,
                uncheckedThumbColor = MaterialTheme.colorScheme.surface,
                uncheckedTrackColor = MaterialTheme.colorScheme.outlineVariant
            )
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AmbientSoundBottomSheet(
    currentSound: String,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit
) {
    val sounds = listOf("None", "White Noise", "Pink Noise", "Brown Noise")
    val soundDescriptions = listOf("Silent studio", "Steady, even hum", "Softer, warmer tone", "Deep, calming rumble")
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.background,
        dragHandle = { BottomSheetDefaults.DragHandle(color = MaterialTheme.colorScheme.outlineVariant) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.MusicNote, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(19.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("Ambient sound", fontWeight = FontWeight.SemiBold, fontSize = 19.sp, color = FocusTextDark)
                    Text("Background audio for deep work", fontSize = 11.sp, color = FocusTextGray)
                }
            }
            Spacer(modifier = Modifier.height(20.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    sounds.forEachIndexed { index, sound ->
                        val isSelected = currentSound == sound
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                                .border(
                                    1.dp,
                                    if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f) else Color.Transparent,
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable { onSelect(sound) }
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    if (sound == "None") Icons.Default.VolumeOff else Icons.Default.MusicNote,
                                    contentDescription = sound,
                                    tint = if (isSelected) MaterialTheme.colorScheme.onPrimary else FocusTextGray,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = sound,
                                    fontSize = 14.sp,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else FocusTextDark
                                )
                                Text(soundDescriptions[index], fontSize = 11.sp, color = FocusTextGray)
                            }
                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Check, contentDescription = "Selected", tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(13.dp))
                                }
                            }
                        }
                        if (index < sounds.lastIndex) Spacer(modifier = Modifier.height(4.dp))
                    }
                }
            }
            Spacer(modifier = Modifier.height(28.dp))
        }
    }
}

/* ============================================================================
   PREMIUM TIMER UI COMPONENTS
   Pure UI building blocks — no new data sources, no changes to timer logic.
   ============================================================================ */

/** Minimal watchmaker timer ring — hairline track, smooth accent arc, crisp leading tip dot. */
@Composable
private fun PremiumTimerRing(
    progress: Float,
    isBreak: Boolean,
    modifier: Modifier = Modifier
) {
    val accent = if (isBreak) com.example.ui.theme.AppPalette.warning else com.example.ui.theme.AppPalette.accent
    val trackColor = com.example.ui.theme.AppPalette.line
    val surfaceColor = com.example.ui.theme.AppPalette.surface
    Canvas(modifier = modifier) {
        val stroke = 7.dp.toPx()
        val radius = (size.minDimension - stroke - 4.dp.toPx()) / 2f
        val center = Offset(size.width / 2f, size.height / 2f)
        val arcTopLeft = Offset(center.x - radius, center.y - radius)
        val arcSize = Size(radius * 2f, radius * 2f)

        drawArc(
            color = trackColor,
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = arcTopLeft,
            size = arcSize,
            style = Stroke(width = stroke)
        )

        val clamped = progress.coerceIn(0f, 1f)
        val sweep = 360f * clamped
        if (sweep > 0.5f) {
            drawArc(
                color = accent,
                startAngle = -90f,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )

            // Crisp tip marker dot on the leading edge of the progress arc
            val angleRad = Math.toRadians((-90f + sweep).toDouble())
            val tipX = center.x + (radius * kotlin.math.cos(angleRad)).toFloat()
            val tipY = center.y + (radius * kotlin.math.sin(angleRad)).toFloat()
            drawCircle(
                color = surfaceColor,
                radius = stroke * 0.85f,
                center = Offset(tipX, tipY)
            )
            drawCircle(
                color = accent,
                radius = stroke * 0.55f,
                center = Offset(tipX, tipY)
            )
        }
    }
}

/** Crisp white active capsule inside the soft linen segmented mode bar. */
@Composable
private fun ModePill(
    label: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val pillShape = RoundedCornerShape(com.example.ui.theme.AppRadius.pill)
    Box(
        modifier = Modifier
            .clip(pillShape)
            .alpha(if (enabled || selected) 1f else 0.55f)
            .background(if (selected) com.example.ui.theme.AppPalette.surface else Color.Transparent)
            .border(
                width = com.example.ui.theme.AppBorder.hairline,
                color = if (selected) com.example.ui.theme.AppPalette.line else Color.Transparent,
                shape = pillShape
            )
            .clickable(enabled = enabled) { onClick() }
            .padding(horizontal = 15.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                fontSize = 12.sp
            ),
            color = if (selected) com.example.ui.theme.AppPalette.ink else com.example.ui.theme.AppPalette.inkSoft,
            maxLines = 1
        )
    }
}

/** Small uppercase section label used across the timer screen. */
@Composable
private fun SectionKicker(text: String) {
    com.example.ui.theme.Eyebrow(
        text = text,
        color = com.example.ui.theme.AppPalette.muted
    )
}

/** Editorial rotating focus tip card — auto-advances every 7 seconds. */
@Composable
private fun FocusTipCard() {
    val tips = listOf(
        "Small steps every day add up to big results.",
        "You don't have to see the whole staircase — just take the first step.",
        "Deep work beats long hours. Stay in the zone.",
        "Consistency is the secret weapon of top performers.",
        "Every focused minute is an investment in your future self."
    )
    var index by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(7000L)
            index = (index + 1) % tips.size
        }
    }
    com.example.ui.theme.AppSurfaceCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = com.example.ui.theme.AppRadius.cardCompact,
        containerColor = com.example.ui.theme.AppPalette.surface,
        borderColor = com.example.ui.theme.AppPalette.line
    ) {
        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp)) {
            com.example.ui.theme.Eyebrow(
                text = "Focus Note",
                color = com.example.ui.theme.AppPalette.muted
            )
            Spacer(modifier = Modifier.height(6.dp))
            AnimatedContent(
                targetState = index,
                transitionSpec = { fadeIn(tween(300)) togetherWith fadeOut(tween(220)) },
                label = "focus_tip"
            ) { idx ->
                Text(
                    text = "“${tips[idx]}”",
                    style = com.example.ui.theme.EditorialQuoteStyle,
                    color = com.example.ui.theme.AppPalette.inkSoft
                )
            }
        }
    }
}

