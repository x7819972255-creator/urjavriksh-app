package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import java.net.URLEncoder
import java.text.NumberFormat
import java.util.Locale

private val indiaLocale = Locale("en", "IN")

fun formatInr(amount: Int): String {
    val formatter = NumberFormat.getIntegerInstance(indiaLocale)
    return "₹${formatter.format(amount)}"
}

fun cleanPhoneDigits(raw: String): String {
    return raw.filter { it.isDigit() }
}

fun openWhatsApp(context: Context, rawPhone: String, message: String): Boolean {
    val digits = cleanPhoneDigits(rawPhone).ifBlank { "919876543210" }
    val encoded = URLEncoder.encode(message, "UTF-8")
    val waUri = Uri.parse("https://wa.me/$digits?text=$encoded")
    return runCatching {
        val intent = Intent(Intent.ACTION_VIEW, waUri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        true
    }.getOrDefault(false)
}

fun openDialer(context: Context, phone: String): Boolean {
    val uri = Uri.parse("tel:${phone.trim()}")
    return runCatching {
        val intent = Intent(Intent.ACTION_DIAL, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        true
    }.getOrDefault(false)
}

fun openWebsite(context: Context, website: String): Boolean {
    val url = if (website.startsWith("http://") || website.startsWith("https://")) {
        website
    } else {
        "https://$website"
    }
    return runCatching {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        true
    }.getOrDefault(false)
}

fun copyToClipboard(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
}
