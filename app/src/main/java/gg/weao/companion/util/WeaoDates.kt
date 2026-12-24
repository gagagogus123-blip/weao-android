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

    private val relativeWords = listOf(
        "yesterday", "today", "tomorrow", "just now", "in ",
        "вчера", "сегодня", "завтра", "только что", "через ",
        "вчора", "сьогодні", "завтра", "щойно",
        "gestern", "heute", "morgen", "vor ", "in ",
        "ayer", "hoy", "hace ", "en ",
        "hier", "aujourd", "il y a ", "dans ",
        "ontem", "hoje", "há ", "em ",
        "dün", "bugün", "şimdi"
    )

    internal fun shouldLowercaseRelative(value: String): Boolean {
        val lower = value.lowercase(Locale.ROOT)
        return relativeWords.any { lower.startsWith(it) }
    }

    /**
     * Same as [relative], but suitable after a label: "Updated: yesterday"
     * instead of "Updated: Yesterday", while preserving capitalized month
     * names such as "December 15" or "October 22".
     */
    fun relativeLower(timestamp: Long?): String? {
        val value = relative(timestamp) ?: return null
        if (value.isEmpty() || !shouldLowercaseRelative(value)) return value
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
