package com.mindmatrix.gramakhata.util

import android.content.Context
import android.content.Intent
import android.net.Uri

fun Context.sendSmsReminder(phone: String, message: String) {
    val intent = Intent(Intent.ACTION_SENDTO).apply {
        data = Uri.parse("smsto:${Uri.encode(phone)}")
        putExtra("sms_body", message)
    }
    startActivity(intent)
}

fun Context.sendWhatsAppReminder(message: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        setPackage("com.whatsapp")
        putExtra(Intent.EXTRA_TEXT, message)
    }
    runCatching {
        startActivity(intent)
    }.onFailure {
        shareText("Grama-Khata Reminder", message)
    }
}

fun Context.shareText(title: String, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    startActivity(Intent.createChooser(intent, title))
}
