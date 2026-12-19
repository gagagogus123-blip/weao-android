package gg.weao.companion.data

import gg.weao.companion.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.security.MessageDigest
import java.util.concurrent.TimeUnit

data class UpdateInfo(
    val versionCode: Int,
    val versionName: String,
    val url: String,
    val sha256: String?,
    val changelog: String?
) {
    internal fun toJson(): String = JSONObject()
        .put("versionCode", versionCode)
        .put("versionName", versionName)
        .put("url", url)
        .put("sha256", sha256)
        .put("changelog", changelog)
        .toString()
}

object UpdateChecker {

    private const val MANIFEST_URL =
        "https://github.com/gagagogus123-blip/weao-android/releases/latest/download/update.json"

    // A mutable gist, independent of GitHub release/CDN caching and API rate limits.
    private const val GIST_MANIFEST_URL =
        "https://gist.githubusercontent.com/gagagogus123-blip/" +
            "87190254a75d3ec3f49621f3b73f5ca1/raw/gist-update.json"

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    private val USER_AGENT =
        "WEAO-Android/${BuildConfig.VERSION_NAME} (gg.weao.companion)"

    suspend fun fetchUpdateInfo(): UpdateInfo = withContext(Dispatchers.IO) {
        try {
            fetchManifest("$GIST_MANIFEST_URL?t=${System.currentTimeMillis()}")
        } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) throw t
            // Fallback for the legacy channel; query busts cached latest/download responses.
            fetchManifest("$MANIFEST_URL?t=${System.currentTimeMillis()}")
        }
    }

    private fun fetchManifest(url: String): UpdateInfo {
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", USER_AGENT)
            .header("Accept", "application/json")
            .header("Cache-Control", "no-cache")
            .header("Pragma", "no-cache")
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw IOException("HTTP ${response.code}")
            val body = response.body?.string().orEmpty()
            if (body.isBlank()) throw IOException("Empty manifest")
            return parseManifest(body)
        }
    }

    internal fun parseManifest(body: String): UpdateInfo {
        val json = JSONObject(body)
        val versionCode = json.optInt("versionCode", 0)
        val versionName = json.optString("versionName").trim()
        val url = json.optString("url").trim()
        if (versionCode <= 0 || versionName.isBlank() || !url.startsWith("https://")) {
            throw IOException("Invalid manifest")
        }
        return UpdateInfo(
            versionCode = versionCode,
            versionName = versionName,
            url = url,
            sha256 = json.optString("sha256").trim().takeIf { it.isNotBlank() },
            changelog = json.optString("changelog").trim().takeIf { it.isNotBlank() }
        )
    }

    suspend fun downloadUpdate(
        info: UpdateInfo,
        destination: File,
        onProgress: (Float) -> Unit
    ): File = withContext(Dispatchers.IO) {
        destination.parentFile?.mkdirs()
        val request = Request.Builder()
            .url(info.url)
            .header("User-Agent", USER_AGENT)
            .header("Cache-Control", "no-cache")
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw IOException("HTTP ${response.code}")
            val body = response.body ?: throw IOException("Empty body")
            val total = body.contentLength()
            var copied = 0L
            body.byteStream().use { input ->
                FileOutputStream(destination).use { output ->
                    val buffer = ByteArray(64 * 1024)
                    while (true) {
                        val read = input.read(buffer)
                        if (read <= 0) break
                        output.write(buffer, 0, read)
                        copied += read
                        if (total > 0) {
                            onProgress((copied.toFloat() / total).coerceIn(0f, 1f))
                        }
                    }
                }
            }
            if (destination.length() <= 0L) throw IOException("Empty APK")
            if (total > 0 && destination.length() != total) {
                throw IOException("Incomplete APK")
            }
            if (!info.sha256.isNullOrBlank()) {
                val actual = sha256(destination)
                if (!actual.equals(info.sha256, ignoreCase = true)) {
                    destination.delete()
                    throw IOException("SHA-256 mismatch")
                }
            }
            onProgress(1f)
            destination
        }
    }

    fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(64 * 1024)
            while (true) {
                val read = input.read(buffer)
                if (read <= 0) break
                digest.update(buffer, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    fun updateFile(context: android.content.Context, versionCode: Int): File {
        val dir = File(context.cacheDir, "updates")
        dir.mkdirs()
        return File(dir, "WEAO-$versionCode.apk")
    }
}
