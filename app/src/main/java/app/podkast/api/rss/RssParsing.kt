package app.podkast.api.rss

import androidx.core.text.isDigitsOnly
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.time.Instant
import java.util.Locale

fun parsePubDate(pubDate: String): Long {
    try {
        val dateFormatterRssPubDate: DateFormat =
            SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss Z", Locale.ENGLISH)

        var pubDateInstant = dateFormatterRssPubDate.parse(pubDate)?.toInstant()
        if(pubDateInstant == null) pubDateInstant = Instant.parse(pubDate)

        return pubDateInstant.epochSecond
    } catch(e: Exception) {
        e.printStackTrace()
    }

    return -1
}

/**
 * Returns duration in seconds
 */
fun parseItunesDuration(duration: String): Int {
    try {
        if(duration.isEmpty())
            return 0

        if(duration.isDigitsOnly())
            return duration.toInt()

        if(duration.contains(":")) {
            val parts = duration.split(":")
            if(parts.size == 2) return parts[0].toInt() * 60 + parts[1].toInt()
            return parts[0].toInt() * 3600 + parts[1].toInt() * 60 + parts[2].toInt()
        } else {
            val hourRegex = """(\d+)\s*H""".toRegex(RegexOption.IGNORE_CASE)
            val minRegex = """(\d+)\s*M""".toRegex(RegexOption.IGNORE_CASE)
            val secRegex = """(\d+)\s*S""".toRegex(RegexOption.IGNORE_CASE)

            val hours = hourRegex.find(duration)?.groupValues?.get(1)?.toLong() ?: 0L
            val minutes = minRegex.find(duration)?.groupValues?.get(1)?.toLong() ?: 0L
            val seconds = secRegex.find(duration)?.groupValues?.get(1)?.toLong() ?: 0L

            return ((hours * 3600) + (minutes * 60) + seconds).toInt()
        }
    } catch(e: Exception) {
        // return one hour as fallback to enable import even when duration is malformatted
        e.printStackTrace()
        return 3600
    }
}
