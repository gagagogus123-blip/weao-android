package gg.weao.companion.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

class ScriptCatalogHttpException(val code: Int) : IOException("HTTP $code")

enum class CatalogModeFilter { ALL, FREE, PAID }

enum class CatalogKeyFilter { ALL, KEYLESS, KEY_REQUIRED }

enum class CatalogPatchFilter { ALL, WORKING, PATCHED }

enum class CatalogScopeFilter { ALL, UNIVERSAL, GAME_ONLY }

enum class CatalogSort(val apiKey: String) {
    VIEWS("views"),
    LIKES("likeCount"),
    NEWEST("createdAt"),
    UPDATED("updatedAt")
}

enum class CatalogOrder(val apiKey: String) {
    DESC("desc"),
    ASC("asc")
}

data class CatalogFilters(
    val trendingOnly: Boolean = false,
    val mode: CatalogModeFilter = CatalogModeFilter.ALL,
    val keyFilter: CatalogKeyFilter = CatalogKeyFilter.ALL,
    val patchFilter: CatalogPatchFilter = CatalogPatchFilter.ALL,
    val scopeFilter: CatalogScopeFilter = CatalogScopeFilter.ALL,
    val verifiedOnly: Boolean = false,
    val hubOnly: Boolean = false,
    val sortBy: CatalogSort = CatalogSort.VIEWS,
    val order: CatalogOrder = CatalogOrder.DESC
) {
    val activeFilterCount: Int
        get() {
            var count = 0
            if (trendingOnly) count++
            if (mode != CatalogModeFilter.ALL) count++
            if (keyFilter != CatalogKeyFilter.ALL) count++
            if (patchFilter != CatalogPatchFilter.ALL) count++
            if (scopeFilter != CatalogScopeFilter.ALL) count++
            if (verifiedOnly) count++
            if (hubOnly) count++
            return count
        }

    fun applyClientSide(items: List<CatalogScript>): List<CatalogScript> =
        if (hubOnly) items.filter { it.isHub } else items
}

data class CatalogScript(
    val id: String,
    val slug: String,
    val title: String,
    val scriptName: String?,
    val gameName: String,
    val gameId: Long,
    val imageUrl: String?,
    val verified: Boolean,
    val keyRequired: Boolean,
    val keyless: Boolean,
    val views: Long,
    val executes: Long,
    val likeCount: Int,
    val dislikeCount: Int,
    val scriptType: String,
    val isUniversal: Boolean,
    val isPatched: Boolean,
    val isHub: Boolean,
    val createdAt: String?,
    val updatedAt: String?,
    val code: String,
    val credits: List<String>
) {
    val isFree: Boolean get() = !scriptType.equals("paid", ignoreCase = true)
    val isKeyless: Boolean get() = keyless || !keyRequired
    val webUrl: String get() = "https://scriptblox.com/script/$slug"
    val rawUrl: String get() = "https://scriptblox.com/raw/$slug"

    fun toSavedScript(): SavedScript {
        val now = System.currentTimeMillis()
        val category = when {
            isHub -> ScriptCategory.HUB
            isUniversal -> ScriptCategory.UTILITY
            else -> ScriptCategory.GENERAL
        }
        val tags = buildList {
            if (isUniversal) add("universal")
            if (isHub) add("hub")
            if (verified) add("verified")
            if (isKeyless) add("keyless")
            if (!isFree) add("paid")
            add("scriptblox")
        }.take(8)
        val noteParts = buildList {
            add(gameName)
            if (credits.isNotEmpty()) add("by ${credits.joinToString(", ")}")
            add(webUrl)
        }
        return SavedScript(
            id = "sb_$id",
            title = scriptName?.takeIf { it.isNotBlank() && !it.equals(title, ignoreCase = true) }
                ?.let { "$it — $title" } ?: title,
            code = code.ifBlank { "-- View online: $webUrl" },
            note = noteParts.joinToString(" · "),
            createdAt = now,
            updatedAt = now,
            category = category,
            tags = tags,
            pinned = false,
            copyCount = 0,
            gameName = gameName.takeIf { it.isNotBlank() }
        )
    }
}

data class CatalogPage(
    val scripts: List<CatalogScript>,
    val page: Int,
    val totalPages: Int,
    val hasMore: Boolean
)

val PopularGameSuggestions: List<String> = listOf(
    "Blox Fruits",
    "Doors",
    "Blade Ball",
    "Rivals",
    "Fisch",
    "MM2",
    "Brookhaven",
    "Dress to Impress",
    "BedWars",
    "Arsenal"
)

object ScriptCatalogParser {
    private const val BASE_URL = "https://scriptblox.com"

    fun resolveImageUrl(raw: String?): String? {
        val clean = raw?.trim()?.takeIf { it.isNotBlank() } ?: return null
        return when {
            clean.startsWith("http://", ignoreCase = true) -> clean
            clean.startsWith("https://", ignoreCase = true) -> clean
            clean.startsWith("//") -> "https:$clean"
            clean.startsWith("/") -> "$BASE_URL$clean"
            else -> "$BASE_URL/$clean"
        }
    }

    /**
     * Builds a ScriptBlox v1 API URL using integer booleans (0/1) verified against the live API.
     */
    fun buildRequestUrl(
        query: String,
        filters: CatalogFilters,
        page: Int,
        max: Int = 20
    ): String {
        val safePage = page.coerceAtLeast(1)
        val safeMax = max.coerceIn(1, 20)
        val trimmed = query.trim()

        if (filters.trendingOnly && trimmed.isBlank()) {
            return "$BASE_URL/api/script/trending"
        }

        val params = mutableListOf<Pair<String, String>>()
        val endpoint = if (trimmed.isNotBlank()) {
            params.add("q" to trimmed)
            "/api/script/search"
        } else {
            "/api/script/fetch"
        }
        params.add("page" to safePage.toString())
        params.add("max" to safeMax.toString())

        when (filters.mode) {
            CatalogModeFilter.FREE -> params.add("mode" to "free")
            CatalogModeFilter.PAID -> params.add("mode" to "paid")
            CatalogModeFilter.ALL -> Unit
        }
        when (filters.keyFilter) {
            CatalogKeyFilter.KEYLESS -> params.add("key" to "0")
            CatalogKeyFilter.KEY_REQUIRED -> params.add("key" to "1")
            CatalogKeyFilter.ALL -> Unit
        }
        when (filters.patchFilter) {
            CatalogPatchFilter.WORKING -> params.add("patched" to "0")
            CatalogPatchFilter.PATCHED -> params.add("patched" to "1")
            CatalogPatchFilter.ALL -> Unit
        }
        when (filters.scopeFilter) {
            CatalogScopeFilter.UNIVERSAL -> params.add("universal" to "1")
            CatalogScopeFilter.GAME_ONLY -> params.add("universal" to "0")
            CatalogScopeFilter.ALL -> Unit
        }
        if (filters.verifiedOnly) {
            params.add("verified" to "1")
        }
        params.add("sortBy" to filters.sortBy.apiKey)
        params.add("order" to filters.order.apiKey)

        val encoded = params.joinToString("&") { (k, v) ->
            "$k=${URLEncoder.encode(v, "UTF-8")}"
        }
        return "$BASE_URL$endpoint?$encoded"
    }

    fun parsePage(raw: String, requestedPage: Int, isTrending: Boolean = false): CatalogPage {
        val root = JSONObject(raw)
        val result = root.optJSONObject("result") ?: JSONObject()
        val array = result.optJSONArray("scripts") ?: JSONArray()
        val scripts = buildList {
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                parseScript(obj)?.let(this::add)
            }
        }
        if (isTrending) {
            return CatalogPage(scripts = scripts, page = 1, totalPages = 1, hasMore = false)
        }
        val totalPages = result.optInt("totalPages", 1).coerceAtLeast(1)
        val nextPage = result.optInt("nextPage", 0)
        val hasMore = nextPage in (requestedPage + 1)..totalPages || requestedPage < totalPages
        return CatalogPage(
            scripts = scripts,
            page = requestedPage,
            totalPages = totalPages,
            hasMore = hasMore && scripts.isNotEmpty()
        )
    }

    fun parseScript(obj: JSONObject): CatalogScript? {
        val title = obj.optString("title").trim().takeIf { it.isNotBlank() } ?: return null
        val id = obj.optString("_id").trim().ifBlank { title.hashCode().toString() }
        val slug = obj.optString("slug").trim().ifBlank { id }
        val game = obj.optJSONObject("game")
        val gameName = game?.optString("name")?.trim().orEmpty().ifBlank {
            if (obj.optBoolean("isUniversal", false)) "Universal" else "Roblox"
        }
        val gameImage = resolveImageUrl(game?.optString("imageUrl"))
        val scriptImage = resolveImageUrl(obj.optString("image"))
        val creditsArr = obj.optJSONArray("credits")
        val credits = buildList {
            if (creditsArr != null) {
                for (i in 0 until creditsArr.length()) {
                    val c = creditsArr.optString(i).trim()
                    if (c.isNotBlank()) add(c)
                }
            }
        }
        val updated = obj.optString("lastUpdate").trim().takeIf { it.isNotBlank() }
            ?: obj.optString("lastBump").trim().takeIf { it.isNotBlank() }
            ?: obj.optString("createdAt").trim().takeIf { it.isNotBlank() }
        return CatalogScript(
            id = id,
            slug = slug,
            title = title,
            scriptName = obj.optString("scriptName").trim().takeIf { it.isNotBlank() },
            gameName = gameName,
            gameId = game?.optLong("gameId", 0L) ?: 0L,
            imageUrl = scriptImage ?: gameImage,
            verified = obj.optBoolean("verified", false),
            keyRequired = obj.optBoolean("key", false),
            keyless = obj.optBoolean("keyless", false),
            views = obj.optLong("views", 0L).coerceAtLeast(0L),
            executes = obj.optLong("executes", 0L).coerceAtLeast(0L),
            likeCount = obj.optInt("likeCount", 0).coerceAtLeast(0),
            dislikeCount = obj.optInt("dislikeCount", 0).coerceAtLeast(0),
            scriptType = obj.optString("scriptType", "free").trim().ifBlank { "free" },
            isUniversal = obj.optBoolean("isUniversal", false),
            isPatched = obj.optBoolean("isPatched", false),
            isHub = obj.optBoolean("isHub", false) || gameName.contains("hub", ignoreCase = true),
            createdAt = obj.optString("createdAt").trim().takeIf { it.isNotBlank() },
            updatedAt = updated,
            code = obj.optString("script").trim(),
            credits = credits
        )
    }

    fun parseDetailCode(raw: String): String? {
        val root = JSONObject(raw)
        val scriptObj = root.optJSONObject("script") ?: return null
        return scriptObj.optString("script").trim().takeIf { it.isNotBlank() }
    }
}

class ScriptCatalogApi {
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .callTimeout(30, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    private fun getUrl(url: String): String {
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", "WEAO-Companion-Android/1.10")
            .header("Accept", "application/json")
            .build()
        client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) throw ScriptCatalogHttpException(resp.code)
            return resp.body.string()
        }
    }

    suspend fun fetchPage(
        query: String,
        filters: CatalogFilters,
        page: Int = 1,
        max: Int = 20
    ): CatalogPage = withContext(Dispatchers.IO) {
        val isTrending = filters.trendingOnly && query.isBlank()
        val url = ScriptCatalogParser.buildRequestUrl(query, filters, page, max)
        val raw = getUrl(url)
        val parsed = ScriptCatalogParser.parsePage(raw, page, isTrending = isTrending)
        val filtered = filters.applyClientSide(parsed.scripts)
        parsed.copy(scripts = filtered)
    }

    suspend fun fetchScriptCode(slug: String): String? = withContext(Dispatchers.IO) {
        val encoded = URLEncoder.encode(slug, "UTF-8").replace("+", "%20")
        val raw = getUrl("https://scriptblox.com/api/script/$encoded")
        ScriptCatalogParser.parseDetailCode(raw)
    }
}
