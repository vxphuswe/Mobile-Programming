package com.example.contactapp.utils

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri

object ExternalIntents {
    fun openDialer(context: Context, phoneNumber: String): Boolean {
        val intent = Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", phoneNumber.trim(), null))
        return launchSafely(context, intent)
    }

    fun openSms(context: Context, phoneNumber: String): Boolean {
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:${Uri.encode(phoneNumber.trim())}"))
        return launchSafely(context, intent)
    }

    fun openEmail(context: Context, email: String): Boolean {
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${Uri.encode(email.trim())}"))
        return launchSafely(context, intent)
    }

    private fun launchSafely(context: Context, intent: Intent): Boolean {
        return try {
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        }
    }
}
