package com.example.ui.screens.auth

import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.ui.theme.AppPalette
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Modern redesigned login screen with improved visual hierarchy,
 * cleaner typography, and enhanced accessibility.
 *
 * Visual design:
 * - Full-bleed background with branded gradient
 * - Elevated card with subtle depth
 * - Branded CTA button
 * - Spacing scale from AppSpacing (4dp base grid)
 * - Semantic color usage (Danger, Surface text)
 */
@Composable
fun LoginScreen(
    onSignedIn: (String) -> Unit,
    onGuestContinue: () -> Unit,
    onSignInFailed: (String) -> Unit = {},
    isLoading: Boolean = false,
    errorMessage: String? = null
) {
    val context = LocalContext.current
    val gso = remember {
        GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(WEB_CLIENT_ID)
            .requestEmail()
            .build()
    }
    val googleSignInClient = remember { GoogleSignIn.getClient(context, gso) }

    // Google's own sign-in dialog can spin forever when Play Services cannot reach
    // the network. Track whether we are waiting for it so we can fall back safely.
    var awaitingGoogle by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        awaitingGoogle = false
        try {
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            val account = task.getResult(ApiException::class.java)
            val idToken = account.idToken
            if (idToken != null) {
                onSignedIn(idToken)
            } else {
                onSignInFailed("Google didn't return a sign-in token. Please try again, or continue as guest.")
            }
        } catch (e: ApiException) {
            val msg = when (e.statusCode) {
                10 -> "Google sign-in config error (code 10). Is app ke liye Firebase/Google Cloud me Android OAuth client (package + SHA-1) missing/mismatch hai. Abhi Guest mode use karein."
                12501 -> "Sign-in cancel ho gaya."
                7 -> "Network error. Internet check karke dobara try karein."
                else -> "Google sign-in failed (code ${e.statusCode}). Aap Guest mode me continue kar sakte hain."
            }
            onSignInFailed(msg)
        } catch (e: Exception) {
            onSignInFailed("Sign-in failed: ${e.localizedMessage ?: "unknown error"}. Aap Guest mode me continue kar sakte hain.")
        }
    }

    val scope = rememberCoroutineScope()

    /**
     * Opens Google's sign-in dialog. When [forceAccountChooser] is set the cached
     * Google session is cleared first, so Google always shows its account picker
     * instead of silently reusing the previously used Gmail ID.
     */
    fun startGoogleSignIn(forceAccountChooser: Boolean) {
        // Launching Google's dialog while offline makes it hang on its own
        // spinner. Skip it and go straight into the app in that case.
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE)
            as? android.net.ConnectivityManager
        val network = cm?.activeNetwork
        val caps = network?.let { cm?.getNetworkCapabilities(it) }
        val online = caps?.hasCapability(
            android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET
        ) == true
        if (!online) {
            onGuestContinue()
            return
        }

        awaitingGoogle = true
        scope.launch {
            if (forceAccountChooser) {
                // Bounded: a slow Play Services must not stall the login button.
                withTimeoutOrNull(8_000L) {
                    runCatching { googleSignInClient.signOut().await() }
                }
            }
            try {
                launcher.launch(googleSignInClient.signInIntent)
            } catch (e: Exception) {
                awaitingGoogle = false
                onSignInFailed("Could not start Google sign-in. Please continue as guest.")
            }
        }
    }

    // If Google's dialog never returns (offline / Play Services issue), don't leave
    // the user staring at its spinner: continue into the app as a guest instead.
    LaunchedEffect(awaitingGoogle) {
        if (awaitingGoogle) {
            kotlinx.coroutines.delay(15000L)
            if (awaitingGoogle) {
                awaitingGoogle = false
                onGuestContinue()
            }
        }
    }

    // --- helper: spaced text with consistent vertical rhythm (4dp base grid) ---
    @Composable
    fun SpacedText(
        text: String,
        color: Color = AppPalette.Ink,
        fontSize: sp = 16.sp,
        fontWeight: FontWeight = FontWeight.Normal,
        textAlign: TextAlign = TextAlign.Center,
        letterSpacing: Float? = null,
        marginTop: dp = AppSpacing.xs,
        marginBottom: dp = AppSpacing.xs
    ) {
        Text(
            text = text,
            color = color,
            fontSize = fontSize,
            fontWeight = fontWeight,
            textAlign = textAlign,
            letterSpacing = letterSpacing,
            modifier = Modifier
                .padding(top = marginTop, bottom = marginBottom)
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colorList = listOf(AppPalette.BrandLight, AppPalette.Surface),
                    start = Alignment(0f, 0f),
                    end = Alignment(0f, 1f)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(AppSpacing.md),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // ------- Brand badge / app mark -------
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .clip(RoundedCornerShape(AppRadius.sm))
                    .background(
                        Brush.horizontalGradient(
                            colorList = listOf(
                                Color.Transparent,
                                AppPalette.Brand,
                                AppPalette.Brand,
                                Color.Transparent
                            ),
                            start = Alignment(0f, 0f),
                            end = Alignment(1f, 0f)
                        )
                    )
            ) {
                Icon(
                    Icons.Default.School,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(44.dp)
                )
            }

            Spacer(modifier = Modifier.height(AppSpacing.lg))

            // ------- Header text -------
            SpacedText(
                text = "Revision Space",
                color = Color.White,
                fontSize = 34.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.5f,
                marginTop = AppSpacing.xs,
                marginBottom = AppSpacing.xs
            )

            SpacedText(
                text = "Revise Smarter. Achieve Faster.",
                color = AppPalette.Ink.copy(alpha = 0.85f),
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                marginBottom = AppSpacing.xl
            )

            // ------- Error message -------
            if (errorMessage != null) {
                SpacedText(
                    text = errorMessage,
                    color = AppPalette.Danger,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    marginTop = AppSpacing.xs,
                    marginBottom = AppSpacing.lg
                )
            }

            // ------- Google CTA button -------
            Button(
                onClick = { startGoogleSignIn(forceAccountChooser = false) },
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(AppSpacing.lg),
                shape = RoundedCornerShape(AppRadius.button),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = AppPalette.Brand
                )
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(AppSpacing.lg),
                        color = AppPalette.Brand,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        "Continue with Google",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(AppSpacing.sm))

            // ------- Alternative account link -------
            TextButton(
                onClick = { startGoogleSignIn(forceAccountChooser = true) },
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth().testTag("login_use_another_account_button")
            ) {
                Text(
                    "Use another Google account",
                    color = AppPalette.Ink.copy(alpha = 0.85f),
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp
                )
            }

            Spacer(modifier = Modifier.height(AppSpacing.sm))

            // ------- Guest continue button -------
            TextButton(
                onClick = onGuestContinue,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "Continue as Guest",
                    color = AppPalette.Ink.copy(alpha = 0.8f),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
            }

            Spacer(modifier = Modifier.height(AppSpacing.xxl))

            // ------- Terms link -------
            Text(
                text = "By continuing you agree to our Terms & Privacy Policy.",
                color = AppPalette.Ink.copy(alpha = 0.55f),
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("login_terms_policy")
            )
        }
    }
}

// Real OAuth Web Client ID from Firebase Console, injected via .env / .env.example.
private val WEB_CLIENT_ID: String = BuildConfig.FIREBASE_WEB_CLIENT_ID
