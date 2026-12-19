package gg.weao.companion.data

import androidx.core.content.edit
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

data class SavedScript(
    val id: String,
    val title: String,
    val code: String,
    val note: String?,
    val createdAt: Long,
    val updatedAt: Long
)

object SavedScriptsStore {

    private const val KEY = "saved_scripts"

    fun load(prefs: SharedPreferences): List<SavedScript> {
        val raw = prefs.getString(KEY, null) ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            buildList {
                for (index in 0 until array.length()) {
                    val item = array.optJSONObject(index) ?: continue
                    val id = item.optString("id").takeIf { it.isNotBlank() } ?: continue
                    val title = item.optString("title").takeIf { it.isNotBlank() } ?: continue
                    val code = item.optString("code")
                    add(
                        SavedScript(
                            id = id,
                            title = title,
                            code = code,
                            note = item.optString("note").takeIf { it.isNotBlank() },
                            createdAt = item.optLong("createdAt", 0L),
                            updatedAt = item.optLong("updatedAt", 0L)
                        )
                    )
                }
            }.sortedByDescending { it.updatedAt }
        } catch (_: Throwable) {
            emptyList()
        }
    }

    fun save(prefs: SharedPreferences, scripts: List<SavedScript>) {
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
                }
            )
        }
        prefs.edit { putString(KEY, array.toString()) }
    }
}
