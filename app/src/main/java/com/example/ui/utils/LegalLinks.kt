package com.example.ui.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

/**
 * Single source of truth for SmartRevise Play Store compliance & support links
 * hosted via GitHub Pages (docs/).
 */
object LegalLinks {
    const val SUPPORT_EMAIL = "zdpaliyal@gmail.com"
    const val PRIVACY_POLICY_URL = "https://jagdishpaliyaljat-dev.github.io/revision-space-/"
    const val TERMS_URL = "https://jagdishpaliyaljat-dev.github.io/revision-space-/terms.html"
    const val DELETE_ACCOUNT_URL = "https://jagdishpaliyaljat-dev.github.io/revision-space-/delete-account.html"
    const val SUPPORT_URL = "https://jagdishpaliyaljat-dev.github.io/revision-space-/support.html"

    fun openUrl(context: Context, url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "Unable to open link in browser.", Toast.LENGTH_SHORT).show()
        }
    }

    fun sendSupportEmail(context: Context, subject: String = "SmartRevise Support Request") {
        try {
            val intent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:$SUPPORT_EMAIL")
                putExtra(Intent.EXTRA_SUBJECT, subject)
            }
            context.startActivity(Intent.createChooser(intent, "Send Email"))
        } catch (_: Exception) {
            Toast.makeText(context, "No email app found. Contact: $SUPPORT_EMAIL", Toast.LENGTH_LONG).show()
        }
    }
}
