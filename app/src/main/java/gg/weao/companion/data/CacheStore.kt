package gg.weao.companion.data

import android.content.Context
import java.io.File

object CacheStore {

    private fun cacheDir(context: Context): File =
        File(context.filesDir, "weao-cache").apply { mkdirs() }

    fun write(context: Context, name: String, body: String) {
        val dir = cacheDir(context)
        val destination = File(dir, "$name.json")
        val temp = File(dir, "$name.tmp")
        temp.writeText(body)
        if (destination.exists()) destination.delete()
        if (!temp.renameTo(destination)) {
            destination.writeText(body)
            temp.delete()
        }
        destination.setLastModified(System.currentTimeMillis())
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
