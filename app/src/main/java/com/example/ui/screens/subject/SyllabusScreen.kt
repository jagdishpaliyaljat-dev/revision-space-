package com.example.ui.screens.subject

import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Adjust
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.data.ExamCountdown
import com.example.data.Subject
import com.example.data.TopicWithSubjectAndChapter
import com.example.data.backup.BackupManager
import com.example.data.effectiveExamIds
import com.example.data.syllabus.ExamCoverage
import com.example.data.syllabus.OverallSyllabusSummary
import com.example.data.syllabus.SyllabusImportException
import com.example.data.syllabus.SyllabusImportFormat
import com.example.data.syllabus.SyllabusProgress
import com.example.data.syllabus.SyllabusStage
import com.example.data.syllabus.SyllabusTree
import com.example.ui.TopicDetailRoute
import com.example.ui.components.LocalAppDrawer
import com.example.ui.theme.AppBorder
import com.example.ui.theme.AppIconBadge
import com.example.ui.theme.AppPalette
import com.example.ui.theme.AppRadius
import com.example.ui.theme.AppSpacing
import com.example.ui.theme.AppSurfaceCard
import com.example.ui.theme.Eyebrow
import com.example.ui.theme.Fraunces
import com.example.ui.theme.Hairline
import com.example.ui.utils.AudioFeedback
import com.example.viewmodel.RevisionViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

val SyllabusPurple = AppPalette.accent
val SyllabusPurpleLight = AppPalette.accentSoft
val SyllabusGreen = AppPalette.signal
val SyllabusAmber = AppPalette.warning
val SyllabusRed = AppPalette.danger

private const val TAB_ALL = "__all__"
private const val TAB_COMMON = "__common__"
private const val TAB_UNASSIGNED = "__unassigned__"

private data class TagExamTarget(
    val title: String,
    val subtitle: String,
    val initialExamIds: List<String>,
    val onSave: (List<String>) -> Unit
)

private data class PendingSyllabusImport(
    val fileName: String,
    val tree: SyllabusTree
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SyllabusScreen(
    viewModel: RevisionViewModel,
    navController: NavController,
    onSubjectClick: (String) -> Unit
) {
    SyllabusMainContent(
        viewModel = viewModel,
        navController = navController,
        onSubjectSelected = onSubjectClick
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SyllabusMainContent(
    viewModel: RevisionViewModel,
    navController: NavController,
    onSubjectSelected: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val appDrawer = LocalAppDrawer.current

    val allExams by viewModel.allExams.collectAsStateWithLifecycle(emptyList())
    val allSubjects by viewModel.allSubjects.collectAsStateWithLifecycle(emptyList())
    val allTopics by viewModel.allTopicsWithDetails.collectAsStateWithLifecycle(emptyList())

    var selectedTab by remember { mutableStateOf(TAB_ALL) }
    var selectedStageFilter by remember { mutableStateOf<SyllabusStage?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    var showAddExamDialog by remember { mutableStateOf(false) }
    var examToEdit by remember { mutableStateOf<ExamCountdown?>(null) }
    var examToDelete by remember { mutableStateOf<ExamCountdown?>(null) }
    var examToLinkSubjects by remember { mutableStateOf<ExamCountdown?>(null) }
    var tagTarget by remember { mutableStateOf<TagExamTarget?>(null) }

    var pendingImport by remember { mutableStateOf<PendingSyllabusImport?>(null) }
    var importError by remember { mutableStateOf<String?>(null) }
    var isImporting by remember { mutableStateOf(false) }

    val syllabusPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            val parsed = withContext(Dispatchers.IO) {
                runCatching {
                    val fileName = BackupManager.displayName(context, uri) ?: "syllabus.csv"
                    val content = BackupManager.readBackupFile(context, uri)
                    PendingSyllabusImport(fileName, SyllabusImportFormat.parse(content, fileName))
                }
            }
            parsed.onSuccess { pendingImport = it }
                .onFailure { err ->
                    importError = when (err) {
                        is SyllabusImportException -> err.message
                        else -> "Could not read this file. Use a valid CSV or JSON syllabus file."
                    }
                }
        }
    }

    val openImportPicker = {
        syllabusPicker.launch(
            arrayOf(
                "text/csv",
                "text/comma-separated-values",
                "application/json",
                "text/plain",
                "*/*"
            )
        )
    }

    val examNameById = remember(allExams) { allExams.associate { it.id to it.name } }
    val validExamIds = remember(allExams) { allExams.map { it.id }.toSet() }
    val subjectById = remember(allSubjects) { allSubjects.associateBy { it.id } }

    // Deduplicated overall metrics (never double-counts common topics!)
    val overallSummary = remember(allTopics, validExamIds) {
        SyllabusProgress.computeOverall(allTopics, validExamIds)
    }

    val examStatsList = remember(allExams, allSubjects, allTopics) {
        allExams.map { exam ->
            val coverage = SyllabusProgress.computeForExam(exam.id, allTopics)
            val examTopics = allTopics.distinctBy { it.topicId }.filter { exam.id in it.examIds }
            val subjectIdsFromTopics = examTopics.map { it.subjectId }.toSet()
            val linkedSubjects = allSubjects
                .filter { !it.isArchived && (exam.id in it.effectiveExamIds() || it.id in subjectIdsFromTopics) }
                .distinctBy { it.id }
            ExamSyllabusStat(
                exam = exam,
                coverage = coverage,
                linkedSubjects = linkedSubjects,
                examTopics = examTopics
            )
        }
    }

    // Apply search + 3-stage filter cleanly across any view
    val queryNorm = remember(searchQuery) { searchQuery.trim().lowercase(Locale.ROOT) }
    val filterTopic: (TopicWithSubjectAndChapter) -> Boolean = remember(queryNorm, selectedStageFilter) {
        { topic ->
            val matchesStage = selectedStageFilter == null || SyllabusProgress.stageOf(topic) == selectedStageFilter
            val matchesQuery = queryNorm.isEmpty() ||
                topic.topicName.lowercase(Locale.ROOT).contains(queryNorm) ||
                topic.chapterName.lowercase(Locale.ROOT).contains(queryNorm) ||
                topic.subjectName.lowercase(Locale.ROOT).contains(queryNorm)
            matchesStage && matchesQuery
        }
    }

    val cycleTopicStage: (TopicWithSubjectAndChapter) -> Unit = { topic ->
        val next = SyllabusProgress.stageOf(topic).next()
        if (next != SyllabusStage.NOT_STARTED) AudioFeedback.playCompletionSound(context)
        viewModel.setSyllabusTopicStage(topic.topicId, next.storageStage)
    }

    val openTopicDetails: (TopicWithSubjectAndChapter) -> Unit = { topic ->
        navController.navigate(TopicDetailRoute(topic.topicId, topic.subjectId, topic.chapterId))
    }

    val promptTagSubject: (Subject) -> Unit = { subject ->
        tagTarget = TagExamTarget(
            title = "Tag Exams · Subject",
            subtitle = subject.name,
            initialExamIds = subject.effectiveExamIds().filter { it in validExamIds },
            onSave = { ids ->
                viewModel.updateSubjectExamIds(subject.id, ids)
                Toast.makeText(context, "Updated exams for ${subject.name}", Toast.LENGTH_SHORT).show()
            }
        )
    }

    val promptTagChapter: (String, String, List<TopicWithSubjectAndChapter>) -> Unit = { chapterId, chapterName, topics ->
        val commonIds = if (topics.isEmpty()) emptyList() else {
            topics.first().examIds.filter { it in validExamIds }
        }
        tagTarget = TagExamTarget(
            title = "Tag Exams · Chapter",
            subtitle = "$chapterName (${topics.size} topics)",
            initialExamIds = commonIds,
            onSave = { ids ->
                viewModel.updateChapterExamIds(chapterId, ids)
                Toast.makeText(context, "Updated exams for $chapterName", Toast.LENGTH_SHORT).show()
            }
        )
    }

    val promptTagTopic: (TopicWithSubjectAndChapter) -> Unit = { topic ->
        tagTarget = TagExamTarget(
            title = "Tag Exams · Topic",
            subtitle = "${topic.subjectName} · ${topic.topicName}",
            initialExamIds = topic.examIds.filter { it in validExamIds },
            onSave = { ids ->
                viewModel.updateTopicExamIds(topic.topicId, ids)
                Toast.makeText(context, "Updated exams for ${topic.topicName}", Toast.LENGTH_SHORT).show()
            }
        )
    }

    // Keep selectedTab valid if an exam was deleted
    val effectiveTab = when {
        selectedTab == TAB_ALL || selectedTab == TAB_COMMON || selectedTab == TAB_UNASSIGNED -> selectedTab
        selectedTab in validExamIds -> selectedTab
        else -> TAB_ALL
    }

    Scaffold(
        containerColor = AppPalette.canvas,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AppPalette.canvas,
                    scrolledContainerColor = AppPalette.canvas
                ),
                navigationIcon = {
                    IconButton(
                        onClick = { appDrawer.open() },
                        modifier = Modifier
                            .padding(start = 18.dp)
                            .size(40.dp)
                            .background(AppPalette.surface, RoundedCornerShape(13.dp))
                            .border(AppBorder.hairline, AppPalette.line, RoundedCornerShape(13.dp))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "Open Drawer",
                            tint = AppPalette.ink,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                },
                title = {
                    Text(
                        text = "Syllabus",
                        style = MaterialTheme.typography.headlineMedium,
                        color = AppPalette.ink,
                        modifier = Modifier.padding(start = 6.dp)
                    )
                },
                actions = {
                    IconButton(
                        onClick = openImportPicker,
                        modifier = Modifier
                            .size(40.dp)
                            .background(AppPalette.surface, RoundedCornerShape(13.dp))
                            .border(AppBorder.hairline, AppPalette.line, RoundedCornerShape(13.dp))
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.UploadFile,
                            contentDescription = "Import CSV or JSON",
                            tint = AppPalette.ink,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        onClick = { showAddExamDialog = true },
                        shape = RoundedCornerShape(AppRadius.pill),
                        color = AppPalette.ink,
                        contentColor = AppPalette.surface,
                        modifier = Modifier
                            .padding(end = 22.dp)
                            .height(38.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Add Exam", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Exam", style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.5.sp))
                        }
                    }
                }
            )
        }
    ) { padding ->
        if (allExams.isEmpty() && allTopics.isEmpty()) {
            // Truly empty state (no exams AND no topics yet — NO fake templates!)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = AppSpacing.screenHorizontal),
                contentAlignment = Alignment.Center
            ) {
                AppSurfaceCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = AppRadius.cardLarge
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        AppIconBadge(
                            icon = Icons.Outlined.Layers,
                            tint = AppPalette.accent,
                            backgroundColor = AppPalette.accentSoft,
                            size = 56.dp,
                            iconSize = 26.dp,
                            cornerRadius = 16.dp
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Track your common syllabus",
                            style = MaterialTheme.typography.headlineSmall,
                            color = AppPalette.ink,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Add your target exams or import your own CSV / JSON syllabus with an optional exams column (e.g. SSC CGL|RRB NTPC).",
                            style = MaterialTheme.typography.bodyMedium,
                            color = AppPalette.muted,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(22.dp))
                        Button(
                            onClick = { showAddExamDialog = true },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(AppRadius.button),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AppPalette.ink,
                                contentColor = AppPalette.surface
                            ),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Add Target Exam", style = MaterialTheme.typography.labelLarge)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = openImportPicker,
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(AppRadius.button),
                            border = BorderStroke(AppBorder.hairline, AppPalette.line),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = AppPalette.surface,
                                contentColor = AppPalette.ink
                            )
                        ) {
                            Icon(Icons.Outlined.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Import CSV / JSON Syllabus", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(
                    start = AppSpacing.screenHorizontal,
                    end = AppSpacing.screenHorizontal,
                    top = 8.dp,
                    bottom = 36.dp
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Overall Deduplicated Coverage Hero
                item {
                    OverallCoverageHero(
                        summary = overallSummary,
                        examCount = allExams.size,
                        onOpenCommonTab = { selectedTab = TAB_COMMON }
                    )
                }

                // Prompt card if student has topics already but hasn't added any exams yet
                if (allExams.isEmpty() && allTopics.isNotEmpty()) {
                    item {
                        AppSurfaceCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = AppRadius.cardCompact,
                            containerColor = AppPalette.accentSoft,
                            borderColor = AppPalette.accent.copy(alpha = 0.25f)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Add exams to find common topics",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = AppPalette.accentDeep
                                    )
                                    Text(
                                        text = "Link one subject or topic to multiple exams with no duplicates.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = AppPalette.accentDeep.copy(alpha = 0.8f)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                TextButton(onClick = { showAddExamDialog = true }) {
                                    Text("Add Exam", color = AppPalette.accentDeep, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }

                // 2. Exam / Common / Unassigned Filter Chips
                if (allExams.isNotEmpty()) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SyllabusChip(
                                label = "All (${allExams.size})",
                                selected = effectiveTab == TAB_ALL,
                                onClick = { selectedTab = TAB_ALL }
                            )
                            SyllabusChip(
                                label = "Common 2+ (${overallSummary.commonTopicsCount})",
                                selected = effectiveTab == TAB_COMMON,
                                onClick = { selectedTab = TAB_COMMON },
                                accentSelected = true
                            )
                            examStatsList.forEach { stat ->
                                SyllabusChip(
                                    label = "${stat.exam.name} · ${stat.coverage.studiedPercent}%",
                                    selected = effectiveTab == stat.exam.id,
                                    onClick = { selectedTab = stat.exam.id }
                                )
                            }
                            if (overallSummary.unassignedTopicsCount > 0) {
                                SyllabusChip(
                                    label = "Unassigned (${overallSummary.unassignedTopicsCount})",
                                    selected = effectiveTab == TAB_UNASSIGNED,
                                    onClick = { selectedTab = TAB_UNASSIGNED }
                                )
                            }
                        }
                    }
                }

                // 3. Search Bar + 3-Stage Status Filters
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = {
                                Text(
                                    "Search subject, chapter, or topic...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = AppPalette.mutedLight
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    Icons.Default.Search,
                                    contentDescription = null,
                                    tint = AppPalette.muted,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Default.Close, contentDescription = "Clear", tint = AppPalette.muted, modifier = Modifier.size(18.dp))
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = AppPalette.surface,
                                unfocusedContainerColor = AppPalette.surface,
                                focusedBorderColor = AppPalette.accent,
                                unfocusedBorderColor = AppPalette.line,
                                focusedTextColor = AppPalette.ink,
                                unfocusedTextColor = AppPalette.ink
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            StageFilterChip(
                                label = "All stages",
                                selected = selectedStageFilter == null,
                                onClick = { selectedStageFilter = null }
                            )
                            SyllabusStage.entries.forEach { stage ->
                                StageFilterChip(
                                    label = stage.label,
                                    selected = selectedStageFilter == stage,
                                    onClick = { selectedStageFilter = if (selectedStageFilter == stage) null else stage }
                                )
                            }
                        }
                    }
                }

                // 4. Contextual Body Content
                when {
                    allExams.isEmpty() -> {
                        val filtered = allTopics.distinctBy { it.topicId }.filter(filterTopic)
                        item {
                            FlatTopicCollectionCard(
                                eyebrow = "Your Syllabus",
                                subtitle = "${filtered.size} topics · Tap circle to cycle Not Started → Studied → Mastered",
                                topics = filtered,
                                validExamIds = validExamIds,
                                examNameById = examNameById,
                                showTagButton = false,
                                onCycleStage = cycleTopicStage,
                                onOpenTopic = openTopicDetails,
                                onTagTopic = promptTagTopic
                            )
                        }
                    }

                    effectiveTab == TAB_COMMON -> {
                        val common = SyllabusProgress.commonTopics(allTopics, validExamIds).filter(filterTopic)
                        item {
                            FlatTopicCollectionCard(
                                eyebrow = "Common Syllabus (2+ Exams)",
                                subtitle = "High-priority topics sorted by exam overlap. Finishing one helps multiple exams.",
                                topics = common,
                                validExamIds = validExamIds,
                                examNameById = examNameById,
                                showTagButton = true,
                                emptyMessage = if (overallSummary.commonTopicsCount == 0) {
                                    "No common topics yet. Tag a subject, chapter, or topic to 2+ exams."
                                } else {
                                    "No common topics match your current filter."
                                },
                                onCycleStage = cycleTopicStage,
                                onOpenTopic = openTopicDetails,
                                onTagTopic = promptTagTopic
                            )
                        }
                    }

                    effectiveTab == TAB_UNASSIGNED -> {
                        val unassigned = allTopics.distinctBy { it.topicId }
                            .filter { SyllabusProgress.validExamIdsFor(it, validExamIds).isEmpty() }
                            .filter(filterTopic)
                        item {
                            FlatTopicCollectionCard(
                                eyebrow = "Unassigned Topics",
                                subtitle = "Link these topics to one or more exams using the tag icon.",
                                topics = unassigned,
                                validExamIds = validExamIds,
                                examNameById = examNameById,
                                showTagButton = true,
                                emptyMessage = "Every topic is linked to at least one exam.",
                                onCycleStage = cycleTopicStage,
                                onOpenTopic = openTopicDetails,
                                onTagTopic = promptTagTopic
                            )
                        }
                    }

                    else -> {
                        val displayedStats = if (effectiveTab == TAB_ALL) {
                            examStatsList
                        } else {
                            examStatsList.filter { it.exam.id == effectiveTab }
                        }

                        items(displayedStats, key = { it.exam.id }) { stat ->
                            ExamSyllabusCard(
                                stat = stat,
                                validExamIds = validExamIds,
                                examNameById = examNameById,
                                subjectById = subjectById,
                                topicFilter = filterTopic,
                                defaultExpanded = displayedStats.size == 1 || queryNorm.isNotEmpty() || selectedStageFilter != null,
                                onEditExam = { examToEdit = stat.exam },
                                onDeleteExam = { examToDelete = stat.exam },
                                onLinkSubjects = { examToLinkSubjects = stat.exam },
                                onTagSubject = promptTagSubject,
                                onTagChapter = promptTagChapter,
                                onTagTopic = promptTagTopic,
                                onSubjectClick = onSubjectSelected,
                                onCycleTopicStage = cycleTopicStage,
                                onOpenTopic = openTopicDetails
                            )
                        }
                    }
                }
            }
        }
    }

    // ---------- DIALOGS ----------

    if (showAddExamDialog) {
        ExamDialog(
            title = "Add Target Exam",
            initialName = "",
            initialDateMs = null,
            initialHours = "",
            onDismiss = { showAddExamDialog = false },
            onSave = { name, dateMs, hours ->
                viewModel.insertExam(name, dateMs, hours)
                showAddExamDialog = false
                Toast.makeText(context, "Exam '$name' added!", Toast.LENGTH_SHORT).show()
            }
        )
    }

    examToEdit?.let { ex ->
        ExamDialog(
            title = "Edit Exam",
            initialName = ex.name,
            initialDateMs = ex.examDateMs,
            initialHours = ex.targetStudyHours?.toString() ?: "",
            onDismiss = { examToEdit = null },
            onSave = { name, dateMs, hours ->
                viewModel.updateExam(ex.copy(name = name, examDateMs = dateMs, targetStudyHours = hours))
                examToEdit = null
                Toast.makeText(context, "Exam updated!", Toast.LENGTH_SHORT).show()
            }
        )
    }

    examToDelete?.let { ex ->
        AlertDialog(
            containerColor = AppPalette.surface,
            shape = RoundedCornerShape(AppRadius.card),
            onDismissRequest = { examToDelete = null },
            title = { Text("Delete Exam", style = MaterialTheme.typography.headlineSmall, color = AppPalette.ink) },
            text = {
                Text(
                    "Remove '${ex.name}' from syllabus tracking? Your subjects and topics will stay safe, only this exam tag will be removed.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = AppPalette.muted
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteExam(ex.id)
                        examToDelete = null
                        Toast.makeText(context, "Exam removed", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AppPalette.danger)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { examToDelete = null }) {
                    Text("Cancel", color = AppPalette.muted)
                }
            }
        )
    }

    examToLinkSubjects?.let { ex ->
        LinkSubjectsToExamDialog(
            exam = ex,
            allSubjects = allSubjects.filter { !it.isArchived },
            examNameById = examNameById,
            onDismiss = { examToLinkSubjects = null },
            onSaveLinks = { selectedSubjectIds ->
                allSubjects.filter { !it.isArchived }.forEach { sub ->
                    val current = sub.effectiveExamIds().filter { it in validExamIds }
                    val shouldInclude = sub.id in selectedSubjectIds
                    val next = if (shouldInclude) {
                        (current + ex.id).distinct()
                    } else {
                        current.filterNot { it == ex.id }
                    }
                    if (next != current) {
                        viewModel.updateSubjectExamIds(sub.id, next)
                    }
                }
                examToLinkSubjects = null
                Toast.makeText(context, "Subjects updated for '${ex.name}'", Toast.LENGTH_SHORT).show()
            }
        )
    }

    tagTarget?.let { target ->
        TagExamsDialog(
            title = target.title,
            subtitle = target.subtitle,
            allExams = allExams,
            initialSelectedIds = target.initialExamIds,
            onDismiss = { tagTarget = null },
            onSave = { selectedIds ->
                target.onSave(selectedIds)
                tagTarget = null
            }
        )
    }

    pendingImport?.let { pending ->
        AlertDialog(
            containerColor = AppPalette.surface,
            shape = RoundedCornerShape(AppRadius.card),
            onDismissRequest = { if (!isImporting) pendingImport = null },
            title = { Text("Import Syllabus", style = MaterialTheme.typography.headlineSmall, color = AppPalette.ink) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = pending.fileName,
                        style = MaterialTheme.typography.titleSmall,
                        color = AppPalette.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = pending.tree.summary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = AppPalette.accent
                    )
                    if (pending.tree.examNames.isNotEmpty()) {
                        Text(
                            text = "Exams found: ${pending.tree.examNames.joinToString(", ")}",
                            style = MaterialTheme.typography.bodySmall,
                            color = AppPalette.muted
                        )
                    }
                    Text(
                        text = "Existing subjects, chapters, topics, and exams are reused without creating duplicates.",
                        style = MaterialTheme.typography.bodySmall,
                        color = AppPalette.muted
                    )
                    if (pending.tree.warnings.isNotEmpty()) {
                        Text(
                            text = "${pending.tree.warnings.size} warning(s): ${pending.tree.warnings.first()}",
                            style = MaterialTheme.typography.bodySmall,
                            color = AppPalette.warning
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = !isImporting,
                    onClick = {
                        isImporting = true
                        scope.launch {
                            try {
                                val outcome = withContext(Dispatchers.IO) {
                                    viewModel.importSyllabus(pending.tree)
                                }
                                pendingImport = null
                                Toast.makeText(
                                    context,
                                    "Added ${outcome.topicsAdded} topics, ${outcome.examsAdded} exams",
                                    Toast.LENGTH_SHORT
                                ).show()
                            } catch (e: Exception) {
                                pendingImport = null
                                importError = e.message ?: "Import failed. Please try again."
                            } finally {
                                isImporting = false
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AppPalette.ink)
                ) {
                    Text(if (isImporting) "Importing..." else "Import Now")
                }
            },
            dismissButton = {
                TextButton(enabled = !isImporting, onClick = { pendingImport = null }) {
                    Text("Cancel", color = AppPalette.muted)
                }
            }
        )
    }

    importError?.let { msg ->
        AlertDialog(
            containerColor = AppPalette.surface,
            shape = RoundedCornerShape(AppRadius.card),
            onDismissRequest = { importError = null },
            title = { Text("Import Issue", style = MaterialTheme.typography.headlineSmall, color = AppPalette.ink) },
            text = { Text(msg, style = MaterialTheme.typography.bodyMedium, color = AppPalette.muted) },
            confirmButton = {
                TextButton(onClick = { importError = null }) {
                    Text("OK", color = AppPalette.accent, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }
}

@Composable
private fun OverallCoverageHero(
    summary: OverallSyllabusSummary,
    examCount: Int,
    onOpenCommonTab: () -> Unit
) {
    AppSurfaceCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = AppRadius.cardLarge
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Eyebrow(text = "Unique Syllabus Coverage")
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "${summary.studiedPercent}%",
                            fontFamily = Fraunces,
                            fontWeight = FontWeight.Light,
                            fontSize = 42.sp,
                            lineHeight = 44.sp,
                            letterSpacing = (-1.2).sp,
                            color = AppPalette.ink,
                            style = MaterialTheme.typography.displayMedium.copy(fontFeatureSettings = "tnum")
                        )
                        Text(
                            text = "studied",
                            style = MaterialTheme.typography.bodyMedium,
                            color = AppPalette.muted,
                            modifier = Modifier.padding(bottom = 7.dp)
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${summary.uniqueTopics}",
                        fontFamily = Fraunces,
                        fontWeight = FontWeight.Medium,
                        fontSize = 22.sp,
                        color = AppPalette.ink,
                        style = MaterialTheme.typography.headlineSmall.copy(fontFeatureSettings = "tnum")
                    )
                    Text(
                        text = "unique topics",
                        style = MaterialTheme.typography.bodySmall,
                        color = AppPalette.muted
                    )
                }
            }

            // Dual progress meters: Studied vs Mastered
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LabeledProgressBar(
                    label = "Studied (Syllabus Covered)",
                    valueText = "${summary.studiedTopics} / ${summary.uniqueTopics}",
                    progress = summary.studiedRatio,
                    color = AppPalette.accent
                )
                LabeledProgressBar(
                    label = "Mastered (Revisions Complete)",
                    valueText = "${summary.masteredTopics} / ${summary.uniqueTopics} (${summary.masteredPercent}%)",
                    progress = summary.masteredRatio,
                    color = AppPalette.signal
                )
            }

            if (examCount >= 2 && summary.commonTopicsCount > 0) {
                Surface(
                    onClick = onOpenCommonTab,
                    shape = RoundedCornerShape(AppRadius.pill),
                    color = AppPalette.accentSoft,
                    border = BorderStroke(AppBorder.hairline, AppPalette.accent.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(AppPalette.signal)
                        )
                        Spacer(modifier = Modifier.width(7.dp))
                        Text(
                            text = "${summary.commonTopicsCount} topics common across 2+ exams · View",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = AppPalette.accentDeep
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LabeledProgressBar(
    label: String,
    valueText: String,
    progress: Float,
    color: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = label, style = MaterialTheme.typography.bodySmall, color = AppPalette.muted)
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontFeatureSettings = "tnum"
                ),
                color = AppPalette.ink
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(AppRadius.pill))
                .background(AppPalette.lineSoft)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress.coerceIn(0f, 1f))
                    .height(6.dp)
                    .clip(RoundedCornerShape(AppRadius.pill))
                    .background(color)
            )
        }
    }
}

@Composable
private fun SyllabusChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    accentSelected: Boolean = false
) {
    val bg = when {
        selected && accentSelected -> AppPalette.accent
        selected -> AppPalette.ink
        else -> AppPalette.surface
    }
    val fg = if (selected) AppPalette.surface else AppPalette.inkSoft
    val border = when {
        selected && accentSelected -> AppPalette.accent
        selected -> AppPalette.ink
        else -> AppPalette.line
    }
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(AppRadius.pill),
        color = bg,
        border = BorderStroke(AppBorder.hairline, border)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
            ),
            color = fg,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun StageFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, style = MaterialTheme.typography.labelMedium) },
        shape = RoundedCornerShape(AppRadius.pill),
        colors = FilterChipDefaults.filterChipColors(
            containerColor = AppPalette.surface,
            labelColor = AppPalette.muted,
            selectedContainerColor = AppPalette.accentSoft,
            selectedLabelColor = AppPalette.accentDeep
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = AppPalette.line,
            selectedBorderColor = AppPalette.accent.copy(alpha = 0.4f),
            borderWidth = AppBorder.hairline,
            selectedBorderWidth = AppBorder.hairline
        )
    )
}

@Composable
private fun FlatTopicCollectionCard(
    eyebrow: String,
    subtitle: String,
    topics: List<TopicWithSubjectAndChapter>,
    validExamIds: Set<String>,
    examNameById: Map<String, String>,
    showTagButton: Boolean,
    emptyMessage: String = "No topics match your filter.",
    onCycleStage: (TopicWithSubjectAndChapter) -> Unit,
    onOpenTopic: (TopicWithSubjectAndChapter) -> Unit,
    onTagTopic: (TopicWithSubjectAndChapter) -> Unit
) {
    AppSurfaceCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = AppRadius.cardCompact
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Eyebrow(text = eyebrow)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = AppPalette.muted)
            Hairline(color = AppPalette.lineSoft)

            if (topics.isEmpty()) {
                Text(
                    text = emptyMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = AppPalette.muted,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            } else {
                topics.forEachIndexed { index, topic ->
                    TopicStageRow(
                        topic = topic,
                        showBreadcrumb = true,
                        validExamIds = validExamIds,
                        examNameById = examNameById,
                        showTagButton = showTagButton,
                        onCycleStage = { onCycleStage(topic) },
                        onOpen = { onOpenTopic(topic) },
                        onTag = { onTagTopic(topic) }
                    )
                    if (index < topics.lastIndex) Hairline(color = AppPalette.lineSoft)
                }
            }
        }
    }
}

@Composable
private fun ExamSyllabusCard(
    stat: ExamSyllabusStat,
    validExamIds: Set<String>,
    examNameById: Map<String, String>,
    subjectById: Map<String, Subject>,
    topicFilter: (TopicWithSubjectAndChapter) -> Boolean,
    defaultExpanded: Boolean,
    onEditExam: () -> Unit,
    onDeleteExam: () -> Unit,
    onLinkSubjects: () -> Unit,
    onTagSubject: (Subject) -> Unit,
    onTagChapter: (String, String, List<TopicWithSubjectAndChapter>) -> Unit,
    onTagTopic: (TopicWithSubjectAndChapter) -> Unit,
    onSubjectClick: (String) -> Unit,
    onCycleTopicStage: (TopicWithSubjectAndChapter) -> Unit,
    onOpenTopic: (TopicWithSubjectAndChapter) -> Unit
) {
    var isExpanded by remember(defaultExpanded) { mutableStateOf(defaultExpanded) }
    var showMenu by remember { mutableStateOf(false) }

    val daysLeft = remember(stat.exam.examDateMs) {
        val target = stat.exam.examDateMs ?: return@remember null
        val diff = target - System.currentTimeMillis()
        if (diff < 0) 0 else TimeUnit.MILLISECONDS.toDays(diff).toInt()
    }

    val filteredTopics = remember(stat.examTopics, topicFilter) {
        stat.examTopics.filter(topicFilter)
    }

    AppSurfaceCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = AppRadius.card
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stat.exam.name,
                        style = MaterialTheme.typography.headlineSmall,
                        color = AppPalette.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = when {
                            daysLeft != null -> "$daysLeft days left · ${stat.linkedSubjects.size} subjects"
                            else -> "No exam date · ${stat.linkedSubjects.size} subjects"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (daysLeft != null && daysLeft <= 30) AppPalette.danger else AppPalette.muted
                    )
                }

                Box {
                    IconButton(onClick = { showMenu = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Options", tint = AppPalette.muted)
                    }
                    DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                        DropdownMenuItem(
                            text = { Text("Link / Assign Subjects") },
                            leadingIcon = { Icon(Icons.Default.Link, contentDescription = null, tint = AppPalette.accent) },
                            onClick = { showMenu = false; onLinkSubjects() }
                        )
                        DropdownMenuItem(
                            text = { Text("Edit Exam Details") },
                            leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) },
                            onClick = { showMenu = false; onEditExam() }
                        )
                        DropdownMenuItem(
                            text = { Text("Delete Exam", color = AppPalette.danger) },
                            leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, tint = AppPalette.danger) },
                            onClick = { showMenu = false; onDeleteExam() }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Dual Progress Meters (Studied vs Mastered)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LabeledProgressBar(
                    label = "Studied",
                    valueText = "${stat.coverage.studiedPercent}% (${stat.coverage.studiedTopics}/${stat.coverage.totalTopics})",
                    progress = stat.coverage.studiedRatio,
                    color = AppPalette.accent
                )
                LabeledProgressBar(
                    label = "Mastered",
                    valueText = "${stat.coverage.masteredPercent}% (${stat.coverage.masteredTopics}/${stat.coverage.totalTopics})",
                    progress = stat.coverage.masteredRatio,
                    color = AppPalette.signal
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Clean 3-Stage Metric Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(AppPalette.canvasAlt.copy(alpha = 0.7f))
                    .padding(vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                MetricCell("Not Started", "${stat.coverage.notStartedTopics}", AppPalette.muted)
                MetricCell("Studied", "${stat.coverage.studiedTopics}", AppPalette.accent)
                MetricCell("Mastered", "${stat.coverage.masteredTopics}", AppPalette.signal)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                onClick = { isExpanded = !isExpanded },
                shape = RoundedCornerShape(12.dp),
                color = AppPalette.canvas,
                border = BorderStroke(AppBorder.hairline, AppPalette.line),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isExpanded) "Hide Breakdown" else "View Subjects & Topics (${stat.linkedSubjects.size})",
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                        color = AppPalette.ink
                    )
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        tint = AppPalette.muted
                    )
                }
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier.padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (stat.linkedSubjects.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(AppPalette.canvas)
                                .border(AppBorder.hairline, AppPalette.line, RoundedCornerShape(14.dp))
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "No subjects linked to ${stat.exam.name}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = AppPalette.muted
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = onLinkSubjects,
                                shape = RoundedCornerShape(AppRadius.button),
                                colors = ButtonDefaults.buttonColors(containerColor = AppPalette.ink)
                            ) {
                                Icon(Icons.Default.Link, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Link Subjects")
                            }
                        }
                    } else {
                        stat.linkedSubjects.forEach { subject ->
                            val subTopics = filteredTopics.filter { it.subjectId == subject.id }
                            val fullSubTopics = stat.examTopics.filter { it.subjectId == subject.id }
                            val resolvedSubject = subjectById[subject.id] ?: subject
                            ExamSubjectProgressCard(
                                subject = resolvedSubject,
                                allSubjectExamTopics = fullSubTopics,
                                visibleTopics = subTopics,
                                validExamIds = validExamIds,
                                examNameById = examNameById,
                                onTagSubject = { onTagSubject(resolvedSubject) },
                                onTagChapter = onTagChapter,
                                onTagTopic = onTagTopic,
                                onSubjectClick = onSubjectClick,
                                onCycleTopicStage = onCycleTopicStage,
                                onOpenTopic = onOpenTopic
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExamSubjectProgressCard(
    subject: Subject,
    allSubjectExamTopics: List<TopicWithSubjectAndChapter>,
    visibleTopics: List<TopicWithSubjectAndChapter>,
    validExamIds: Set<String>,
    examNameById: Map<String, String>,
    onTagSubject: () -> Unit,
    onTagChapter: (String, String, List<TopicWithSubjectAndChapter>) -> Unit,
    onTagTopic: (TopicWithSubjectAndChapter) -> Unit,
    onSubjectClick: (String) -> Unit,
    onCycleTopicStage: (TopicWithSubjectAndChapter) -> Unit,
    onOpenTopic: (TopicWithSubjectAndChapter) -> Unit
) {
    var isSubjectExpanded by remember { mutableStateOf(false) }

    val studiedCount = allSubjectExamTopics.count { SyllabusProgress.stageOf(it) != SyllabusStage.NOT_STARTED }
    val masteredCount = allSubjectExamTopics.count { SyllabusProgress.stageOf(it) == SyllabusStage.MASTERED }
    val totalCount = allSubjectExamTopics.size
    val ratio = if (totalCount > 0) studiedCount.toFloat() / totalCount else 0f
    val percent = (ratio * 100).toInt()
    val subjectColor = remember(subject.colorHex) {
        try {
            Color(android.graphics.Color.parseColor(subject.colorHex))
        } catch (_: Exception) {
            AppPalette.accent
        }
    }
    val sharedExamsCount = subject.effectiveExamIds().count { it in validExamIds }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = AppPalette.canvas,
        border = BorderStroke(AppBorder.hairline, AppPalette.line),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isSubjectExpanded = !isSubjectExpanded },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 4.dp, height = 34.dp)
                        .clip(RoundedCornerShape(AppRadius.pill))
                        .background(subjectColor)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = subject.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = AppPalette.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (sharedExamsCount >= 2) {
                            Surface(
                                color = AppPalette.accentSoft,
                                shape = RoundedCornerShape(AppRadius.pill)
                            ) {
                                Text(
                                    text = "$sharedExamsCount exams",
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = AppPalette.accentDeep,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = "$studiedCount/$totalCount studied · $masteredCount mastered ($percent%)",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = AppPalette.muted
                    )
                }
                IconButton(onClick = onTagSubject, modifier = Modifier.size(32.dp)) {
                    Icon(
                        Icons.Outlined.LocalOffer,
                        contentDescription = "Tag subject exams",
                        tint = AppPalette.muted,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Icon(
                    imageVector = if (isSubjectExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = AppPalette.muted,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(AppRadius.pill))
                    .background(AppPalette.lineSoft)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(ratio.coerceIn(0f, 1f))
                        .height(4.dp)
                        .clip(RoundedCornerShape(AppRadius.pill))
                        .background(if (percent >= 100) AppPalette.signal else AppPalette.accent)
                )
            }

            AnimatedVisibility(visible = isSubjectExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (visibleTopics.isEmpty()) {
                        Text(
                            text = "No matching topics in this subject.",
                            style = MaterialTheme.typography.bodySmall,
                            color = AppPalette.muted,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    } else {
                        val byChapter = remember(visibleTopics) {
                            visibleTopics.groupBy { it.chapterId to it.chapterName.ifEmpty { "General" } }
                        }
                        byChapter.forEach { (chapterPair, chapterTopics) ->
                            val (chapterId, chapterName) = chapterPair
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Eyebrow(
                                        text = chapterName,
                                        color = AppPalette.inkSoft,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (chapterId.isNotBlank()) {
                                        Row(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .clickable { onTagChapter(chapterId, chapterName, chapterTopics) }
                                                .padding(horizontal = 6.dp, vertical = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                Icons.Outlined.LocalOffer,
                                                contentDescription = "Tag chapter exams",
                                                tint = AppPalette.accent,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Text(
                                                "Tag",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = AppPalette.accent
                                            )
                                        }
                                    }
                                }
                                chapterTopics.forEachIndexed { idx, topic ->
                                    TopicStageRow(
                                        topic = topic,
                                        showBreadcrumb = false,
                                        validExamIds = validExamIds,
                                        examNameById = examNameById,
                                        showTagButton = true,
                                        onCycleStage = { onCycleTopicStage(topic) },
                                        onOpen = { onOpenTopic(topic) },
                                        onTag = { onTagTopic(topic) }
                                    )
                                    if (idx < chapterTopics.lastIndex) Hairline(color = AppPalette.lineSoft)
                                }
                            }
                        }
                    }

                    TextButton(
                        onClick = { onSubjectClick(subject.id) },
                        modifier = Modifier.align(Alignment.End),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            "Open Subject Details →",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = AppPalette.accent
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TopicStageRow(
    topic: TopicWithSubjectAndChapter,
    showBreadcrumb: Boolean,
    validExamIds: Set<String>,
    examNameById: Map<String, String>,
    showTagButton: Boolean,
    onCycleStage: () -> Unit,
    onOpen: () -> Unit,
    onTag: () -> Unit
) {
    val stage = SyllabusProgress.stageOf(topic)
    val validExams = SyllabusProgress.validExamIdsFor(topic, validExamIds)
    val stageColor = when (stage) {
        SyllabusStage.MASTERED -> AppPalette.signal
        SyllabusStage.STUDIED -> AppPalette.accent
        SyllabusStage.NOT_STARTED -> AppPalette.mutedLight
    }
    val stageBg = when (stage) {
        SyllabusStage.MASTERED -> AppPalette.accentSoft
        SyllabusStage.STUDIED -> AppPalette.warningSoft
        SyllabusStage.NOT_STARTED -> AppPalette.canvasAlt
    }
    val stageLabelColor = when (stage) {
        SyllabusStage.MASTERED -> AppPalette.accentDeep
        SyllabusStage.STUDIED -> AppPalette.warning
        SyllabusStage.NOT_STARTED -> AppPalette.muted
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 3-stage cycle button (Not Started -> Studied -> Mastered -> Not Started)
        IconButton(
            onClick = onCycleStage,
            modifier = Modifier.size(30.dp)
        ) {
            Icon(
                imageVector = when (stage) {
                    SyllabusStage.MASTERED -> Icons.Default.CheckCircle
                    SyllabusStage.STUDIED -> Icons.Outlined.Adjust
                    SyllabusStage.NOT_STARTED -> Icons.Outlined.Circle
                },
                contentDescription = "Cycle status: ${stage.label}",
                tint = stageColor,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(6.dp))

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = topic.topicName,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (stage == SyllabusStage.NOT_STARTED) FontWeight.Medium else FontWeight.Normal
                ),
                color = if (stage == SyllabusStage.MASTERED) AppPalette.muted else AppPalette.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (showBreadcrumb) {
                Text(
                    text = "${topic.subjectName} · ${topic.chapterName}",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = AppPalette.muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (validExams.size >= 2 || (showBreadcrumb && validExams.isNotEmpty())) {
                Row(
                    modifier = Modifier.padding(top = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    validExams.take(3).forEach { id ->
                        val name = examNameById[id] ?: return@forEach
                        Surface(
                            color = AppPalette.accentSoft,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = name,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = AppPalette.accentDeep,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                            )
                        }
                    }
                    if (validExams.size > 3) {
                        Text(
                            text = "+${validExams.size - 3}",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = AppPalette.muted,
                            modifier = Modifier.padding(top = 1.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.width(6.dp))

        Surface(
            color = stageBg,
            shape = RoundedCornerShape(AppRadius.pill),
            modifier = Modifier.clickable(onClick = onCycleStage)
        ) {
            Text(
                text = stage.label,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = stageLabelColor,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }

        if (showTagButton) {
            IconButton(onClick = onTag, modifier = Modifier.size(28.dp)) {
                Icon(
                    Icons.Outlined.LocalOffer,
                    contentDescription = "Tag topic exams",
                    tint = AppPalette.mutedLight,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
private fun MetricCell(label: String, value: String, valueColor: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontFamily = Fraunces,
            fontWeight = FontWeight.Medium,
            fontSize = 18.sp,
            color = valueColor,
            style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum")
        )
        Text(
            text = label,
            fontSize = 10.sp,
            color = AppPalette.muted
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExamDialog(
    title: String,
    initialName: String,
    initialDateMs: Long?,
    initialHours: String,
    onDismiss: () -> Unit,
    onSave: (String, Long?, Int?) -> Unit
) {
    var examName by remember { mutableStateOf(initialName) }
    var targetHours by remember { mutableStateOf(initialHours) }
    var examDateMs by remember { mutableStateOf(initialDateMs) }
    var showDatePicker by remember { mutableStateOf(false) }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = examDateMs ?: System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    examDateMs = datePickerState.selectedDateMillis
                    showDatePicker = false
                }) {
                    Text("OK", color = AppPalette.accent, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel", color = AppPalette.muted)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    AlertDialog(
        containerColor = AppPalette.surface,
        shape = RoundedCornerShape(AppRadius.card),
        onDismissRequest = onDismiss,
        title = { Text(text = title, style = MaterialTheme.typography.headlineSmall, color = AppPalette.ink) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = examName,
                    onValueChange = { examName = it },
                    label = { Text("Exam Name (e.g. SSC CGL, RRB NTPC)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .border(AppBorder.hairline, AppPalette.line, RoundedCornerShape(12.dp))
                        .clickable { showDatePicker = true }
                        .padding(horizontal = 14.dp, vertical = 14.dp)
                ) {
                    Icon(Icons.Default.CalendarToday, contentDescription = "Select Date", tint = AppPalette.accent, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = examDateMs?.let {
                            SimpleDateFormat("dd MMM, yyyy", Locale.getDefault()).format(Date(it))
                        } ?: "Select Exam Date (optional)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (examDateMs != null) AppPalette.ink else AppPalette.muted
                    )
                }

                OutlinedTextField(
                    value = targetHours,
                    onValueChange = { targetHours = it },
                    label = { Text("Target Study Hours (optional)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmed = examName.trim()
                    if (trimmed.isNotEmpty()) {
                        onSave(trimmed, examDateMs, targetHours.toIntOrNull())
                    }
                },
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AppPalette.ink)
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = AppPalette.muted)
            }
        }
    )
}

@Composable
private fun LinkSubjectsToExamDialog(
    exam: ExamCountdown,
    allSubjects: List<Subject>,
    examNameById: Map<String, String>,
    onDismiss: () -> Unit,
    onSaveLinks: (Set<String>) -> Unit
) {
    val selectedSubjectIds = remember(exam.id, allSubjects) {
        mutableStateListOf<String>().apply {
            addAll(allSubjects.filter { exam.id in it.effectiveExamIds() }.map { it.id })
        }
    }

    AlertDialog(
        containerColor = AppPalette.surface,
        shape = RoundedCornerShape(AppRadius.card),
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("Link Subjects", style = MaterialTheme.typography.headlineSmall, color = AppPalette.ink)
                Text(
                    "Subjects can belong to multiple exams (${exam.name})",
                    style = MaterialTheme.typography.bodySmall,
                    color = AppPalette.muted
                )
            }
        },
        text = {
            if (allSubjects.isEmpty()) {
                Text(
                    "No subjects yet. Add subjects in the Subjects tab or import a CSV/JSON syllabus.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = AppPalette.muted
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    allSubjects.forEach { subject ->
                        val isChecked = selectedSubjectIds.contains(subject.id)
                        val otherExams = subject.effectiveExamIds()
                            .filter { it != exam.id }
                            .mapNotNull { examNameById[it] }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    if (isChecked) selectedSubjectIds.remove(subject.id)
                                    else selectedSubjectIds.add(subject.id)
                                }
                                .padding(horizontal = 6.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = isChecked,
                                colors = CheckboxDefaults.colors(checkedColor = AppPalette.accent),
                                onCheckedChange = { checked ->
                                    if (checked) {
                                        if (!selectedSubjectIds.contains(subject.id)) selectedSubjectIds.add(subject.id)
                                    } else {
                                        selectedSubjectIds.remove(subject.id)
                                    }
                                }
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text(
                                    text = subject.name,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                    color = AppPalette.ink
                                )
                                if (otherExams.isNotEmpty()) {
                                    Text(
                                        text = "Also in: ${otherExams.joinToString(", ")}",
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                        color = AppPalette.accent
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSaveLinks(selectedSubjectIds.toSet()) },
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AppPalette.ink)
            ) {
                Text("Save Links")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = AppPalette.muted)
            }
        }
    )
}

@Composable
private fun TagExamsDialog(
    title: String,
    subtitle: String,
    allExams: List<ExamCountdown>,
    initialSelectedIds: List<String>,
    onDismiss: () -> Unit,
    onSave: (List<String>) -> Unit
) {
    val selectedIds = remember(initialSelectedIds) {
        mutableStateListOf<String>().apply { addAll(initialSelectedIds.distinct()) }
    }

    AlertDialog(
        containerColor = AppPalette.surface,
        shape = RoundedCornerShape(AppRadius.card),
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(title, style = MaterialTheme.typography.headlineSmall, color = AppPalette.ink)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = AppPalette.muted, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        },
        text = {
            if (allExams.isEmpty()) {
                Text("Add a target exam first to tag this item.", style = MaterialTheme.typography.bodyMedium, color = AppPalette.muted)
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 300.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    allExams.forEach { exam ->
                        val isChecked = selectedIds.contains(exam.id)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    if (isChecked) selectedIds.remove(exam.id)
                                    else selectedIds.add(exam.id)
                                }
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = isChecked,
                                colors = CheckboxDefaults.colors(checkedColor = AppPalette.accent),
                                onCheckedChange = { checked ->
                                    if (checked) {
                                        if (!selectedIds.contains(exam.id)) selectedIds.add(exam.id)
                                    } else {
                                        selectedIds.remove(exam.id)
                                    }
                                }
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = exam.name,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = AppPalette.ink
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(selectedIds.toList()) },
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AppPalette.ink)
            ) {
                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Save Tags")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = AppPalette.muted)
            }
        }
    )
}

private data class ExamSyllabusStat(
    val exam: ExamCountdown,
    val coverage: ExamCoverage,
    val linkedSubjects: List<Subject>,
    val examTopics: List<TopicWithSubjectAndChapter>
)
