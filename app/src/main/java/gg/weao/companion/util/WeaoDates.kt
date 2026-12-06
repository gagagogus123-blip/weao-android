package gg.weao.companion.util

import android.content.Context
import android.text.format.DateUtils
import java.time.Instant
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

object WeaoDates {

    private val supportedLanguages = setOf("en", "ru", "es", "pt", "de", "fr", "tr", "uk")

    @Volatile
    private var dateLocale: Locale = Locale.ENGLISH

    /**
     * DateUtils uses Locale.getDefault(), not the app resource locale. Keep a
     * locale that matches the app language; unsupported languages fall back
     * to English, just like the resources do.
     */
    fun updateLocale(context: Context) {
        val requested = context.resources.configuration.locales[0]
        dateLocale = if (requested.language in supportedLanguages) requested else Locale.ENGLISH
    }

    private val patterns = listOf(
        "M/d/yyyy 'at' h:mm a z",
        "M/d/yyyy 'at' h:mm:ss a z",
        "M/d/yyyy, h:mm a z",
        "M/d/yyyy, h:mm:ss a z",
        "M/d/yyyy 'at' h:mm a",
        "M/d/yyyy, h:mm:ss a"
    )

    fun parse(raw: String?): Long? {
        if (raw.isNullOrBlank()) return null
        if (raw.contains("T")) {
            runCatching { return Instant.parse(raw).toEpochMilli() }
        }
        for (pattern in patterns) {
            val parsed = runCatching {
                SimpleDateFormat(pattern, Locale.US).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                    isLenient = true
                }.parse(raw)?.time
            }.getOrNull()
            if (parsed != null) return parsed
        }
        return null
    }

    @Synchronized
    fun relative(timestamp: Long?): String? {
        if (timestamp == null || timestamp <= 0L) return null
        val previous = Locale.getDefault()
        return try {
            Locale.setDefault(dateLocale)
            DateUtils.getRelativeTimeSpanString(
                timestamp,
                System.currentTimeMillis(),
                DateUtils.MINUTE_IN_MILLIS,
                DateUtils.FORMAT_ABBREV_RELATIVE
            ).toString()
        } finally {
            Locale.setDefault(previous)
        }
    }

    /**
     * Same as [relative], but suitable after a label: "Updated: yesterday"
     * instead of "Updated: Yesterday". The first character is lowercased in
     * the app language; languages whose relative dates start with a digit are
     * unchanged.
     */
    fun relativeLower(timestamp: Long?): String? {
        val value = relative(timestamp) ?: return null
        if (value.isEmpty()) return value
        return value.replaceFirstChar { it.lowercase(dateLocale) }
    }

    fun absolute(context: Context, timestamp: Long?): String? {
        if (timestamp == null || timestamp <= 0L) return null
        return DateUtils.formatDateTime(
            context,
            timestamp,
            DateUtils.FORMAT_SHOW_DATE or
                DateUtils.FORMAT_SHOW_TIME or
                DateUtils.FORMAT_ABBREV_MONTH or
                DateUtils.FORMAT_ABBREV_TIME
        )
    }
}
