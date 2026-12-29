package com.example.ui.screens.auth

import android.app.Activity
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import com.example.ui.utils.LegalLinks
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.R
import com.example.services.AuthErrorMapper
import com.example.ui.theme.AppBorder
import com.example.ui.theme.AppPalette
import com.example.ui.theme.AppRadius
import com.example.ui.theme.AppSpacing
import com.example.ui.theme.ConcentricAura
import com.example.ui.utils.getAppSigningSha1
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull

@Composable
fun LoginScreen(
    onSignedIn: (String) -> Unit,
    onGuestContinue: () -> Unit,
    onSignInFailed: (String) -> Unit = {},
    onClearError: () -> Unit = {},
    isLoading: Boolean = false,
    errorMessage: String? = null
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val webClientIdConfigured = remember { AuthErrorMapper.isWebClientIdConfigured(WEB_CLIENT_ID) }
    val appSha1 = remember(context) { getAppSigningSha1(context) }

    val googleSignInClient = remember(context, WEB_CLIENT_ID) {
        val builder = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
        if (webClientIdConfigured) {
            builder.requestIdToken(WEB_CLIENT_ID)
        }
        GoogleSignIn.getClient(context, builder.build())
    }

    var awaitingGoogle by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        awaitingGoogle = false
        if (result.resultCode == Activity.RESULT_CANCELED && result.data == null) {
            onSignInFailed(
                AuthErrorMapper.mapGoogleSignInStatusCode(
                    statusCode = 12501,
                    packageName = context.packageName,
                    sha1 = appSha1,
                    webClientIdPresent = webClientIdConfigured
                )
            )
            return@rememberLauncherForActivityResult
        }
        try {
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            val account = task.getResult(ApiException::class.java)
            val idToken = account.idToken
            if (!idToken.isNullOrBlank()) {
                onSignedIn(idToken)
            } else {
                onSignInFailed("Google didn't return a sign-in token. Please try again, or continue as guest.")
            }
        } catch (e: ApiException) {
            val msg = AuthErrorMapper.mapGoogleSignInStatusCode(
                statusCode = e.statusCode,
                packageName = context.packageName,
                sha1 = appSha1,
                webClientIdPresent = webClientIdConfigured
            )
            onSignInFailed(msg)
        } catch (e: Exception) {
            onSignInFailed("Sign-in failed: ${e.localizedMessage ?: "unknown error"}. Please try again or continue as guest.")
        }
    }

    val scope = rememberCoroutineScope()

    /**
     * Opens Google's sign-in dialog. When [forceAccountChooser] is set the cached
     * Google session is cleared first (bounded to 3s), so Google shows its account
     * picker instead of silently reusing the previously used Gmail ID.
     */
    fun startGoogleSignIn(forceAccountChooser: Boolean) {
        onClearError()
        if (!webClientIdConfigured) {
            onSignInFailed(
                AuthErrorMapper.mapGoogleSignInStatusCode(
                    statusCode = 10,
                    packageName = context.packageName,
                    sha1 = appSha1,
                    webClientIdPresent = false
                )
            )
            return
        }

        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE)
            as? android.net.ConnectivityManager
        val network = cm?.activeNetwork
        val caps = network?.let { cm.getNetworkCapabilities(it) }
        val online = caps?.hasCapability(
            android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET
        ) == true
        if (!online) {
            onSignInFailed("No internet connection. Please connect to the internet to sign in with Google, or tap Continue as Guest.")
            return
        }

        awaitingGoogle = true
        scope.launch {
            if (forceAccountChooser) {
                withTimeoutOrNull(3_000L) {
                    runCatching { googleSignInClient.signOut().await() }
                }
            }
            try {
                launcher.launch(googleSignInClient.signInIntent)
            } catch (e: Exception) {
                awaitingGoogle = false
                onSignInFailed("Could not start Google sign-in. Please try again or continue as guest.")
            }
        }
    }

    val busy = isLoading || awaitingGoogle

    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }
    val heroAlpha by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = tween(durationMillis = 360, easing = EaseOutCubic),
        label = "login_hero_alpha"
    )
    val heroOffsetY by animateFloatAsState(
        targetValue = if (entered) 0f else 28f,
        animationSpec = tween(durationMillis = 380, easing = EaseOutCubic),
        label = "login_hero_offset"
    )
    val sheetOffsetY by animateFloatAsState(
        targetValue = if (entered) 0f else 90f,
        animationSpec = tween(durationMillis = 420, easing = EaseOutCubic),
        label = "login_sheet_offset"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppPalette.canvas)
    ) {
        // Signature ConcentricAura hairline background
        ConcentricAura(
            modifier = Modifier.fillMaxSize(),
            ringCount = 5,
            ringColor = AppPalette.line,
            strokeWidth = AppBorder.hairline,
            centerFraction = Offset(0.5f, 0.24f),
            innerRadiusFraction = 0.20f,
            stepRadiusFraction = 0.14f,
            alphaStep = 0.10f
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Brand Hero
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = AppSpacing.screenHorizontal)
                    .alpha(heroAlpha)
                    .graphicsLayer { translationY = heroOffsetY },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(RoundedCornerShape(AppRadius.cardCompact))
                        .background(AppPalette.surface)
                        .border(
                            width = AppBorder.hairline,
                            color = AppPalette.line,
                            shape = RoundedCornerShape(AppRadius.cardCompact)
                        )
                        .padding(7.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.app_icon),
                        contentDescription = "SmartRevise",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(15.dp))
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "SmartRevise",
                    fontFamily = com.example.ui.theme.Fraunces,
                    fontWeight = FontWeight.Normal,
                    fontSize = 36.sp,
                    lineHeight = 40.sp,
                    letterSpacing = (-0.9).sp,
                    color = AppPalette.ink
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Master every topic with calm, structured spaced repetition.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = AppPalette.inkSoft,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )

                Spacer(modifier = Modifier.height(22.dp))

                // Minimal editorial feature chips
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LoginFeaturePill(icon = Icons.Rounded.Psychology, label = "Smart SRS")
                    LoginFeaturePill(icon = Icons.Rounded.LocalFireDepartment, label = "Streaks")
                    LoginFeaturePill(icon = Icons.Rounded.CloudDone, label = "Cloud Sync")
                }
            }

            // Bottom Hairline Auth Sheet (pure white, zero elevation)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer { translationY = sheetOffsetY }
                    .animateContentSize(animationSpec = tween(220, easing = EaseOutCubic))
                    .border(
                        width = AppBorder.hairline,
                        color = AppPalette.line,
                        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
                    ),
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                color = AppPalette.surface,
                tonalElevation = 0.dp,
                shadowElevation = 0.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .navigationBarsPadding()
                        .padding(horizontal = AppSpacing.screenHorizontal, vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Subtle hairline handle
                    Box(
                        modifier = Modifier
                            .width(36.dp)
                            .height(3.dp)
                            .clip(RoundedCornerShape(AppRadius.pill))
                            .background(AppPalette.line)
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = "Welcome back",
                        style = MaterialTheme.typography.headlineMedium,
                        color = AppPalette.ink,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Sign in to back up your subjects, streaks, and revision schedules across devices.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AppPalette.muted,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Structured error banner
                    AnimatedVisibility(
                        visible = errorMessage != null,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        val currentError = errorMessage.orEmpty()
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp),
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            border = BorderStroke(0.75.dp,
                                MaterialTheme.colorScheme.error.copy(alpha = 0.28f)
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ErrorOutline,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onErrorContainer,
                                        modifier = Modifier
                                            .size(18.dp)
                                            .padding(top = 1.dp)
                                    )
                                    Text(
                                        text = currentError,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        fontSize = 13.sp,
                                        lineHeight = 18.sp
                                    )
                                }
                                if (AuthErrorMapper.shouldShowCopyDiagnostics(currentError)) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    TextButton(
                                        onClick = {
                                            clipboardManager.setText(AnnotatedString(currentError))
                                            Toast.makeText(
                                                context,
                                                "Diagnostics copied",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                        modifier = Modifier
                                            .align(Alignment.End)
                                            .testTag("login_copy_diagnostics_button")
                                    ) {
                                        Text(
                                            text = "Copy details",
                                            color = MaterialTheme.colorScheme.onErrorContainer,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Primary Google Sign-In button (Carbon Black)
                    Button(
                        onClick = { startGoogleSignIn(forceAccountChooser = false) },
                        enabled = !busy,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(AppRadius.button),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AppPalette.ink,
                            contentColor = AppPalette.surface,
                            disabledContainerColor = AppPalette.ink.copy(alpha = 0.55f),
                            disabledContentColor = AppPalette.surface
                        ),
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = 0.dp,
                            pressedElevation = 0.dp
                        )
                    ) {
                        if (busy) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = AppPalette.surface,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Signing in...",
                                style = MaterialTheme.typography.labelLarge
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(AppPalette.surface),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "G",
                                    color = AppPalette.ink,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Continue with Google",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }

                    // Manual cancel option if Play Services hangs without returning a result
                    AnimatedVisibility(visible = awaitingGoogle && !isLoading) {
                        TextButton(
                            onClick = { awaitingGoogle = false },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                            modifier = Modifier.testTag("login_cancel_google_button")
                        ) {
                            Text(
                                text = "Cancel",
                                color = AppPalette.muted,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Account chooser button (Secondary Soft Linen)
                    Button(
                        onClick = { startGoogleSignIn(forceAccountChooser = true) },
                        enabled = !busy,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("login_use_another_account_button"),
                        shape = RoundedCornerShape(AppRadius.button),
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = 0.dp,
                            pressedElevation = 0.dp
                        ),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AppPalette.canvasAlt,
                            contentColor = AppPalette.ink
                        )
                    ) {
                        Text(
                            text = "Use another Google account",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Divider
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        HorizontalDivider(
                            modifier = Modifier.weight(1f),
                            thickness = AppBorder.hairline,
                            color = AppPalette.lineSoft
                        )
                        Text(
                            text = "OR",
                            style = MaterialTheme.typography.labelSmall,
                            color = AppPalette.muted
                        )
                        HorizontalDivider(
                            modifier = Modifier.weight(1f),
                            thickness = AppBorder.hairline,
                            color = AppPalette.lineSoft
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Guest mode action
                    TextButton(
                        onClick = onGuestContinue,
                        enabled = !busy,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                    ) {
                        Text(
                            text = "Continue as Guest",
                            color = AppPalette.accent,
                            style = MaterialTheme.typography.labelLarge
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = AppPalette.accent,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "By continuing you agree to our ",
                            color = AppPalette.mutedLight,
                            style = MaterialTheme.typography.labelMedium
                        )
                        Text(
                            text = "Terms",
                            color = AppPalette.accent,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            modifier = Modifier.clickable {
                                LegalLinks.openUrl(context, LegalLinks.TERMS_URL)
                            }
                        )
                        Text(
                            text = " & ",
                            color = AppPalette.mutedLight,
                            style = MaterialTheme.typography.labelMedium
                        )
                        Text(
                            text = "Privacy Policy",
                            color = AppPalette.accent,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            modifier = Modifier.clickable {
                                LegalLinks.openUrl(context, LegalLinks.PRIVACY_POLICY_URL)
                            }
                        )
                        Text(
                            text = ".",
                            color = AppPalette.mutedLight,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LoginFeaturePill(icon: ImageVector, label: String) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(AppRadius.pill))
            .background(AppPalette.surface)
            .border(
                width = AppBorder.hairline,
                color = AppPalette.line,
                shape = RoundedCornerShape(AppRadius.pill)
            )
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = AppPalette.accent,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = label,
            color = AppPalette.inkSoft,
            style = MaterialTheme.typography.labelMedium
        )
    }
}

// Real OAuth Web Client ID from Firebase Console, injected via .env / .env.example.
// The old placeholder value made every Google sign-in attempt fail silently.
private val WEB_CLIENT_ID: String = BuildConfig.FIREBASE_WEB_CLIENT_ID
