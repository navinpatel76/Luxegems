package com.navin.luxegems.ui.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.net.toUri

object LuxeIntents {

    fun dialPhone(context: Context, phone: String) {
        val cleaned = phone.filter { it.isDigit() || it == '+' }
        if (cleaned.isBlank()) return
        context.startActivity(Intent(Intent.ACTION_DIAL, "tel:$cleaned".toUri()))
    }

    fun openWhatsApp(context: Context, number: String, message: String = "") {
        val digits = number.filter { it.isDigit() }
        val encodedMessage = Uri.encode(message)
        val appIntent = Intent(Intent.ACTION_VIEW).apply {
            data = if (digits.isNotBlank()) {
                "whatsapp://send?phone=$digits&text=$encodedMessage".toUri()
            } else {
                "whatsapp://send?text=$encodedMessage".toUri()
            }
        }
        val webUri = when {
            digits.isNotBlank() && message.isNotBlank() ->
                "https://web.whatsapp.com/send?phone=$digits&text=$encodedMessage"
            digits.isNotBlank() ->
                "https://web.whatsapp.com/send?phone=$digits"
            message.isNotBlank() ->
                "https://web.whatsapp.com/send?text=$encodedMessage"
            else -> "https://web.whatsapp.com/"
        }.toUri()
        runCatching {
            context.startActivity(appIntent)
        }.onFailure {
            context.startActivity(Intent(Intent.ACTION_VIEW, webUri))
        }
    }

    fun sendEmail(context: Context, email: String, subject: String = "LuxeGems Enquiry") {
        if (email.isBlank()) return
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = "mailto:".toUri()
            putExtra(Intent.EXTRA_EMAIL, arrayOf(email))
            putExtra(Intent.EXTRA_SUBJECT, subject)
        }
        context.startActivity(Intent.createChooser(intent, "Send email"))
    }

    fun openMaps(context: Context, lat: Double, lng: Double, label: String) {
        val uri = "geo:$lat,$lng?q=$lat,$lng(${Uri.encode(label)})".toUri()
        context.startActivity(Intent(Intent.ACTION_VIEW, uri))
    }

    fun openDirections(context: Context, lat: Double, lng: Double) {
        val uri = "google.navigation:q=$lat,$lng".toUri()
        context.startActivity(Intent(Intent.ACTION_VIEW, uri))
    }

    fun openUrl(context: Context, url: String) {
        if (url.isBlank()) return
        context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
    }

    fun shareApp(context: Context, message: String, url: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, "$message\n$url")
        }
        context.startActivity(Intent.createChooser(intent, "Share LuxeGems"))
    }

    fun rateApp(context: Context, packageName: String) {
        val marketUri = "market://details?id=$packageName".toUri()
        val webUri = "https://play.google.com/store/apps/details?id=$packageName".toUri()
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, marketUri))
        }.onFailure {
            context.startActivity(Intent(Intent.ACTION_VIEW, webUri))
        }
    }
}
