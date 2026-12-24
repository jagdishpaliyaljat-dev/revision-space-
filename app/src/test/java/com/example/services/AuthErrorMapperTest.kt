package com.example.services

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthErrorMapperTest {

    @Test
    fun isWebClientIdConfigured_validatesExpectedFormat() {
        assertTrue(
            AuthErrorMapper.isWebClientIdConfigured(
                "290945938312-deic56tdbp4ji23sql7ntrblka6fo4ei.apps.googleusercontent.com"
            )
        )
        assertFalse(AuthErrorMapper.isWebClientIdConfigured(""))
        assertFalse(AuthErrorMapper.isWebClientIdConfigured("   "))
        assertFalse(AuthErrorMapper.isWebClientIdConfigured("MY_WEB_CLIENT_ID.apps.googleusercontent.com"))
        assertFalse(AuthErrorMapper.isWebClientIdConfigured("not-a-google-client-id"))
    }

    @Test
    fun mapGoogleSignInStatusCode_code10IncludesPackageAndSha1() {
        val message = AuthErrorMapper.mapGoogleSignInStatusCode(
            statusCode = 10,
            packageName = "com.smartrevise.app",
            sha1 = "D0:E3:D8:23:6C:40:52:E3:EC:30:D3:D7:2E:3B:2A:02:6D:9F:DE:C2",
            webClientIdPresent = true
        )
        assertTrue(message.contains("code 10"))
        assertTrue(message.contains("com.smartrevise.app"))
        assertTrue(message.contains("D0:E3:D8:23:6C:40:52:E3:EC:30:D3:D7:2E:3B:2A:02:6D:9F:DE:C2"))
        assertTrue(message.contains("revision-space-3dea1"))
        assertTrue(AuthErrorMapper.shouldShowCopyDiagnostics(message))
    }

    @Test
    fun mapGoogleSignInStatusCode_code10HandlesNullSha1() {
        val message = AuthErrorMapper.mapGoogleSignInStatusCode(
            statusCode = 10,
            packageName = "com.smartrevise.app",
            sha1 = null,
            webClientIdPresent = true
        )
        assertTrue(message.contains("Package: com.smartrevise.app"))
        assertTrue(message.contains("SHA-1: (unavailable)"))
    }

    @Test
    fun mapGoogleSignInStatusCode_missingWebClientIdReturnsConfigError() {
        val message = AuthErrorMapper.mapGoogleSignInStatusCode(
            statusCode = 12500,
            packageName = "com.smartrevise.app",
            sha1 = null,
            webClientIdPresent = false
        )
        assertTrue(message.contains("FIREBASE_WEB_CLIENT_ID"))
    }

    @Test
    fun mapGoogleSignInStatusCode_mapsCommonCodesToEnglishMessages() {
        assertEquals(
            "Sign-in was canceled.",
            AuthErrorMapper.mapGoogleSignInStatusCode(12501, "com.smartrevise.app", null, true)
        )
        assertTrue(
            AuthErrorMapper.mapGoogleSignInStatusCode(12500, "com.smartrevise.app", null, true)
                .contains("12500")
        )
        assertTrue(
            AuthErrorMapper.mapGoogleSignInStatusCode(12502, "com.smartrevise.app", null, true)
                .contains("already in progress")
        )
        assertTrue(
            AuthErrorMapper.mapGoogleSignInStatusCode(7, "com.smartrevise.app", null, true)
                .contains("Network error")
        )
        assertTrue(
            AuthErrorMapper.mapGoogleSignInStatusCode(8, "com.smartrevise.app", null, true)
                .contains("internal error")
        )
        val unknown = AuthErrorMapper.mapGoogleSignInStatusCode(99, "com.smartrevise.app", null, true)
        assertTrue(unknown.contains("code 99"))
        assertFalse(AuthErrorMapper.shouldShowCopyDiagnostics(unknown))
    }

    @Test
    fun isLikelyOfflineError_matchesOnlyOfflineAndUnavailable() {
        assertTrue(AuthErrorMapper.isLikelyOfflineError("Client is offline"))
        assertTrue(AuthErrorMapper.isLikelyOfflineError("UNAVAILABLE: Unable to resolve host"))
        assertFalse(AuthErrorMapper.isLikelyOfflineError("Sign-in timed out"))
        assertFalse(AuthErrorMapper.isLikelyOfflineError("Your account has been suspended"))
    }

    @Test
    fun shouldShowCopyDiagnostics_detectsOnlyConfigDiagnostics() {
        assertTrue(AuthErrorMapper.shouldShowCopyDiagnostics("Config error (code 10)"))
        assertTrue(AuthErrorMapper.shouldShowCopyDiagnostics("Missing SHA-1 fingerprint"))
        assertFalse(AuthErrorMapper.shouldShowCopyDiagnostics("Sign-in was canceled."))
        assertFalse(AuthErrorMapper.shouldShowCopyDiagnostics("Network error."))
    }
}
