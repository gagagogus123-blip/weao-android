package gg.weao.companion.util

import android.content.Context
import android.text.format.DateUtils
import java.time.Instant
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

object WeaoDates {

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

    fun relative(timestamp: Long?): String? {
        if (timestamp == null || timestamp <= 0L) return null
        return DateUtils.getRelativeTimeSpanString(
            timestamp,
            System.currentTimeMillis(),
            DateUtils.MINUTE_IN_MILLIS,
            DateUtils.FORMAT_ABBREV_RELATIVE
        ).toString()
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
