package com.example.services

/**
 * Pure-Kotlin helpers for validating Google Sign-In configuration, classifying
 * auth errors, and producing actionable diagnostics without Android dependencies.
 */
object AuthErrorMapper {
    const val PREF_KEY_GUEST_CONTINUE = "guest_continue"

    fun isWebClientIdConfigured(clientId: String): Boolean {
        val trimmed = clientId.trim()
        return trimmed.isNotEmpty() &&
            !trimmed.startsWith("MY_", ignoreCase = true) &&
            trimmed.endsWith(".apps.googleusercontent.com")
    }

    fun isLikelyOfflineError(message: String): Boolean =
        message.contains("offline", ignoreCase = true) ||
            message.contains("unavailable", ignoreCase = true)

    fun mapGoogleSignInStatusCode(
        statusCode: Int,
        packageName: String,
        sha1: String?,
        webClientIdPresent: Boolean
    ): String {
        if (!webClientIdPresent) {
            return "Google sign-in is missing a valid Web OAuth Client ID (FIREBASE_WEB_CLIENT_ID)."
        }
        return when (statusCode) {
            10 -> {
                val certLine = sha1?.let { "\nSHA-1: $it" } ?: "\nSHA-1: (unavailable)"
                "Google sign-in configuration error (code 10). Register this Android app in Firebase Console (revision-space-3dea1):\nPackage: $packageName$certLine"
            }
            12500 -> "Google sign-in failed (code 12500). Verify Google Sign-In is enabled with a support email in Firebase Console and Play Services is up to date."
            12501 -> "Sign-in was canceled."
            12502 -> "Sign-in is already in progress. Please wait a moment."
            7 -> "Network error. Please check your internet connection and try again."
            8 -> "Google Play Services encountered an internal error. Please try again."
            else -> "Google sign-in failed (code $statusCode). Please try again or continue as guest."
        }
    }

    fun shouldShowCopyDiagnostics(errorMessage: String): Boolean =
        errorMessage.contains("code 10", ignoreCase = true) ||
            errorMessage.contains("SHA-1", ignoreCase = true)
}
