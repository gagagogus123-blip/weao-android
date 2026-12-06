package gg.weao.companion.data

import java.util.Locale

/**
 * Parsed price from strings such as "$2.80 Weekly", "$22.99 Lifetime" or
 * "$8.99 Monthly". Used only for a rough per-day comparison, not for billing.
 */
data class PriceInfo(
    val amount: Double,
    val currency: String,
    val periodDays: Int?,
    val lifetime: Boolean
) {
    val perDay: Double? get() = periodDays?.takeIf { it > 0 }?.let { amount / it }

    fun formattedPerDay(): String? {
        val value = perDay ?: return null
        return currency + String.format(Locale.US, "%.2f", value)
    }
}

private val pricePattern = Regex("""([$€£₽])\s*([0-9]+(?:[.,][0-9]+)?)""")
private val durationPattern = Regex(
    """(\d+)\s*(day|days|d|week|weeks|w|month|months|mo|year|years|y)"""
)

fun parsePriceInfo(cost: String?): PriceInfo? {
    val raw = cost?.trim().orEmpty()
    if (raw.isEmpty()) return null
    val match = pricePattern.find(raw) ?: return null
    val currency = match.groupValues[1]
    val amount = match.groupValues[2].replace(',', '.').toDoubleOrNull() ?: return null
    val lower = raw.lowercase(Locale.US)
    val lifetime = "lifetime" in lower || "навсегда" in lower
    val periodDays = when {
        lifetime -> null
        "week" in lower || "недел" in lower -> 7
        "month" in lower || "месяц" in lower -> 30
        "year" in lower || "год" in lower -> 365
        "day" in lower || "день" in lower || "дн" in lower -> 1
        else -> durationPattern.find(lower)?.let { duration ->
            val count = duration.groupValues[1].toIntOrNull() ?: return@let null
            when (duration.groupValues[2]) {
                "day", "days", "d" -> count
                "week", "weeks", "w" -> count * 7
                "month", "months", "mo" -> count * 30
                "year", "years", "y" -> count * 365
                else -> null
            }
        }
    }
    return PriceInfo(
        amount = amount,
        currency = currency,
        periodDays = periodDays,
        lifetime = lifetime
    )
}

/**
 * Sort key for "price per day": free is first, subscriptions use their real
 * daily price, and lifetime licenses are spread over a year for comparison.
 */
fun pricePerDayValue(exploit: Exploit): Double {
    if (exploit.free) return 0.0
    val info = parsePriceInfo(exploit.cost) ?: return Double.MAX_VALUE
    return info.perDay ?: if (info.lifetime) info.amount / 365.0 else Double.MAX_VALUE
}
