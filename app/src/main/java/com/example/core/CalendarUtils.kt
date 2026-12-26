package com.example.core

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.CalendarContract
import android.widget.Toast
import androidx.core.content.FileProvider
import java.io.File
import java.net.URLEncoder

/**
 * Exact Kotlin port of src/lib/calendar.ts plus native Android Calendar, Maps, and Share intents.
 */
object CalendarAndShareUtils {

    fun googleCalendarUrl(
        title: String,
        startMillis: Long,
        endMillis: Long,
        location: String,
        details: String = ""
    ): String {
        val dates = "${DateFormatters.formatIcsUtc(startMillis)}/${DateFormatters.formatIcsUtc(endMillis)}"
        return buildString {
            append("https://www.google.com/calendar/render?action=TEMPLATE")
            append("&text=").append(encode(title))
            append("&dates=").append(encode(dates))
            append("&location=").append(encode(location))
            append("&details=").append(encode(details))
        }
    }

    fun icsContent(
        title: String,
        startMillis: Long,
        endMillis: Long,
        location: String,
        details: String = ""
    ): String {
        return listOf(
            "BEGIN:VCALENDAR",
            "VERSION:2.0",
            "PRODID:-//SaleTAGr//EN",
            "BEGIN:VEVENT",
            "DTSTART:${DateFormatters.formatIcsUtc(startMillis)}",
            "DTEND:${DateFormatters.formatIcsUtc(endMillis)}",
            "SUMMARY:${escapeIcsText(title)}",
            "LOCATION:${escapeIcsText(location)}",
            "DESCRIPTION:${escapeIcsText(details)}",
            "END:VEVENT",
            "END:VCALENDAR"
        ).joinToString("\r\n")
    }

    private fun escapeIcsText(value: String): String {
        return value
            .replace("\\", "\\\\")
            .replace(",", "\\,")
            .replace(";", "\\;")
            .replace("\n", "\\n")
    }

    fun openUrl(context: Context, url: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "No app available to open link", Toast.LENGTH_SHORT).show()
        }
    }

    fun openGoogleMaps(context: Context, location: String) {
        val geoUri = Uri.parse("geo:0,0?q=${encode(location)}")
        val mapIntent = Intent(Intent.ACTION_VIEW, geoUri)
        try {
            context.startActivity(mapIntent)
        } catch (_: Exception) {
            openUrl(context, "https://maps.google.com/?q=${encode(location)}")
        }
    }

    fun openNativeCalendarInsert(
        context: Context,
        title: String,
        location: String,
        startMillis: Long,
        endMillis: Long,
        description: String
    ) {
        val intent = Intent(Intent.ACTION_INSERT).apply {
            data = CalendarContract.Events.CONTENT_URI
            putExtra(CalendarContract.Events.TITLE, title)
            putExtra(CalendarContract.Events.EVENT_LOCATION, location)
            putExtra(CalendarContract.Events.DESCRIPTION, description)
            putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, startMillis)
            putExtra(CalendarContract.EXTRA_EVENT_END_TIME, endMillis)
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            openUrl(context, googleCalendarUrl(title, startMillis, endMillis, location, description))
        }
    }

    fun shareIcsFile(
        context: Context,
        slug: String,
        title: String,
        location: String,
        startMillis: Long,
        endMillis: Long,
        description: String
    ) {
        val dir = File(context.cacheDir, "calendar").apply { mkdirs() }
        val file = File(dir, "$slug.ics")
        file.writeText(icsContent(title, startMillis, endMillis, location, description))
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/calendar"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Save or share calendar invite"))
    }

    fun shareText(context: Context, title: String, url: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, "$title\n$url")
        }
        context.startActivity(Intent.createChooser(intent, "Share sale link"))
    }

    fun facebookShareUrl(url: String): String =
        "https://www.facebook.com/sharer/sharer.php?u=${encode(url)}"

    fun whatsappShareUrl(url: String): String =
        "https://wa.me/?text=${encode(url)}"

    fun nextdoorShareUrl(url: String): String =
        "https://nextdoor.com/compose/?target=share&url=${encode(url)}"

    fun xShareUrl(url: String): String =
        "https://twitter.com/intent/tweet?url=${encode(url)}&text=${encode("Garage Sale!")}"

    private fun encode(value: String): String = URLEncoder.encode(value, "UTF-8")
}
