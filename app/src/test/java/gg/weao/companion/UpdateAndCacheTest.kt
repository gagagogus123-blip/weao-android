package gg.weao.companion

import gg.weao.companion.data.ApiParsers
import gg.weao.companion.data.CacheStore
import gg.weao.companion.data.UpdateChecker
import gg.weao.companion.data.UpdateInfo
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class UpdateAndCacheTest {
    @get:Rule val folder = TemporaryFolder()

    @Test fun recentCheckSurvivesProcessRestart() {
        val savedTime = 100_000_000L
        val sixHours = 21_600_000L
        assertFalse(shouldCheckForUpdates(savedTime, savedTime, false))
        assertFalse(shouldCheckForUpdates(savedTime + sixHours - 1, savedTime, false))
        assertTrue(shouldCheckForUpdates(savedTime + sixHours, savedTime, false))
    }

    @Test fun firstLaunchClockRollbackAndManualCheckAreAllowed() {
        assertTrue(shouldCheckForUpdates(5, 0, false))
        assertTrue(shouldCheckForUpdates(5, 10, false))
        assertTrue(shouldCheckForUpdates(15, 10, true))
    }

    @Test fun pendingUpdateCanBeRestored() {
        val info = UpdateInfo(59, "1.10.27", "https://example.org/app.apk", "a".repeat(64), "Fixes")
        assertEquals(info, UpdateChecker.parseManifest(info.toJson()))
        val minimal = info.copy(sha256 = null, changelog = null)
        assertEquals(minimal, UpdateChecker.parseManifest(minimal.toJson()))
    }

    @Test fun invalidCatalogDoesNotReplaceCache() {
        val file = folder.newFile("catalog.json")
        val previous = """[{"_id":"1","title":"Sample"}]"""
        file.writeText(previous)
        for (invalid in listOf("bad json", "{}", "[{}]", "[null]")) {
            assertThrows(Exception::class.java) {
                CacheStore.parseAndCache(file, invalid, ApiParsers::exploits)
            }
            assertEquals(previous, file.readText())
        }
    }

    @Test fun invalidVersionResponseDoesNotReplaceCache() {
        val file = folder.newFile("versions.json")
        val original = """{"Android":"1.0"}"""
        file.writeText(original)
        for (invalid in listOf("<html>", """{"error":"unavailable"}""", "{}")) {
            assertThrows(Exception::class.java) {
                CacheStore.parseAndCache(file, invalid, ApiParsers::versions)
            }
            assertEquals(original, file.readText())
        }
    }

    @Test fun validResponseReplacesCacheAndCleansUpTemporaryFile() {
        val file = folder.newFile("versions.json")
        file.writeText("""{"Android":"1.0"}""")
        val body = """{"Android":"2.0"}"""
        val parsed = CacheStore.parseAndCache(file, body, ApiParsers::versions)
        assertEquals("2.0", parsed.hashFor("Android"))
        assertEquals(body, file.readText())
        assertEquals(listOf(file), folder.root.listFiles()!!.toList())
    }

    @Test fun unavailableStorageDoesNotDiscardValidNetworkData() {
        val file = folder.root.resolve("missing/versions.json")
        val parsed = CacheStore.parseAndCache(file, """{"Android":"2.0"}""", ApiParsers::versions)
        assertEquals("2.0", parsed.hashFor("Android"))
    }
}
