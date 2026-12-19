package gg.weao.companion.data

import android.content.Context
import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.nio.file.StandardCopyOption

object CacheStore {

    private fun cacheDir(context: Context): File =
        File(context.filesDir, "weao-cache").apply { mkdirs() }

    fun <T> parseAndCache(
        context: Context, name: String, body: String, parse: (String) -> T
    ): T = parseAndCache(File(cacheDir(context), "$name.json"), body, parse)

    internal fun <T> parseAndCache(destination: File, body: String, parse: (String) -> T): T {
        val result = parse(body)
        try {
            val temp = File.createTempFile(destination.name, ".tmp", destination.parentFile)
            try {
                temp.writeText(body)
                Files.move(temp.toPath(), destination.toPath(),
                    StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
            } finally {
                temp.delete()
            }
        } catch (_: IOException) {
            // A full disk must not prevent displaying a valid network response.
        }
        return result
    }

    fun read(context: Context, name: String): Cached<String>? {
        val file = File(cacheDir(context), "$name.json")
        if (!file.exists()) return null
        return runCatching { Cached(file.readText(), file.lastModified()) }.getOrNull()
    }

    fun clear(context: Context) {
        cacheDir(context).deleteRecursively()
    }
}
