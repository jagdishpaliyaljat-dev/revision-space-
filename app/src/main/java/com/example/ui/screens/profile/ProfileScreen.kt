@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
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
import com.example.ui.theme.AppPalette


import androidx.compose.material3.ExperimentalMaterial3Api

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.viewmodel.RevisionViewModel
import com.example.data.Subject
import com.example.data.Chapter
import com.example.data.Revision
import com.google.firebase.auth.FirebaseAuth
import androidx.activity.result.contract.ActivityResultContracts
import coil.compose.AsyncImage
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import java.text.SimpleDateFormat
import java.util.*

// Styling Color Constants
val ProfilePurple = Color(0xFF0E5A46)
val ProfilePurpleLight: Color
    @Composable get() = MaterialTheme.colorScheme.primaryContainer
val ProfilePurpleSuperLight: Color
    @Composable get() = AppPalette.BrandSoft
val ProfileBgLight: Color
    @Composable get() = MaterialTheme.colorScheme.background
val ProfileTextDark: Color
    @Composable get() = MaterialTheme.colorScheme.onSurface
val ProfileTextGray: Color
    @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant

// Sparkline trends colors
val TrendGreen = Color(0xFF1F8A68)
val TrendOrange = Color(0xFF9E6312)
val TrendBlue = Color(0xFF0E5A46)

@Composable
fun ProfileScreen(
    viewModel: RevisionViewModel,
    navController: NavController,
    openAchievements: Boolean = false,
    openEditProfile: Boolean = false,
    openExamGoal: Boolean = false
) {
    val context = LocalContext.current
    var showAchievementsDialog by remember { mutableStateOf(openAchievements) }
    val userProfile by viewModel.currentUserProfile.collectAsStateWithLifecycle()
    val allTopics by viewModel.allTopicsWithDetails.collectAsStateWithLifecycle()
    val profileStats by viewModel.profileStats.collectAsStateWithLifecycle()
    val globalConfig by viewModel.globalConfig.collectAsStateWithLifecycle()

    val safeProfile = userProfile
    if (safeProfile == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(AppPalette.canvas)
                .padding(horizontal = com.example.ui.theme.AppSpacing.screenHorizontal, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.size(40.dp).clip(RoundedCornerShape(13.dp)).shimmerBackground())
                Box(modifier = Modifier.width(88.dp).height(24.dp).clip(RoundedCornerShape(8.dp)).shimmerBackground())
                Box(modifier = Modifier.width(92.dp).height(36.dp).clip(RoundedCornerShape(999.dp)).shimmerBackground())
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(com.example.ui.theme.AppRadius.cardLarge))
                    .background(AppPalette.surface)
                    .border(com.example.ui.theme.AppBorder.hairline, AppPalette.line, RoundedCornerShape(com.example.ui.theme.AppRadius.cardLarge))
                    .padding(vertical = 28.dp, horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(modifier = Modifier.size(88.dp).clip(CircleShape).shimmerBackground())
                Box(modifier = Modifier.fillMaxWidth(0.48f).height(22.dp).clip(RoundedCornerShape(8.dp)).shimmerBackground())
                Box(modifier = Modifier.fillMaxWidth(0.68f).height(14.dp).clip(RoundedCornerShape(8.dp)).shimmerBackground())
            }
            Box(modifier = Modifier.fillMaxWidth().height(152.dp).clip(RoundedCornerShape(com.example.ui.theme.AppRadius.cardCompact)).shimmerBackground())
            Box(modifier = Modifier.fillMaxWidth().height(232.dp).clip(RoundedCornerShape(com.example.ui.theme.AppRadius.cardCompact)).shimmerBackground())
        }
        return
    }

    

    // Dialog state controllers
    var showEditProfileDialog by remember { mutableStateOf(openEditProfile) }
    var showExamGoalDialog by remember { mutableStateOf(openExamGoal) }
    var isUploading by remember { mutableStateOf(false) }
    var showPhotoBottomSheet by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var tempPhotoUri by remember { mutableStateOf<android.net.Uri?>(null) }
    var previewUri by remember { mutableStateOf<android.net.Uri?>(null) }
    var pendingAction by remember { mutableStateOf<String?>(null) }
    
    val sharedPrefs = remember(context) { context.getSharedPreferences("revision_app_prefs", android.content.Context.MODE_PRIVATE) }
    var showSavedTopicsDialog by remember { mutableStateOf(false) }
    var bookmarkedIdsSet by remember(allTopics) {
        mutableStateOf(allTopics.filter { sharedPrefs.getBoolean("topic_bookmark_${it.topicId}", false) }.map { it.topicId }.toSet())
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            previewUri = uri
        } else {
            Toast.makeText(context, "No image selected", Toast.LENGTH_SHORT).show()
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            tempPhotoUri?.let { uri ->
                previewUri = uri
            }
        } else {
            Toast.makeText(context, "Photo capture cancelled", Toast.LENGTH_SHORT).show()
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val cameraGranted = permissions[android.Manifest.permission.CAMERA] ?: false

        if (pendingAction == "camera") {
            if (cameraGranted) {
                try {
                    val uri = getTempImageUri(context)
                    tempPhotoUri = uri
                    cameraLauncher.launch(uri)
                } catch (e: Exception) {
                    Toast.makeText(context, "Camera not available: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(context, "Camera permission denied. Cannot take photo.", Toast.LENGTH_SHORT).show()
            }
        }
        pendingAction = null
    }

    // Achievements system tab selection
    var selectedAchievementTab by remember { mutableStateOf("Study Hours") }

    // Dynamic stats derived from logs/DB with robust fallback
    val displayCoins = safeProfile.totalCoins ?: 0
    val displayStreak = if (globalConfig.isStreakSystemEnabled) (safeProfile.currentStreak ?: 0) else 0
    val displayStudyTimeStr = profileStats.displayStudyTimeStr

    val displayStudyHours = profileStats.displayStudyHours
    val displayRevisions = profileStats.displayRevisions

    // Modal Field drafts
    var nameField by remember { mutableStateOf("") }
    var bioField by remember { mutableStateOf("") }
    var emailField by remember { mutableStateOf("") }
    var phoneField by remember { mutableStateOf("") }
    
    val allExams by viewModel.allExams.collectAsStateWithLifecycle(initialValue = emptyList())
    val nearestExam = remember(allExams) {
        val now = System.currentTimeMillis()
        allExams.filter { (it.examDateMs ?: Long.MAX_VALUE) >= now }.minByOrNull { it.examDateMs ?: Long.MAX_VALUE }
    }
    
    var examGoalNameField by remember { mutableStateOf("") }
    var examGoalDateField by remember { mutableStateOf("") }
    
    LaunchedEffect(nearestExam) {
        if (nearestExam != null) {
            examGoalNameField = nearestExam.name
            examGoalDateField = nearestExam.examDateMs?.let { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(it)) } ?: ""
        } else {
            examGoalNameField = ""
            examGoalDateField = ""
        }
    }

    val daysLeft = remember(examGoalDateField) {
        if (examGoalDateField.isEmpty()) return@remember 0L
        try {
            val format = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
            val targetDate = format.parse(examGoalDateField)
            if (targetDate != null) {
                val todayCal = java.util.Calendar.getInstance().apply {
                    set(java.util.Calendar.HOUR_OF_DAY, 0)
                    set(java.util.Calendar.MINUTE, 0)
                    set(java.util.Calendar.SECOND, 0)
                    set(java.util.Calendar.MILLISECOND, 0)
                }
                val targetCal = java.util.Calendar.getInstance().apply {
                    time = targetDate
                    set(java.util.Calendar.HOUR_OF_DAY, 0)
                    set(java.util.Calendar.MINUTE, 0)
                    set(java.util.Calendar.SECOND, 0)
                    set(java.util.Calendar.MILLISECOND, 0)
                }
                val diffMs = targetCal.timeInMillis - todayCal.timeInMillis
                kotlin.math.round(diffMs / 86400000.0).toLong().coerceAtLeast(0L)
            } else {
                0L
            }
        } catch (e: Exception) {
            0L
        }
    }
    
    val maxDays = 365L // Arbitrary reference point for the circle visual
    val sweepAngle = if (daysLeft == 0L) 0f else ((maxDays - daysLeft.toFloat()) / maxDays * 260f).coerceIn(10f, 260f)

    // Sync input fields with current database profile
    LaunchedEffect(userProfile) {
        safeProfile.let {
            nameField = it.name.ifBlank { "User" }
            bioField = it.bio
            emailField = it.email.ifBlank { "" }
            phoneField = it.phoneNumber.ifBlank { "" }
        } ?: run {
            nameField = ""
            bioField = ""
            emailField = ""
            phoneField = ""
        }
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
                    val appDrawer = LocalAppDrawer.current
                    IconButton(
                        onClick = { appDrawer.open() },
                        modifier = Modifier
                            .padding(start = 18.dp)
                            .size(40.dp)
                            .background(AppPalette.surface, RoundedCornerShape(13.dp))
                            .border(com.example.ui.theme.AppBorder.hairline, AppPalette.line, RoundedCornerShape(13.dp))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "Menu",
                            tint = AppPalette.ink,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                },
                title = {
                    Text(
                        text = "Profile",
                        style = MaterialTheme.typography.headlineMedium,
                        color = AppPalette.ink,
                        modifier = Modifier.padding(start = 6.dp)
                    )
                },
                actions = {
                    IconButton(
                        onClick = { showSavedTopicsDialog = true },
                        modifier = Modifier
                            .size(40.dp)
                            .background(AppPalette.surface, RoundedCornerShape(13.dp))
                            .border(com.example.ui.theme.AppBorder.hairline, AppPalette.line, RoundedCornerShape(13.dp))
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.BookmarkBorder,
                            contentDescription = "Saved topics",
                            tint = AppPalette.ink,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(com.example.ui.theme.AppRadius.pill),
                        color = AppPalette.warningSoft,
                        border = BorderStroke(com.example.ui.theme.AppBorder.hairline, AppPalette.warning.copy(alpha = 0.25f)),
                        modifier = Modifier
                            .padding(end = 22.dp)
                            .height(38.dp)
                            .clickable { navController.navigate(CoinHistoryRoute) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(AppPalette.warning),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "₹",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = String.format("%,d", displayCoins),
                                style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                                color = AppPalette.ink,
                                maxLines = 1
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                start = com.example.ui.theme.AppSpacing.screenHorizontal,
                end = com.example.ui.theme.AppSpacing.screenHorizontal,
                top = 10.dp,
                bottom = 32.dp
            ),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // 1. Editorial Identity Hero Card (centered avatar, name, bio + target exam strip)
            item {
                com.example.ui.theme.AppSurfaceCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = com.example.ui.theme.AppRadius.cardLarge,
                    containerColor = AppPalette.surface,
                    borderColor = AppPalette.line
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        com.example.ui.theme.ConcentricAura(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(168.dp),
                            ringCount = 3,
                            ringColor = AppPalette.line,
                            centerFraction = Offset(0.5f, 0.42f),
                            innerRadiusFraction = 0.28f,
                            stepRadiusFraction = 0.14f,
                            alphaStep = 0.16f
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 26.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Centered avatar with hairline ring and subtle camera badge
                            Box(contentAlignment = Alignment.BottomEnd) {
                                Box(
                                    modifier = Modifier
                                        .size(88.dp)
                                        .clip(CircleShape)
                                        .border(1.dp, AppPalette.line, CircleShape)
                                        .padding(3.dp)
                                        .clip(CircleShape)
                                        .background(AppPalette.canvasAlt)
                                        .clickable { showPhotoBottomSheet = true },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isUploading) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(26.dp),
                                            color = AppPalette.accent,
                                            strokeWidth = 2.dp
                                        )
                                    } else if (!safeProfile.profileImageUrl.isNullOrBlank() || !safeProfile.profilePictureUrl.isNullOrBlank()) {
                                        val url = if (!safeProfile.profileImageUrl.isNullOrBlank()) {
                                            safeProfile.profileImageUrl ?: ""
                                        } else {
                                            safeProfile.profilePictureUrl ?: ""
                                        }
                                        if (url.startsWith("data:image")) {
                                            val bitmap = remember(url) {
                                                val base64String = url.substringAfter("base64,")
                                                try {
                                                    val imageBytes = android.util.Base64.decode(base64String, android.util.Base64.DEFAULT)
                                                    val androidBitmap = android.graphics.BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
                                                    androidBitmap?.asImageBitmap()
                                                } catch (e: Exception) {
                                                    android.util.Log.e("ProfileScreen", "Unable to decode saved profile image", e)
                                                    null
                                                }
                                            }
                                            if (bitmap != null) {
                                                androidx.compose.foundation.Image(
                                                    bitmap = bitmap,
                                                    contentDescription = "Profile Photo",
                                                    modifier = Modifier.fillMaxSize().clip(CircleShape),
                                                    contentScale = ContentScale.Crop
                                                )
                                            } else {
                                                DefaultProfileAvatar(name = safeProfile.name)
                                            }
                                        } else {
                                            AsyncImage(
                                                model = url,
                                                contentDescription = "Profile Photo",
                                                modifier = Modifier.fillMaxSize().clip(CircleShape),
                                                contentScale = ContentScale.Crop,
                                                placeholder = androidx.compose.ui.res.painterResource(id = com.example.R.drawable.app_icon),
                                                error = androidx.compose.ui.res.painterResource(id = com.example.R.drawable.app_icon)
                                            )
                                        }
                                    } else {
                                        DefaultProfileAvatar(name = safeProfile.name)
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .offset(x = 2.dp, y = 2.dp)
                                        .clip(CircleShape)
                                        .background(AppPalette.ink)
                                        .border(2.dp, AppPalette.surface, CircleShape)
                                        .clickable { showPhotoBottomSheet = true },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PhotoCamera,
                                        contentDescription = "Change Profile Photo",
                                        tint = AppPalette.surface,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = nameField,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = AppPalette.ink,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (safeProfile.isEmailVerified || safeProfile.isMobileVerified) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.Default.Verified,
                                        contentDescription = "Verified",
                                        tint = AppPalette.accent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            if (bioField.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = bioField,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = AppPalette.muted,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 12.dp)
                                )
                            }
                        }
                    }

                    // Embedded Target Exam Strip (shown only when a target exam exists)
                    if (examGoalNameField.isNotBlank()) {
                        com.example.ui.theme.Hairline(color = AppPalette.lineSoft)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(AppPalette.canvas.copy(alpha = 0.55f))
                                .padding(horizontal = 20.dp, vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                com.example.ui.theme.AppIconBadge(
                                    icon = Icons.Outlined.School,
                                    tint = AppPalette.accent,
                                    backgroundColor = AppPalette.accentSoft,
                                    size = 42.dp,
                                    iconSize = 20.dp,
                                    cornerRadius = 12.dp
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    com.example.ui.theme.Eyebrow(
                                        text = "Target Exam",
                                        color = AppPalette.muted
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = examGoalNameField,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = AppPalette.ink,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            if (daysLeft > 0L) {
                                Spacer(modifier = Modifier.width(12.dp))
                                Box(
                                    modifier = Modifier.size(58.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        val strokePx = 4.5.dp.toPx()
                                        val pad = strokePx / 2f
                                        val arcSize = androidx.compose.ui.geometry.Size(
                                            size.width - strokePx,
                                            size.height - strokePx
                                        )
                                        drawArc(
                                            color = AppPalette.line,
                                            startAngle = -220f,
                                            sweepAngle = 260f,
                                            useCenter = false,
                                            topLeft = Offset(pad, pad),
                                            size = arcSize,
                                            style = Stroke(width = strokePx, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                                        )
                                        drawArc(
                                            color = AppPalette.accent,
                                            startAngle = -220f,
                                            sweepAngle = sweepAngle,
                                            useCenter = false,
                                            topLeft = Offset(pad, pad),
                                            size = arcSize,
                                            style = Stroke(width = strokePx, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "$daysLeft",
                                            fontFamily = com.example.ui.theme.Fraunces,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 17.sp,
                                            lineHeight = 18.sp,
                                            color = AppPalette.ink,
                                            style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum")
                                        )
                                        Text(
                                            text = "DAYS",
                                            fontSize = 7.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            letterSpacing = 0.8.sp,
                                            color = AppPalette.muted
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2. Study Overview (2x2 clean architectural grid — roomy, tabular Fraunces numerals)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    com.example.ui.theme.Eyebrow(
                        text = "Study Overview",
                        modifier = Modifier.padding(start = 2.dp)
                    )
                    com.example.ui.theme.AppSurfaceCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = com.example.ui.theme.AppRadius.cardCompact,
                        containerColor = AppPalette.surface,
                        borderColor = AppPalette.line
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min)
                        ) {
                            ProfileOverviewCell(
                                modifier = Modifier.weight(1f),
                                icon = Icons.Outlined.LocalFireDepartment,
                                iconTint = AppPalette.warning,
                                iconBg = AppPalette.warningSoft,
                                value = "$displayStreak days",
                                label = "Streak"
                            )
                            Box(
                                modifier = Modifier
                                    .width(com.example.ui.theme.AppBorder.hairline)
                                    .fillMaxHeight()
                                    .background(AppPalette.lineSoft)
                            )
                            ProfileOverviewCell(
                                modifier = Modifier.weight(1f),
                                icon = Icons.Outlined.Paid,
                                iconTint = AppPalette.warning,
                                iconBg = AppPalette.warningSoft,
                                value = String.format("%,d", displayCoins),
                                label = "Coins"
                            )
                        }
                        com.example.ui.theme.Hairline(color = AppPalette.lineSoft)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min)
                        ) {
                            ProfileOverviewCell(
                                modifier = Modifier.weight(1f),
                                icon = Icons.Outlined.Timer,
                                iconTint = AppPalette.accent,
                                iconBg = AppPalette.accentSoft,
                                value = displayStudyTimeStr,
                                label = "Study Time"
                            )
                            Box(
                                modifier = Modifier
                                    .width(com.example.ui.theme.AppBorder.hairline)
                                    .fillMaxHeight()
                                    .background(AppPalette.lineSoft)
                            )
                            ProfileOverviewCell(
                                modifier = Modifier.weight(1f),
                                icon = Icons.Outlined.FactCheck,
                                iconTint = AppPalette.signal,
                                iconBg = AppPalette.accentSoft,
                                value = "$displayRevisions",
                                label = "Revisions"
                            )
                        }
                    }
                }
            }

            // 3. Quick Actions (grouped minimal hairline rows — zero chunky boxes)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    com.example.ui.theme.Eyebrow(
                        text = "Quick Actions",
                        modifier = Modifier.padding(start = 2.dp)
                    )
                    com.example.ui.theme.AppSurfaceCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = com.example.ui.theme.AppRadius.cardCompact,
                        containerColor = AppPalette.surface,
                        borderColor = AppPalette.line
                    ) {
                        ProfileActionRow(
                            icon = Icons.Outlined.MenuBook,
                            iconTint = AppPalette.accent,
                            iconBg = AppPalette.canvasAlt,
                            label = "Syllabus",
                            onClick = { navController.navigate(SyllabusRoute) }
                        )
                        com.example.ui.theme.Hairline(
                            modifier = Modifier.padding(start = 68.dp),
                            color = AppPalette.lineSoft
                        )
                        ProfileActionRow(
                            icon = Icons.Outlined.EventAvailable,
                            iconTint = AppPalette.signal,
                            iconBg = AppPalette.accentSoft,
                            label = "Revision Planner",
                            onClick = { navController.navigate(CalendarRoute) }
                        )
                        com.example.ui.theme.Hairline(
                            modifier = Modifier.padding(start = 68.dp),
                            color = AppPalette.lineSoft
                        )
                        ProfileActionRow(
                            modifier = Modifier.testTag("my_test_scores_button"),
                            icon = Icons.Outlined.Leaderboard,
                            iconTint = AppPalette.warning,
                            iconBg = AppPalette.warningSoft,
                            label = "My Test Scores",
                            onClick = { navController.navigate(MyTestScoresRoute) }
                        )
                        com.example.ui.theme.Hairline(
                            modifier = Modifier.padding(start = 68.dp),
                            color = AppPalette.lineSoft
                        )
                        ProfileActionRow(
                            icon = Icons.Outlined.BarChart,
                            iconTint = AppPalette.accent,
                            iconBg = AppPalette.canvasAlt,
                            label = "Analytics",
                            onClick = { navController.navigate(AnalyticsRoute) }
                        )
                    }
                }
            }

            // 4. Account Action (restrained terracotta hairline button)
            item {
                OutlinedButton(
                    onClick = { showLogoutDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("profile_logout_button"),
                    shape = RoundedCornerShape(com.example.ui.theme.AppRadius.button),
                    border = BorderStroke(
                        com.example.ui.theme.AppBorder.hairline,
                        AppPalette.danger.copy(alpha = 0.24f)
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = AppPalette.dangerSoft,
                        contentColor = AppPalette.danger
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Logout,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Log Out",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Log Out", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to log out from your account?") },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        viewModel.logout(context) {
                            navController.navigate(SignInRoute) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB8422B))
                ) {
                    Text("Log Out", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // 5. Beautiful Edit Profile Modal Popup Dialog
    if (showEditProfileDialog) {
        var tempName by remember { mutableStateOf(nameField) }
        var tempBio by remember { mutableStateOf(bioField) }

        AlertDialog(
            onDismissRequest = { showEditProfileDialog = false },
            title = {
                Text(
                    "Edit Profile Details", 
                    fontWeight = FontWeight.Black, 
                    fontSize = 18.sp, 
                    color = ProfileTextDark
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    OutlinedTextField(
                        value = tempName,
                        onValueChange = { tempName = it },
                        label = { Text("Display Name") },
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ProfilePurple)
                    )
                    OutlinedTextField(
                        value = tempBio,
                        onValueChange = { tempBio = it },
                        label = { Text("Bio") },
                        maxLines = 3,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ProfilePurple)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        nameField = tempName
                        bioField = tempBio
                        
                        // Push immediately to DB profile!
                        safeProfile.let {
                            viewModel.updateUserProfile(
                                it.copy(
                                    name = tempName,
                                    bio = tempBio
                                )
                            )
                        }
                        showEditProfileDialog = false
                        Toast.makeText(context, "Saving profile...", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ProfilePurple)
                ) {
                    Text("Save Changes")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showEditProfileDialog = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = ProfileTextGray)
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showPhotoBottomSheet) {
        PhotoOptionsBottomSheet(
            onDismiss = { showPhotoBottomSheet = false },
            onTakePhotoClick = {
                pendingAction = "camera"
                permissionLauncher.launch(arrayOf(android.Manifest.permission.CAMERA))
            },
            onChooseGalleryClick = {
                // Android Photo Picker needs no storage permission.
                galleryLauncher.launch(
                    androidx.activity.result.PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            onRemovePhotoClick = {
                isUploading = true
                viewModel.removeProfileImage(
                    onSuccess = {
                        isUploading = false
                        Toast.makeText(context, "Profile photo removed successfully!", Toast.LENGTH_SHORT).show()
                    },
                    onFailure = { e ->
                        isUploading = false
                        Toast.makeText(context, "Error removing photo: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                    }
                )
            },
            showRemoveOption = userProfile != null && (!safeProfile.profileImageUrl.isNullOrBlank() || !safeProfile.profilePictureUrl.isNullOrBlank())
        )
    }

    if (previewUri != null) {
        PreviewAndCropDialog(
            imageUri = previewUri,
            onDismiss = { previewUri = null },
            onConfirm = { bitmap ->
                previewUri = null
                isUploading = true
                val bytes = cropAndCompressProfileImage(bitmap)
                viewModel.uploadProfileImageBytes(
                    bytes = bytes,
                    onSuccess = { _ ->
                        isUploading = false
                        Toast.makeText(context, "Profile photo updated successfully!", Toast.LENGTH_SHORT).show()
                    },
                    onFailure = { e ->
                        isUploading = false
                        Toast.makeText(context, "Error uploading photo: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        )
    }

    // 6. Beautiful Exam & Goal Tracker Modal Popup Dialog
    if (showExamGoalDialog) {
        var tempExamName by remember { mutableStateOf(examGoalNameField) }
        var tempExamDate by remember { mutableStateOf(examGoalDateField) }

        AlertDialog(
            onDismissRequest = { showExamGoalDialog = false },
            title = {
                Text(
                    "Set Exam & Goal", 
                    fontWeight = FontWeight.Black, 
                    fontSize = 18.sp, 
                    color = ProfileTextDark
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    OutlinedTextField(
                        value = tempExamName,
                        onValueChange = { tempExamName = it },
                        label = { Text("Target Exam Name") },
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ProfilePurple)
                    )
                    OutlinedTextField(
                        value = tempExamDate,
                        onValueChange = { tempExamDate = it },
                        label = { Text("Exam Date (e.g., 15 Dec 2025)") },
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ProfilePurple)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val trimmedName = tempExamName.trim()
                        val parsedDate = try {
                            SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).parse(tempExamDate.trim())?.time
                        } catch (e: Exception) {
                            null
                        }
                        if (trimmedName.isEmpty()) {
                            Toast.makeText(context, "Enter a target exam name", Toast.LENGTH_SHORT).show()
                        } else if (parsedDate == null) {
                            Toast.makeText(context, "Use date format: 15 Dec 2026", Toast.LENGTH_SHORT).show()
                        } else {
                            if (nearestExam != null) {
                                viewModel.updateExam(nearestExam.copy(name = trimmedName, examDateMs = parsedDate))
                            } else {
                                viewModel.insertExam(trimmedName, parsedDate, null)
                            }
                            examGoalNameField = trimmedName
                            examGoalDateField = tempExamDate.trim()
                            showExamGoalDialog = false
                            Toast.makeText(context, "Goal saved: $trimmedName", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ProfilePurple)
                ) {
                    Text("Update Goal")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showExamGoalDialog = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = ProfileTextGray)
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    // 7. Saved Topics Dialog
    if (showSavedTopicsDialog) {
        AlertDialog(
            modifier = Modifier.testTag("saved_topics_dialog"),
            onDismissRequest = { showSavedTopicsDialog = false },
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Saved Topics (${bookmarkedIdsSet.size})",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    IconButton(onClick = { showSavedTopicsDialog = false }) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }
            },
            text = {
                val bookmarkedList = remember(allTopics, bookmarkedIdsSet) {
                    allTopics.filter { bookmarkedIdsSet.contains(it.topicId) }
                }
                if (bookmarkedList.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.BookmarkBorder,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                "No saved topics found",
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 15.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "Bookmark topics to find them here.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                fontSize = 12.sp
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 350.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(bookmarkedList, key = { it.topicId }) { topic ->
                            val topicColor = remember(topic.subjectColorHex) {
                                try {
                                    Color(android.graphics.Color.parseColor(topic.subjectColorHex))
                                } catch (e: Exception) {
                                    Color(0xFF0E5A46)
                                }
                            }
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        showSavedTopicsDialog = false
                                        navController.navigate(TopicDetailRoute(topic.topicId, topic.subjectId, topic.chapterId))
                                    },
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .background(
                                                topicColor.copy(alpha = 0.12f),
                                                shape = CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = topic.subjectName.take(1),
                                            fontWeight = FontWeight.Bold,
                                            color = topicColor
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = topic.topicName,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${topic.subjectName} • ${topic.chapterName}",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            val newSet = bookmarkedIdsSet.toMutableSet()
                                            newSet.remove(topic.topicId)
                                            bookmarkedIdsSet = newSet
                                            sharedPrefs.edit().putBoolean("topic_bookmark_${topic.topicId}", false).apply()
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Bookmark,
                                            contentDescription = "Unsave",
                                            tint = TrendOrange
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {}
        )
    }

    if (showAchievementsDialog) {
        AlertDialog(
            onDismissRequest = { showAchievementsDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = null,
                        tint = Color(0xFFFFD700),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Your Achievements", fontWeight = FontWeight.Bold, color = ProfileTextDark)
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        "Track your milestones and unlock rewards as you study and revise consistently.",
                        fontSize = 12.sp,
                        color = ProfileTextGray
                    )
                    
                    // Study Hours Achievement
                    Column {
                        Text("Study Hours Milestone", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = ProfileTextDark)
                        Text("Current: ${displayStudyHours} hrs", fontSize = 12.sp, color = ProfileTextGray)
                        AchievementsTimeline(
                            milestones = listOf(0, 10, 50, 100, 500),
                            currentValue = displayStudyHours.toInt(),
                            unit = "h",
                            completedColor = ProfilePurple,
                            lockedColor = Color(0xFF8A94A6)
                        )
                    }
                    
                    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                    
                    // Revisions Achievement
                    Column {
                        Text("Revisions Completed", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = ProfileTextDark)
                        Text("Current: $displayRevisions", fontSize = 12.sp, color = ProfileTextGray)
                        AchievementsTimeline(
                            milestones = listOf(0, 10, 50, 100, 250),
                            currentValue = displayRevisions.toInt(),
                            unit = "revs",
                            completedColor = TrendGreen,
                            lockedColor = Color(0xFF8A94A6)
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

                    // Coins Milestone
                    Column {
                        Text("Coins Earned", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = ProfileTextDark)
                        Text("Current: $displayCoins", fontSize = 12.sp, color = ProfileTextGray)
                        AchievementsTimeline(
                            milestones = listOf(0, 100, 500, 1000, 5000),
                            currentValue = displayCoins.toInt(),
                            unit = "coins",
                            completedColor = TrendOrange,
                            lockedColor = Color(0xFF8A94A6)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAchievementsDialog = false }) {
                    Text("Done", color = ProfilePurple, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

// Sparkline Stat Components
@Composable
fun StatisticSparklineCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    value: String,
    title: String,
    trendData: List<Float>,
    trendColor: Color
) {
    Card(
        modifier = modifier
            .shadow(0.dp, RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Icon layout
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(18.dp))
            }
            
            Spacer(modifier = Modifier.height(2.dp))
            
            Text(
                text = value,
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                color = ProfileTextDark,
                maxLines = 1
            )
            
            Text(
                text = title,
                fontSize = 10.sp,
                color = ProfileTextGray,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Canvas Cubic Bezier Sparkline
            SparklineGraph(
                points = trendData,
                color = trendColor,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp)
            )
        }
    }
}

@Composable
fun SparklineGraph(
    points: List<Float>,
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        if (points.size < 2) return@Canvas

        val maxVal = points.maxOrNull() ?: 1f
        val minVal = points.minOrNull() ?: 0f
        val range = (maxVal - minVal).coerceAtLeast(1f)

        val path = Path()
        val fillPath = Path()

        points.forEachIndexed { index, value ->
            val x = index * (width / (points.size - 1))
            val y = height - ((value - minVal) / range) * (height * 0.7f) - (height * 0.15f)

            if (index == 0) {
                path.moveTo(x, y)
                fillPath.moveTo(x, height)
                fillPath.lineTo(x, y)
            } else {
                val prevX = (index - 1) * (width / (points.size - 1))
                val prevY = height - ((points[index - 1] - minVal) / range) * (height * 0.7f) - (height * 0.15f)
                
                val controlX1 = prevX + (x - prevX) / 2
                val controlY1 = prevY
                val controlX2 = prevX + (x - prevX) / 2
                val controlY2 = y

                path.cubicTo(controlX1, controlY1, controlX2, controlY2, x, y)
                fillPath.cubicTo(controlX1, controlY1, controlX2, controlY2, x, y)
            }

            if (index == points.size - 1) {
                fillPath.lineTo(x, height)
                fillPath.close()
            }
        }

        // Beautiful under-trend vertical glow gradient
        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(color.copy(alpha = 0.25f), Color.Transparent)
            )
        )

        // Bold trend stroke line
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = 2.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
        )
    }
}

@Composable
fun AchievementsTimeline(
    milestones: List<Int>,
    currentValue: Int,
    unit: String,
    completedColor: Color,
    lockedColor: Color
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        // Track line
        Canvas(modifier = Modifier
            .fillMaxWidth(0.95f)
            .height(4.dp)) {
            val width = size.width
            val height = size.height
            
            // Draw background track
            drawLine(
                color = Color(0xFFE7EAF3),
                start = androidx.compose.ui.geometry.Offset(0f, height / 2),
                end = androidx.compose.ui.geometry.Offset(width, height / 2),
                strokeWidth = 3.dp.toPx()
            )
            
            // Draw progress colored active track
            val completedCount = milestones.count { currentValue >= it }
            if (completedCount > 0) {
                val stepWidth = width / (milestones.size - 1)
                val fullSegments = completedCount - 1
                val partialFactor = if (completedCount < milestones.size) {
                    val prevMilestone = milestones[completedCount - 1]
                    val nextMilestone = milestones[completedCount]
                    ((currentValue - prevMilestone).toFloat() / (nextMilestone - prevMilestone).toFloat()).coerceIn(0f, 1f)
                } else {
                    0f
                }
                val endX = stepWidth * fullSegments + stepWidth * partialFactor
                
                drawLine(
                    color = completedColor,
                    start = androidx.compose.ui.geometry.Offset(0f, height / 2),
                    end = androidx.compose.ui.geometry.Offset(endX, height / 2),
                    strokeWidth = 3.dp.toPx()
                )
            }
        }

        // Timeline check/lock nodes with verified indicators
        Row(
            modifier = Modifier.fillMaxWidth(0.95f),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            milestones.forEach { valStep ->
                val isUnlocked = currentValue >= valStep
                val nodeColor = if (isUnlocked) completedColor else lockedColor
                
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(if (isUnlocked) completedColor else Color.White)
                        .border(1.5.dp, if (isUnlocked) Color.Transparent else MaterialTheme.colorScheme.outline, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (isUnlocked) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Achieved",
                            tint = Color.White,
                            modifier = Modifier.size(10.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Locked",
                            tint = Color(0xFF8A94A6),
                            modifier = Modifier.size(8.dp)
                        )
                    }
                }
            }
        }
    }
}



// Settings list item component
@Composable
fun ProfileSettingRow(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = ProfileTextDark
                )
                if (subtitle != null) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        fontSize = 12.sp,
                        color = ProfileTextGray
                    )
                }
            }
        }
        Icon(
            imageVector = Icons.Default.KeyboardArrowRight,
            contentDescription = null,
            tint = ProfileTextGray,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
fun ProfileStatItem(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    value: String,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "stat_scale"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .scale(scale)
            .clip(RoundedCornerShape(12.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.foundation.LocalIndication.current,
                onClick = onClick
            )
            .padding(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = title, tint = iconTint, modifier = Modifier.size(24.dp))
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(value, color = ProfileTextDark, fontWeight = FontWeight.Black, fontSize = 20.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Text(title, color = ProfileTextGray, fontSize = 11.sp, textAlign = TextAlign.Center, lineHeight = 14.sp)
    }
}

@Composable
fun ProfileQuickAction(modifier: Modifier = Modifier, icon: ImageVector, iconTint: Color, iconBg: Color, label: String, onClick: () -> Unit) {
    Card(
        modifier = modifier
            .height(110.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = iconBg),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(vertical = 16.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(icon, contentDescription = label, tint = iconTint, modifier = Modifier.size(36.dp))
            Text(label, color = ProfileTextDark, fontSize = 11.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, lineHeight = 14.sp)
        }
    }
}

@Composable
fun ProfileHeroStat(icon: ImageVector, tint: Color, bg: Color, label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(bg),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(value, fontWeight = FontWeight.Black, fontSize = 13.sp, color = ProfileTextDark)
        Text(label, fontSize = 10.sp, color = ProfileTextGray, fontWeight = FontWeight.Medium)
    }
}

fun getTempImageUri(context: android.content.Context): android.net.Uri {
    val cacheDir = context.cacheDir
    val tempFile = java.io.File.createTempFile("temp_avatar_", ".jpg", cacheDir).apply {
        createNewFile()
        deleteOnExit()
    }
    return androidx.core.content.FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        tempFile
    )
}

fun loadBitmapFromUri(context: android.content.Context, uri: android.net.Uri): android.graphics.Bitmap? {
    return try {
        val loaded = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
            val source = android.graphics.ImageDecoder.createSource(context.contentResolver, uri)
            android.graphics.ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                decoder.isMutableRequired = true
                decoder.allocator = android.graphics.ImageDecoder.ALLOCATOR_SOFTWARE
            }
        } else {
            @Suppress("DEPRECATION")
            android.provider.MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
        }
        
        if (loaded != null && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O && loaded.config == android.graphics.Bitmap.Config.HARDWARE) {
            loaded.copy(android.graphics.Bitmap.Config.ARGB_8888, true)
        } else {
            loaded
        }
    } catch (e: Exception) {
        android.util.Log.e("ProfileScreen", "Unable to decode selected image", e)
        null
    }
}

fun cropAndCompressProfileImage(bitmap: android.graphics.Bitmap): ByteArray {
    // Prevent hardware bitmap manipulation errors
    val safeBitmap = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O && bitmap.config == android.graphics.Bitmap.Config.HARDWARE) {
        bitmap.copy(android.graphics.Bitmap.Config.ARGB_8888, false)
    } else {
        bitmap
    }
    val width = safeBitmap.width
    val height = safeBitmap.height
    val squareSize = if (width > height) height else width
    val x = (width - squareSize) / 2
    val y = (height - squareSize) / 2
    val squareBitmap = android.graphics.Bitmap.createBitmap(safeBitmap, x, y, squareSize, squareSize)
    val targetSize = 300
    val scaledBitmap = if (squareSize > targetSize) {
        android.graphics.Bitmap.createScaledBitmap(squareBitmap, targetSize, targetSize, true)
    } else {
        squareBitmap
    }
    val baos = java.io.ByteArrayOutputStream()
    scaledBitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 80, baos)
    return baos.toByteArray()
}

@Composable
fun PhotoOptionsBottomSheet(
    onDismiss: () -> Unit,
    onTakePhotoClick: () -> Unit,
    onChooseGalleryClick: () -> Unit,
    onRemovePhotoClick: () -> Unit,
    showRemoveOption: Boolean
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = { BottomSheetDefaults.DragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 32.dp)
        ) {
            Text(
                "Update Profile Photo",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = ProfileTextDark,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 1.dp)

            ProfileSettingRow(
                icon = Icons.Default.CameraAlt,
                iconBg = MaterialTheme.colorScheme.outlineVariant,
                iconTint = ProfilePurple,
                title = "Take Photo",
                onClick = {
                    onDismiss()
                    onTakePhotoClick()
                }
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 1.dp)

            ProfileSettingRow(
                icon = Icons.Default.Image,
                iconBg = MaterialTheme.colorScheme.outlineVariant,
                iconTint = ProfilePurple,
                title = "Choose from Gallery",
                onClick = {
                    onDismiss()
                    onChooseGalleryClick()
                }
            )
            
            if (showRemoveOption) {
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 1.dp)
                ProfileSettingRow(
                    icon = Icons.Default.Delete,
                    iconBg = Color(0xFFFFE4E6),
                    iconTint = Color(0xFFB8422B),
                    title = "Remove Photo",
                    onClick = {
                        onDismiss()
                        onRemovePhotoClick()
                    }
                )
            }
            
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 1.dp)
            ProfileSettingRow(
                icon = Icons.Default.Close,
                iconBg = MaterialTheme.colorScheme.outlineVariant,
                iconTint = ProfileTextGray,
                title = "Cancel",
                onClick = onDismiss
            )
        }
    }
}

@Composable
fun PreviewAndCropDialog(
    imageUri: android.net.Uri?,
    onDismiss: () -> Unit,
    onConfirm: (android.graphics.Bitmap) -> Unit
) {
    val context = LocalContext.current
    var bitmap by remember { mutableStateOf<android.graphics.Bitmap?>(null) }
    var loadFailed by remember { mutableStateOf(false) }

    LaunchedEffect(imageUri) {
        loadFailed = false
        if (imageUri != null) {
            bitmap = loadBitmapFromUri(context, imageUri)
            loadFailed = bitmap == null
        }
    }

    if (loadFailed) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Could not open photo", fontWeight = FontWeight.Bold) },
            text = { Text("We couldn't read that image. Please choose another photo.") },
            confirmButton = { TextButton(onClick = onDismiss) { Text("OK") } }
        )
    } else if (bitmap != null) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = {
                Text(
                    text = "Crop & Preview Photo",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = ProfileTextDark
                )
            },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Adjust and preview your new profile picture:",
                        fontSize = 13.sp,
                        color = ProfileTextGray,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Box(
                        modifier = Modifier
                            .size(160.dp)
                            .clip(CircleShape)
                            .border(3.dp, ProfilePurple, CircleShape)
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        androidx.compose.foundation.Image(
                            bitmap = bitmap!!.asImageBitmap(),
                            contentDescription = "Preview",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = androidx.compose.ui.layout.ContentScale.Crop
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "This will be center-cropped to a perfect circle.",
                        fontSize = 11.sp,
                        color = ProfileTextGray,
                        fontWeight = FontWeight.Light
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        bitmap?.let { onConfirm(it) }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ProfilePurple)
                ) {
                    Text("Confirm & Upload")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) {
                    Text("Cancel", color = ProfileTextGray)
                }
            },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(24.dp)
        )
    }
}

@Composable
fun ReferralSection(
    referralCode: String,
    totalReferrals: Int,
    totalEarnings: Int,
    referralsList: List<com.example.data.ReferralRecord>,
    context: Context
) {
    val successfulReferrals = referralsList.count { it.status == "COMPLETED" }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(0.dp),
        modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(16.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Refer & Earn", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Total Referrals", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                    Text("$totalReferrals", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                }
                Column {
                    Text("Successful", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                    Text("$successfulReferrals", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF1F8A68))
                }
                Column {
                    Text("Coins Earned", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                    Text("$totalEarnings", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF9E6312))
                }
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            
            Text("My Referral Code", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = referralCode,
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp,
                    color = Color(0xFF0E5A46),
                    letterSpacing = 2.sp
                )
                Row {
                    IconButton(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val clip = ClipData.newPlainText("Referral Code", referralCode)
                            clipboard.setPrimaryClip(clip)
                            android.widget.Toast.makeText(context, "Referral code copied!", android.widget.Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = Color(0xFF0E5A46))
                    }
                    IconButton(
                        onClick = {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "Join SmartRevise")
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    "Elevate your study schedules and earn cash in SmartRevise! Sign up using my referral code '$referralCode' to get Free Coins! Download now!"
                                )
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Share Referral Link"))
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = "Share", tint = Color(0xFF0E5A46))
                    }
                }
            }
        }
    }
}

@Composable
private fun DefaultProfileAvatar(name: String) {
    val initials = remember(name) {
        name.trim()
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.take(1).uppercase() }
            .ifBlank { "SR" }
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(CircleShape)
            .background(AppPalette.ink),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials,
            fontFamily = com.example.ui.theme.Fraunces,
            color = AppPalette.surface,
            fontWeight = FontWeight.Normal,
            fontSize = 30.sp,
            letterSpacing = 0.5.sp
        )
    }
}

@Composable
private fun ProfileOverviewCell(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    value: String,
    label: String
) {
    Column(
        modifier = modifier.padding(horizontal = 16.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(18.dp)
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = value,
                fontFamily = com.example.ui.theme.Fraunces,
                fontWeight = FontWeight.Medium,
                fontSize = 21.sp,
                lineHeight = 24.sp,
                letterSpacing = (-0.3).sp,
                color = AppPalette.ink,
                style = MaterialTheme.typography.headlineSmall.copy(fontFeatureSettings = "tnum"),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = AppPalette.muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ProfileActionRow(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(62.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(iconBg)
                .border(com.example.ui.theme.AppBorder.hairline, AppPalette.line, RoundedCornerShape(11.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(19.dp)
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
            color = AppPalette.ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = Icons.Default.KeyboardArrowRight,
            contentDescription = null,
            tint = AppPalette.mutedLight,
            modifier = Modifier.size(20.dp)
        )
    }
}
