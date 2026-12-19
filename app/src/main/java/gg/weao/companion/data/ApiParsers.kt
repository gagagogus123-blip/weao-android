package gg.weao.companion.data

import org.json.JSONArray
import org.json.JSONObject

object ApiParsers {

    fun exploits(raw: String): List<Exploit> {
        val array = JSONArray(raw)
        val result = ArrayList<Exploit>(array.length())
        for (index in 0 until array.length()) {
            val item = array.getJSONObject(index)
            require(!item.text("_id").isNullOrBlank() && !item.text("title").isNullOrBlank()) {
                "Missing catalog item ID or title"
            }
            val exploit = parseExploit(item)
            if (!exploit.hidden) result += exploit
        }
        return result
    }

    private fun parseExploit(item: JSONObject): Exploit {
        val slug = item.optJSONObject("slug")
        val screenshots = slug?.optJSONArray("screenshots")?.let { array ->
            buildList {
                for (i in 0 until array.length()) {
                    val url = array.optString(i)
                    if (url.isNotBlank()) add(url)
                }
            }
        }.orEmpty()

        return Exploit(
            id = item.optString("_id"),
            title = item.optString("title", "Unknown"),
            version = item.optString("version"),
            updatedDate = item.text("updatedDate"),
            uncStatus = item.optBoolean("uncStatus", false),
            free = item.optBoolean("free", false),
            detected = item.optBoolean("detected", false),
            rbxVersion = item.text("rbxversion"),
            updateStatus = item.optBoolean("updateStatus", false),
            websiteLink = item.text("websitelink"),
            discordLink = item.text("discordlink"),
            purchaseLink = item.text("purchaselink"),
            platform = item.text("platform") ?: "Windows",
            extype = item.text("extype") ?: "wexecutor",
            cost = item.text("cost")?.takeUnless { it.equals("null", true) },
            decompiler = item.optBoolean("decompiler", false),
            multiInject = item.optBoolean("multiInject", false),
            raknet = item.optBoolean("raknet", false),
            suncPercentage = item.intOrNull("suncPercentage"),
            uncPercentage = item.intOrNull("uncPercentage"),
            keysystem = item.optBoolean("keysystem", false),
            clientMods = item.optBoolean("clientmods", false),
            hidden = item.optBoolean("hidden", false),
            beta = item.optBoolean("beta", false),
            certified = item.optBoolean("elementCertified", false),
            index = item.optInt("index", 999),
            trackerId = item.text("trackerId"),
            logo = slug?.text("logo"),
            owner = slug?.text("owner"),
            description = slug?.text("fullDescription"),
            screenshots = screenshots,
            detectionReason = item.text("detectionReason"),
            possibleBanwave = item.optBoolean("possibleBanwave", false),
            hasIssues = item.optBoolean("hasIssues", false)
        )
    }

    fun versions(raw: String): RobloxVersions {
        val root = JSONObject(raw)
        val entries = LinkedHashMap<RobloxPlatform, RobloxVersionEntry>()
        for (platform in RobloxPlatform.entries) {
            val hash = root.text(platform.apiKey) ?: continue
            val response = root.optJSONObject(platform.apiKey + "Response")
            val human = response?.text("version")
            val timestamp = response?.let { resp ->
                if (resp.has("timestamp") && !resp.isNull("timestamp")) {
                    val seconds = resp.optLong("timestamp", 0L)
                    if (seconds > 0L) seconds * 1000L else null
                } else {
                    null
                }
            }
            entries[platform] = RobloxVersionEntry(
                hash = hash,
                humanVersion = human,
                date = root.text(platform.apiKey + "Date"),
                timestamp = timestamp
            )
        }
        require(entries.isNotEmpty()) { "No platform versions in response" }
        return RobloxVersions(entries)
    }

    fun changelogs(raw: String): List<ChangelogEntry> {
        val root = JSONObject(raw)
        val array = root.optJSONArray("changelogs") ?: return emptyList()
        val result = ArrayList<ChangelogEntry>(array.length())
        for (index in 0 until array.length()) {
            val item = array.optJSONObject(index) ?: continue
            val date = item.text("date")
            val timestamp = item.longOrNull("timestamp") ?: gg.weao.companion.util.WeaoDates.parse(date)
            result += ChangelogEntry(
                version = item.text("version"),
                text = item.text("changelog"),
                timestamp = timestamp,
                supportedVersion = item.text("supportedRobloxVersion"),
                updated = item.optBoolean("updated", false)
            )
        }
        return result.sortedByDescending { it.timestamp ?: 0L }
    }

    private fun JSONObject.text(key: String): String? =
        optString(key).takeIf { it.isNotBlank() && !it.equals("null", ignoreCase = true) }

    private fun JSONObject.intOrNull(key: String): Int? =
        if (has(key) && !isNull(key)) optInt(key) else null

    private fun JSONObject.longOrNull(key: String): Long? =
        if (has(key) && !isNull(key)) optLong(key) else null
}
