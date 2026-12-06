package gg.weao.companion.data

import android.text.Html
import gg.weao.companion.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.util.concurrent.TimeUnit

enum class FunPayLotTerm {
    LIFETIME,
    DAYS_7,
    DAYS_30,
    DAYS_60,
    OTHER
}

data class FunPayLot(
    val id: String,
    val exploitTitle: String?,
    val displayName: String,
    val term: FunPayLotTerm,
    val platform: String? = null,
    val price: String? = null,
    val priceValue: Double? = null
)

data class FunPayAvailability(
    val lots: List<FunPayLot>,
    val stock: Map<String, Int>,
    val parsedLots: Int
)

object FunPaySeller {

    const val PROFILE_URL = "https://funpay.com/users/5934433/"

    fun lotUrl(id: String): String = "https://funpay.com/lots/offer?id=$id"

    /**
     * Fallback metadata used before the first live check and as a safety net if
     * FunPay changes its markup. Successful checks replace this list with the
     * lots currently present on the seller page.
     */
    val lots: List<FunPayLot> = listOf(
        FunPayLot(
            id = "40245486",
            exploitTitle = "Potassium",
            displayName = "Potassium Executor",
            term = FunPayLotTerm.LIFETIME
        ),
        FunPayLot(
            id = "75933728",
            exploitTitle = "Delta",
            displayName = "Delta Executor",
            term = FunPayLotTerm.DAYS_30,
            platform = "Android"
        ),
        FunPayLot(
            id = "75933855",
            exploitTitle = "Delta",
            displayName = "Delta Executor",
            term = FunPayLotTerm.DAYS_30,
            platform = "iOS"
        ),
        FunPayLot(
            id = "71357943",
            exploitTitle = "Real",
            displayName = "Real Executor",
            term = FunPayLotTerm.DAYS_7
        ),
        FunPayLot(
            id = "71358024",
            exploitTitle = "Real",
            displayName = "Real Executor",
            term = FunPayLotTerm.DAYS_30
        ),
        FunPayLot(
            id = "65450801",
            exploitTitle = "Synapse Z",
            displayName = "Synapse Z Executor",
            term = FunPayLotTerm.DAYS_7
        ),
        FunPayLot(
            id = "65450830",
            exploitTitle = "Synapse Z",
            displayName = "Synapse Z Executor",
            term = FunPayLotTerm.DAYS_30
        ),
        FunPayLot(
            id = "63715071",
            exploitTitle = "Matcha",
            displayName = "Matcha External",
            term = FunPayLotTerm.LIFETIME
        ),
        FunPayLot(
            id = "33935476",
            exploitTitle = "Matcha",
            displayName = "Matcha External PRO",
            term = FunPayLotTerm.LIFETIME
        ),
        FunPayLot(
            id = "36073110",
            exploitTitle = "Volt",
            displayName = "Volt Executor",
            term = FunPayLotTerm.DAYS_7
        ),
        FunPayLot(
            id = "36073145",
            exploitTitle = "Volt",
            displayName = "Volt Executor",
            term = FunPayLotTerm.DAYS_30
        ),
        FunPayLot(
            id = "64613640",
            exploitTitle = "Volt",
            displayName = "Volt Farmer Executor",
            term = FunPayLotTerm.DAYS_7
        ),
        FunPayLot(
            id = "71977597",
            exploitTitle = "Volt",
            displayName = "Volt X Farmer Tool",
            term = FunPayLotTerm.DAYS_7
        ),
        FunPayLot(
            id = "26929482",
            exploitTitle = "Wave",
            displayName = "Wave Executor",
            term = FunPayLotTerm.DAYS_7
        ),
        FunPayLot(
            id = "28416078",
            exploitTitle = "Wave",
            displayName = "Wave Executor",
            term = FunPayLotTerm.DAYS_30
        ),
        FunPayLot(
            id = "66494687",
            exploitTitle = null,
            displayName = "XenHub V5",
            term = FunPayLotTerm.LIFETIME
        ),
        FunPayLot(
            id = "41733146",
            exploitTitle = null,
            displayName = "Arox Hub · Deepwoken / Heian",
            term = FunPayLotTerm.OTHER
        ),
        FunPayLot(
            id = "37237914",
            exploitTitle = null,
            displayName = "nousigi hub",
            term = FunPayLotTerm.DAYS_60
        )
    )

    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(18, TimeUnit.SECONDS)
        .build()

    private val USER_AGENT =
        "WEAO-Android/${BuildConfig.VERSION_NAME} (gg.weao.companion)"

    private val lotAnchor = Regex(
        """<a[^>]*href="https://funpay\.com/lots/offer\?id=(\d+)"[^>]*class="tc-item"[^>]*>(.*?)</a>""",
        setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE)
    )

    private val lotTitle = Regex(
        """<div class="tc-desc-text">(.*?)</div>""",
        setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE)
    )

    private val lotAmount = Regex(
        """<div class="tc-amount[^"]*">\s*(\d+)\s*</div>""",
        RegexOption.IGNORE_CASE
    )

    private val lotPrice = Regex(
        """<div class="tc-price"[^>]*>.*?<div>\s*([^<]+?)\s*<span class="unit">([^<]+)</span>""",
        setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE)
    )

    private val lotPriceValue = Regex(
        "<div class=\"tc-price\"[^>]*data-s=\"([0-9.]+)\"",
        RegexOption.IGNORE_CASE
    )

    private val strongKeywords = listOf(
        "executor",
        "external",
        "hub",
        "key",
        "ключ",
        "injector",
        "cheat",
        "чит",
        "farmer",
        "macro",
        "script",
        "tool",
        "exploit"
    )

    private val accountKeywords = listOf(
        "аккаунт",
        "account",
        "voice chat",
        "войс",
        "4 letter",
        "4 буквы",
        "верификац",
        "verification"
    )

    private val cutMarkers = listOf(
        "АВТОВЫДАЧА",
        "Официальный продавец",
        "ПОДАРОК",
        "ДОПОЛНЕНИЕ"
    )

    suspend fun fetchAvailability(
        knownExploitTitles: List<String> = emptyList()
    ): FunPayAvailability = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url(PROFILE_URL)
            .header("User-Agent", USER_AGENT)
            .header("Accept-Language", "ru-RU,ru;q=0.9,en;q=0.7")
            // Ask FunPay for ruble prices in this HTTP session.
            .header("Cookie", "cy=rub")
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw IOException("HTTP ${response.code}")
            val html = response.body?.string().orEmpty()
            val parsed = parseSellerPage(html, knownExploitTitles)
            if (parsed.parsedLots == 0) throw IOException("No lots parsed")
            parsed
        }
    }

    internal fun parseSellerPage(
        html: String,
        knownExploitTitles: List<String> = emptyList()
    ): FunPayAvailability {
        val stock = mutableMapOf<String, Int>()
        val parsedLotsList = mutableListOf<FunPayLot>()
        var parsedLots = 0
        val curatedById = lots.associateBy { it.id }
        val knownTitles = (knownExploitTitles + lots.mapNotNull { it.exploitTitle })
            .filter { it.isNotBlank() }
            .distinctBy { it.lowercase() }

        lotAnchor.findAll(html).forEach { match ->
            parsedLots++
            val id = match.groupValues[1]
            val block = match.groupValues[2]
            val rawTitle = lotTitle.find(block)
                ?.groupValues
                ?.get(1)
                ?.let { decode(it) }
                ?.trim()
                .orEmpty()
            if (rawTitle.isBlank()) return@forEach
            if (!isRelevantLot(rawTitle, knownTitles)) return@forEach

            val count = lotAmount.find(block)
                ?.groupValues
                ?.get(1)
                ?.toIntOrNull()
                ?: 0
            if (count > 0) stock[id] = count

            val curated = curatedById[id]
            val price = parsePrice(block)
            val priceValue = parsePriceValue(block)
            val lot = if (curated != null) {
                curated.copy(price = price, priceValue = priceValue)
            } else {
                FunPayLot(
                    id = id,
                    exploitTitle = matchExploitTitle(rawTitle, knownTitles),
                    displayName = cleanTitle(rawTitle),
                    term = inferTerm(rawTitle),
                    platform = inferPlatform(rawTitle),
                    price = price,
                    priceValue = priceValue
                )
            }
            parsedLotsList += lot
        }

        return FunPayAvailability(
            lots = parsedLotsList,
            stock = stock,
            parsedLots = parsedLots
        )
    }

    private fun isRelevantLot(rawTitle: String, knownTitles: List<String>): Boolean {
        val lower = rawTitle.lowercase()
        if (strongKeywords.any { lower.contains(it) }) return true
        if (accountKeywords.any { lower.contains(it) }) return false
        return knownTitles.any { containsWord(lower, it) }
    }

    private fun matchExploitTitle(rawTitle: String, knownTitles: List<String>): String? {
        val lower = rawTitle.lowercase()
        return knownTitles
            .sortedByDescending { it.length }
            .firstOrNull { containsWord(lower, it) }
    }

    private fun containsWord(haystack: String, needle: String): Boolean {
        if (needle.isBlank()) return false
        val pattern = "(?<![\\p{L}\\p{N}])${Regex.escape(needle.lowercase())}(?![\\p{L}\\p{N}])"
        return Regex(pattern).containsMatchIn(haystack)
    }

    private fun parsePrice(block: String): String? {
        val match = lotPrice.find(block) ?: return null
        val value = decode(match.groupValues[1]).trim()
        val unit = decode(match.groupValues[2]).trim()
        if (value.isBlank()) return null
        return listOf(value, unit)
            .filter { it.isNotBlank() }
            .joinToString(" ")
            .ifBlank { null }
    }

    private fun parsePriceValue(block: String): Double? =
        lotPriceValue.find(block)
            ?.groupValues
            ?.get(1)
            ?.replace(',', '.')
            ?.toDoubleOrNull()

    private fun cleanTitle(rawTitle: String): String {
        var title = rawTitle
        val cut = cutMarkers
            .map { marker -> title.indexOf(marker, ignoreCase = true) }
            .filter { it > 0 }
            .minOrNull()
        if (cut != null) title = title.substring(0, cut)
        return title
            .replace(
                Regex("(?i),\\s*(Коды|Услуги|Аккаунты|Гайды|Продажа)\\s*$"),
                ""
            )
            .replace(Regex("[\\p{So}\\p{Sk}\\p{Cn}]"), "")
            .replace(Regex("[\\uFE0F\\u200B-\\u200F\\u2060]"), "")
            .replace(Regex("\\s+"), " ")
            .trim()
            .trim('+', '-', '—', '|', ',', ' ')
            .take(80)
            .trim()
            .ifBlank { rawTitle.take(80) }
    }

    private fun inferTerm(rawTitle: String): FunPayLotTerm {
        val lower = rawTitle.lowercase()
        return when {
            lower.contains("навсегда") || lower.contains("lifetime") ->
                FunPayLotTerm.LIFETIME
            lower.contains("30 дней") || lower.contains("30 days") ||
                lower.contains("1 месяц") || lower.contains("1 month") ->
                FunPayLotTerm.DAYS_30
            lower.contains("60 дней") || lower.contains("60 days") ||
                lower.contains("2 месяц") || lower.contains("2 month") ->
                FunPayLotTerm.DAYS_60
            lower.contains("7 дней") || lower.contains("7 days") ||
                lower.contains("week") || lower.contains("недел") ->
                FunPayLotTerm.DAYS_7
            else -> FunPayLotTerm.OTHER
        }
    }

    private fun inferPlatform(rawTitle: String): String? {
        val lower = rawTitle.lowercase()
        return when {
            lower.contains("android") || lower.contains("андроид") -> "Android"
            lower.contains("iphone") || lower.contains("ios") ||
                lower.contains("айфон") -> "iOS"
            lower.contains("windows") || lower.contains(" пк") ||
                lower.contains("pc") -> "Windows"
            else -> null
        }
    }

    private fun decode(html: String): String =
        Html.fromHtml(html, Html.FROM_HTML_MODE_LEGACY).toString()
}
