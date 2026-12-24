package gg.weao.companion.data

import android.content.SharedPreferences
import androidx.core.content.edit
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

enum class ScriptCategory(val key: String) {
    GENERAL("general"),
    UTILITY("utility"),
    VISUALS("visuals"),
    MOVEMENT("movement"),
    HUB("hub"),
    SNIPPET("snippet");

    companion object {
        fun fromKey(key: String?): ScriptCategory =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: GENERAL
    }
}

data class SavedScript(
    val id: String,
    val title: String,
    val code: String,
    val note: String?,
    val createdAt: Long,
    val updatedAt: Long,
    val category: ScriptCategory = ScriptCategory.GENERAL,
    val tags: List<String> = emptyList(),
    val pinned: Boolean = false,
    val copyCount: Int = 0,
    val gameName: String? = null
) {
    val lineCount: Int get() = if (code.isEmpty()) 0 else code.count { it == '\n' } + 1
    val byteSize: Int get() = code.toByteArray(Charsets.UTF_8).size
}

data class ScriptTemplate(
    val id: String,
    val title: String,
    val description: String,
    val category: ScriptCategory,
    val tags: List<String>,
    val gameName: String,
    val code: String
)

/** Safe, educational Luau starter templates for storing and organizing notes. */
val BuiltInScriptTemplates: List<ScriptTemplate> = listOf(
    ScriptTemplate(
        id = "services",
        title = "Roblox Services Boilerplate",
        description = "Clean starter block caching commonly used Roblox services.",
        category = ScriptCategory.UTILITY,
        tags = listOf("services", "starter", "luau"),
        gameName = "Universal",
        code = """
            -- Cached Roblox services
            local Players = game:GetService("Players")
            local RunService = game:GetService("RunService")
            local TweenService = game:GetService("TweenService")
            local UserInputService = game:GetService("UserInputService")

            local LocalPlayer = Players.LocalPlayer
            print("Loaded for:", LocalPlayer.Name)
        """.trimIndent()
    ),
    ScriptTemplate(
        id = "fps_counter",
        title = "Frame Time & FPS Probe",
        description = "Lightweight RenderStepped snippet measuring average FPS.",
        category = ScriptCategory.VISUALS,
        tags = listOf("fps", "debug", "metrics"),
        gameName = "Universal",
        code = """
            local RunService = game:GetService("RunService")
            local frames, elapsed = 0, 0

            local conn = RunService.RenderStepped:Connect(function(dt)
                frames += 1
                elapsed += dt
                if elapsed >= 1 then
                    print(string.format("FPS: %.1f (%.2f ms)", frames / elapsed, (elapsed / frames) * 1000))
                    frames, elapsed = 0, 0
                end
            end)

            -- Call conn:Disconnect() when finished
        """.trimIndent()
    ),
    ScriptTemplate(
        id = "player_info",
        title = "LocalPlayer Inspector",
        description = "Prints display name, user ID, account age and current place ID.",
        category = ScriptCategory.UTILITY,
        tags = listOf("player", "info", "debug"),
        gameName = "Universal",
        code = """
            local Players = game:GetService("Players")
            local player = Players.LocalPlayer

            local info = {
                name = player.Name,
                display = player.DisplayName,
                userId = player.UserId,
                ageDays = player.AccountAge,
                placeId = game.PlaceId
            }

            for key, value in pairs(info) do
                print(key .. ":", value)
            end
        """.trimIndent()
    ),
    ScriptTemplate(
        id = "pcall_loader",
        title = "Safe pcall Wrapper",
        description = "Reusable error-handled template for loading remote or local code notes.",
        category = ScriptCategory.SNIPPET,
        tags = listOf("pcall", "error", "pattern"),
        gameName = "Universal",
        code = """
            local function safeRun(label, fn)
                local ok, result = pcall(fn)
                if not ok then
                    warn(string.format("[%s] Error: %s", label, tostring(result)))
                    return nil
                end
                return result
            end

            safeRun("Init", function()
                local url = "https://example.com/script.lua"
                print("Target URL:", url)
            end)
        """.trimIndent()
    ),
    ScriptTemplate(
        id = "tween_fade",
        title = "UI Fade Tween Helper",
        description = "Smooth Quint out TweenService helper for any GuiObject.",
        category = ScriptCategory.VISUALS,
        tags = listOf("tween", "ui", "animation"),
        gameName = "Universal",
        code = """
            local TweenService = game:GetService("TweenService")

            local function fadeFrame(frame, targetTransparency, duration)
                local info = TweenInfo.new(
                    duration or 0.28,
                    Enum.EasingStyle.Quint,
                    Enum.EasingDirection.Out
                )
                local tween = TweenService:Create(frame, info, {
                    BackgroundTransparency = targetTransparency
                })
                tween:Play()
                return tween
            end
        """.trimIndent()
    ),
    ScriptTemplate(
        id = "debounce",
        title = "Cooldown / Debounce Pattern",
        description = "Prevents accidental double execution inside event callbacks.",
        category = ScriptCategory.SNIPPET,
        tags = listOf("debounce", "task", "events"),
        gameName = "Universal",
        code = """
            local busy = false

            local function runWithCooldown(seconds, action)
                if busy then return end
                busy = true
                local ok, err = pcall(action)
                if not ok then
                    warn("Action failed:", err)
                end
                task.wait(seconds)
                busy = false
            end
        """.trimIndent()
    ),
    ScriptTemplate(
        id = "character_wait",
        title = "Respawn-Safe Character Hook",
        description = "Binds cleanly to the current character and future respawns.",
        category = ScriptCategory.MOVEMENT,
        tags = listOf("character", "respawn", "humanoid"),
        gameName = "Universal",
        code = """
            local Players = game:GetService("Players")
            local player = Players.LocalPlayer

            local function onCharacter(char)
                local humanoid = char:WaitForChild("Humanoid", 5)
                if not humanoid then return end
                print("Spawned with WalkSpeed:", humanoid.WalkSpeed)
            end

            if player.Character then
                onCharacter(player.Character)
            end
            player.CharacterAdded:Connect(onCharacter)
        """.trimIndent()
    ),
    ScriptTemplate(
        id = "hub_note",
        title = "Hub Bookmark Template",
        description = "Organized placeholder entry for cataloging your hub notes and links.",
        category = ScriptCategory.HUB,
        tags = listOf("hub", "bookmark", "note"),
        gameName = "Universal",
        code = """
            -- Hub Notes
            -- Source: https://example.com
            -- Status: verified by author
            -- Tested version: v1.0.0

            local config = {
                theme = "dark",
                autoSave = true,
                notifications = true
            }
            return config
        """.trimIndent()
    )
)

object SavedScriptsStore {

    private const val KEY = "saved_scripts"
    private const val BACKUP_FORMAT = "weao-scripts-backup"
    private const val BACKUP_VERSION = 2

    fun load(prefs: SharedPreferences): List<SavedScript> {
        val raw = prefs.getString(KEY, null) ?: return emptyList()
        return parseList(raw)
    }

    internal fun parseList(raw: String): List<SavedScript> {
        return try {
            val trimmed = raw.trim()
            val array = if (trimmed.startsWith("{")) {
                val obj = JSONObject(trimmed)
                obj.optJSONArray("scripts") ?: JSONArray()
            } else {
                JSONArray(trimmed)
            }
            buildList {
                for (index in 0 until array.length()) {
                    val item = array.optJSONObject(index) ?: continue
                    val title = item.optString("title").trim().takeIf { it.isNotBlank() } ?: continue
                    val id = item.optString("id").trim().takeIf { it.isNotBlank() }
                        ?: UUID.randomUUID().toString()
                    val code = item.optString("code")
                    val tags = parseTags(item.optJSONArray("tags"))
                    val now = System.currentTimeMillis()
                    add(
                        SavedScript(
                            id = id,
                            title = title,
                            code = code,
                            note = item.optString("note").trim().takeIf { it.isNotBlank() },
                            createdAt = item.optLong("createdAt", now),
                            updatedAt = item.optLong("updatedAt", now),
                            category = ScriptCategory.fromKey(item.optString("category")),
                            tags = tags,
                            pinned = item.optBoolean("pinned", false),
                            copyCount = item.optInt("copyCount", 0).coerceAtLeast(0),
                            gameName = item.optString("gameName").trim().takeIf { it.isNotBlank() }
                        )
                    )
                }
            }.sortedWith(compareByDescending<SavedScript> { it.pinned }.thenByDescending { it.updatedAt })
        } catch (_: Throwable) {
            emptyList()
        }
    }

    private fun parseTags(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val tag = arr.optString(i).trim().lowercase()
                if (tag.isNotBlank() && tag !in this && size < 8) add(tag)
            }
        }
    }

    fun normalizeTags(raw: String): List<String> =
        raw.split(',', ';', '#')
            .map { it.trim().lowercase().take(24) }
            .filter { it.isNotBlank() }
            .distinct()
            .take(8)

    internal fun toJsonArray(scripts: List<SavedScript>): JSONArray {
        val array = JSONArray()
        scripts.forEach { script ->
            array.put(
                JSONObject().apply {
                    put("id", script.id)
                    put("title", script.title)
                    put("code", script.code)
                    put("note", script.note.orEmpty())
                    put("createdAt", script.createdAt)
                    put("updatedAt", script.updatedAt)
                    put("category", script.category.key)
                    put("tags", JSONArray(script.tags))
                    put("pinned", script.pinned)
                    put("copyCount", script.copyCount)
                    put("gameName", script.gameName.orEmpty())
                }
            )
        }
        return array
    }

    fun exportBackupJson(scripts: List<SavedScript>): String = JSONObject()
        .put("format", BACKUP_FORMAT)
        .put("version", BACKUP_VERSION)
        .put("exportedAt", System.currentTimeMillis())
        .put("scripts", toJsonArray(scripts))
        .toString(2)

    fun save(prefs: SharedPreferences, scripts: List<SavedScript>) {
        prefs.edit { putString(KEY, toJsonArray(scripts).toString()) }
    }
}
