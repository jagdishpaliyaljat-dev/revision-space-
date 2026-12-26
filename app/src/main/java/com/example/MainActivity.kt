package com.example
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
import com.example.ui.*


import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.Icons
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import android.os.Bundle
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import android.os.Build
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.RevisionRepository
import com.example.ui.AppNavigation
import com.example.ui.theme.AppPalette
import com.example.ui.theme.RevisionSpaceTheme
import com.example.viewmodel.RevisionViewModel
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import com.example.viewmodel.RevisionViewModelFactory
import com.google.firebase.auth.FirebaseAuth
import com.example.data.UserProfile

@android.annotation.SuppressLint("InvalidFragmentVersionForActivityResult")
class MainActivity : ComponentActivity() {
  companion object {
      var isAppInForeground = false
          private set
  }

  override fun onStart() {
      super.onStart()
      isAppInForeground = true
  }

  override fun onStop() {
      super.onStop()
      isAppInForeground = false
  }

  private fun fetchFcmToken() {
      // FCM Token logic removed
  }

  private val _intentFlow = kotlinx.coroutines.flow.MutableStateFlow<android.content.Intent?>(null)
  val intentFlow = _intentFlow.asStateFlow()

  override fun onNewIntent(intent: android.content.Intent) {
      super.onNewIntent(intent)
      setIntent(intent)
      _intentFlow.value = intent
  }

  private val notificationPermissionLauncher = registerForActivityResult(
      ActivityResultContracts.RequestPermission()
  ) { /* User choice handled automatically by NotificationManager */ }

  private fun requestNotificationPermissionIfNeeded() {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
          val granted = ContextCompat.checkSelfPermission(
              this,
              Manifest.permission.POST_NOTIFICATIONS
          ) == PackageManager.PERMISSION_GRANTED
          if (!granted) {
              runCatching {
                  notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
              }
          }
      }
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    configureAppCheck(this, intent)
    _intentFlow.value = intent
    
    val previousCrashHandler = Thread.getDefaultUncaughtExceptionHandler()
    Thread.setDefaultUncaughtExceptionHandler { thread, e ->
        android.util.Log.e("CrashHandler", "Uncaught Exception", e)
        previousCrashHandler?.uncaughtException(thread, e)
    }
    
    val alabasterColor = android.graphics.Color.parseColor("#FAF9F7")
    enableEdgeToEdge(
        statusBarStyle = SystemBarStyle.light(alabasterColor, alabasterColor),
        navigationBarStyle = SystemBarStyle.light(alabasterColor, alabasterColor)
    )
    window.statusBarColor = alabasterColor
    window.navigationBarColor = alabasterColor
    WindowCompat.getInsetsController(window, window.decorView).apply {
        isAppearanceLightStatusBars = true
        isAppearanceLightNavigationBars = true
    }
    fetchFcmToken()
    requestNotificationPermissionIfNeeded()
    
    try {
        setContent {
          val repository = androidx.compose.runtime.remember { RevisionRepository() }
          val viewModel: RevisionViewModel = viewModel(factory = RevisionViewModelFactory(repository))
          
          // Alabaster Studio: always force pure Light Mode regardless of system settings.
          RevisionSpaceTheme(darkTheme = false) {
            Surface(modifier = Modifier.fillMaxSize(), color = AppPalette.canvas) {
                val context = androidx.compose.ui.platform.LocalContext.current
                val globalConfig by viewModel.globalConfig.collectAsState(initial = null)
                val profile by viewModel.currentUserProfile.collectAsState(initial = null)

                // Collect only the due count so dashboard metric updates do not recompose the root UI tree.
                LaunchedEffect(Unit) {
                    viewModel.dashboardMetrics
                        .map { it.todayDue.size }
                        .distinctUntilChanged()
                        .collect { dueCount ->
                            try {
                                me.leolin.shortcutbadger.ShortcutBadger.applyCount(context, dueCount)
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        }
                }
                
                var showGoalReachedNotification by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
                LaunchedEffect(Unit) {
                    viewModel.goalReachedEvent.collect {
                        showGoalReachedNotification = true
                    }
                }

                if (showGoalReachedNotification) {
                    DailyGoalCongratsDialog(
                        goalTarget = profile?.focusSettings?.dailyFocusGoalMins ?: 120,
                        unitName = "minutes",
                        streakDays = profile?.currentStreak ?: 1,
                        onDismiss = { showGoalReachedNotification = false }
                    )
                }

                if (globalConfig?.isMaintenanceModeEnabled == true && profile?.role != "Admin") {
                    MaintenanceScreen()
                } else if (globalConfig != null && BuildConfig.VERSION_CODE < (globalConfig?.minimumAppVersion ?: 1)) {
                    ForceUpdateScreen()
                } else {
                    AppNavigation(viewModel = viewModel)
                }
            }
          }
        }
    } catch (e: Exception) {
        android.util.Log.e("MainActivity", "Launch crash", e)
        setContent {
            Surface(modifier = Modifier.fillMaxSize()) {
                androidx.compose.material3.Text(
                    text = e.message ?: "Unknown error",
                    modifier = androidx.compose.ui.Modifier.padding(16.dp),
                    color = androidx.compose.ui.graphics.Color.Red
                )
            }
        }
    }
  }
}
