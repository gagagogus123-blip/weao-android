package gg.weao.companion.data

import gg.weao.companion.util.WeaoDates

enum class ExploitKind { SCRIPT, EXTERNAL }

enum class ExploitSection(val platform: String, val kind: ExploitKind, val order: Int) {
    WINDOWS_SCRIPT("Windows", ExploitKind.SCRIPT, 0),
    MAC_SCRIPT("Mac", ExploitKind.SCRIPT, 1),
    ANDROID_SCRIPT("Android", ExploitKind.SCRIPT, 2),
    IOS_SCRIPT("iOS", ExploitKind.SCRIPT, 3),
    WINDOWS_EXTERNAL("Windows", ExploitKind.EXTERNAL, 4);

    companion object {
        fun of(exploit: Exploit): ExploitSection {
            return when (exploit.extype.lowercase()) {
                "wexternal" -> WINDOWS_EXTERNAL
                "wexecutor" -> WINDOWS_SCRIPT
                "mexecutor" -> MAC_SCRIPT
                "aexecutor" -> ANDROID_SCRIPT
                "iexecutor" -> IOS_SCRIPT
                else -> when (exploit.platform.lowercase()) {
                    "mac" -> MAC_SCRIPT
                    "android" -> ANDROID_SCRIPT
                    "ios" -> IOS_SCRIPT
                    else -> if (exploit.extype.contains("external", ignoreCase = true)) {
                        WINDOWS_EXTERNAL
                    } else {
                        WINDOWS_SCRIPT
                    }
                }
            }
        }
    }
}

data class Exploit(
    val id: String,
    val title: String,
    val version: String,
    val updatedDate: String?,
    val uncStatus: Boolean,
    val free: Boolean,
    val detected: Boolean,
    val rbxVersion: String?,
    val updateStatus: Boolean,
    val websiteLink: String?,
    val discordLink: String?,
    val purchaseLink: String?,
    val platform: String,
    val extype: String,
    val cost: String?,
    val decompiler: Boolean,
    val multiInject: Boolean,
    val raknet: Boolean,
    val suncPercentage: Int?,
    val uncPercentage: Int?,
    val keysystem: Boolean,
    val clientMods: Boolean,
    val hidden: Boolean,
    val beta: Boolean,
    val certified: Boolean,
    val index: Int,
    val trackerId: String?,
    val logo: String?,
    val owner: String?,
    val description: String?,
    val screenshots: List<String>,
    val detectionReason: String?,
    val possibleBanwave: Boolean,
    val hasIssues: Boolean
) {
    val section: ExploitSection get() = ExploitSection.of(this)
    val updatedAt: Long? get() = WeaoDates.parse(updatedDate)

    val kind: ExploitKind get() = section.kind
}

enum class RobloxPlatform(val apiKey: String) {
    WINDOWS("Windows"),
    MAC("Mac"),
    ANDROID("Android"),
    IOS("iOS")
}

data class RobloxVersionEntry(
    val hash: String,
    val humanVersion: String?,
    val date: String?,
    val timestamp: Long?
) {
    val displayVersion: String
        get() = humanVersion?.takeIf { it.isNotBlank() } ?: hash

    val updatedAt: Long?
        get() = timestamp ?: WeaoDates.parse(date)
}

data class RobloxVersions(
    val entries: Map<RobloxPlatform, RobloxVersionEntry> = emptyMap()
) {
    fun hashFor(platform: String): String? {
        val key = when (platform.lowercase()) {
            "windows" -> RobloxPlatform.WINDOWS
            "mac" -> RobloxPlatform.MAC
            "android" -> RobloxPlatform.ANDROID
            "ios" -> RobloxPlatform.IOS
            else -> return null
        }
        return entries[key]?.hash
    }
}

data class ChangelogEntry(
    val version: String?,
    val text: String?,
    val timestamp: Long?,
    val supportedVersion: String?,
    val updated: Boolean
)

data class Cached<T>(val value: T, val savedAt: Long)
