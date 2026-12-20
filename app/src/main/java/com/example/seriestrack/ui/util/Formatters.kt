package com.example.seriestrack.ui.util

import androidx.annotation.StringRes
import com.example.seriestrack.R
import java.text.DateFormat
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

// java.time demande l'API 26, on utilise java.text (minSdk 24)

private val GMT: TimeZone = TimeZone.getTimeZone("GMT")

private fun parser(pattern: String) = SimpleDateFormat(pattern, Locale.US).apply {
    timeZone = GMT
    isLenient = false
}

// Exemple : "2014-10-07" devient "7 oct. 2014"
fun formatDate(raw: String?): String? {
    if (raw.isNullOrBlank()) return null
    return try {
        val date = parser("yyyy-MM-dd").parse(raw) ?: return raw
        DateFormat.getDateInstance(DateFormat.MEDIUM, Locale.getDefault())
            .apply { timeZone = GMT }
            .format(date)
    } catch (_: ParseException) {
        raw
    }
}

// Date GMT convertie dans le fuseau du téléphone
fun formatAirDate(raw: String?): String? {
    if (raw.isNullOrBlank()) return null
    return try {
        val date = parser("yyyy-MM-dd HH:mm:ss").parse(raw) ?: return raw
        DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT, Locale.getDefault())
            .format(date)
    } catch (_: ParseException) {
        formatDate(raw.substringBefore(' '))
    }
}

fun formatAirDay(raw: String?): String? = formatDate(raw?.substringBefore(' '))

// Renvoie null si la série n'est pas notée
fun formatRating(raw: String?): String? {
    val value = raw?.toDoubleOrNull()?.takeIf { it > 0.0 } ?: return null
    return String.format(Locale.getDefault(), "%.1f", value)
}

@StringRes
fun statusLabelRes(status: String?): Int? = when (status?.lowercase(Locale.US)) {
    "running" -> R.string.status_running
    "ended" -> R.string.status_ended
    "canceled/ended", "canceled", "cancelled" -> R.string.status_canceled
    "to be determined" -> R.string.status_tbd
    "in development" -> R.string.status_in_development
    "new series" -> R.string.status_new
    else -> null
}

// Complète l'URL si l'API renvoie un chemin relatif
fun imageUrl(path: String?): String? = when {
    path.isNullOrBlank() -> null
    path.startsWith("http") -> path
    else -> "https://static.episodate.com/" + path.trimStart('/')
}
