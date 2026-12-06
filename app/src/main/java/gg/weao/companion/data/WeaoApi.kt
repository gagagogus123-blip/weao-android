package gg.weao.companion.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.util.concurrent.TimeUnit

class WeaoHttpException(val code: Int) : IOException("HTTP $code")

enum class VersionKind(val path: String) {
    CURRENT("current"),
    FUTURE("future"),
    PAST("past")
}

class WeaoApi(private val context: Context) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .callTimeout(35, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    private fun get(path: String): String {
        val request = Request.Builder()
            .url("https://weao.xyz$path")
            .header("User-Agent", "WEAO-3PService")
            .header("Accept", "application/json")
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw WeaoHttpException(response.code)
            return response.body?.string() ?: throw IOException("Empty response")
        }
    }

    suspend fun fetchExploits(): List<Exploit> = withContext(Dispatchers.IO) {
        val raw = get("/api/status/exploits")
        CacheStore.write(context, "exploits", raw)
        ApiParsers.exploits(raw)
    }

    suspend fun cachedExploits(): Cached<List<Exploit>>? = withContext(Dispatchers.IO) {
        val raw = CacheStore.read(context, "exploits") ?: return@withContext null
        runCatching { Cached(ApiParsers.exploits(raw.value), raw.savedAt) }.getOrNull()
    }

    suspend fun fetchVersions(kind: VersionKind): RobloxVersions = withContext(Dispatchers.IO) {
        val raw = get("/api/versions/${kind.path}")
        CacheStore.write(context, "versions_${kind.path}", raw)
        ApiParsers.versions(raw)
    }

    suspend fun cachedVersions(kind: VersionKind): Cached<RobloxVersions>? = withContext(Dispatchers.IO) {
        val raw = CacheStore.read(context, "versions_${kind.path}") ?: return@withContext null
        runCatching { Cached(ApiParsers.versions(raw.value), raw.savedAt) }.getOrNull()
    }

    suspend fun fetchChangelogs(key: String): List<ChangelogEntry> = withContext(Dispatchers.IO) {
        val path = "/api/status/exploits/changelogs/" + Uri.encode(key)
        val raw = get(path)
        ApiParsers.changelogs(raw)
    }
}
