package gg.weao.companion

import gg.weao.companion.data.SavedScript
import gg.weao.companion.data.SavedScriptsStore
import gg.weao.companion.data.ScriptCategory
import gg.weao.companion.ui.components.highlightLua
import gg.weao.companion.ui.theme.AppTheme
import gg.weao.companion.ui.theme.AuroraSpec
import gg.weao.companion.ui.theme.CrystalSpec
import gg.weao.companion.ui.theme.MidnightSpec
import gg.weao.companion.ui.theme.WallpaperStyle
import gg.weao.companion.ui.theme.resolveSpec
import org.junit.Assert.*
import org.junit.Test

class ThemesAndScriptsTest {

    @Test fun themeKeysAreBackwardCompatibleAndDistinct() {
        assertEquals(AppTheme.SYSTEM, AppTheme.fromKey("system"))
        assertEquals(AppTheme.MIDNIGHT, AppTheme.fromKey("dark"))
        assertEquals(AppTheme.MIDNIGHT, AppTheme.fromKey("midnight"))
        assertEquals(AppTheme.CRYSTAL, AppTheme.fromKey("light"))
        assertEquals(AppTheme.CRYSTAL, AppTheme.fromKey("crystal"))
        assertEquals(AppTheme.OBSIDIAN, AppTheme.fromKey("amoled"))
        assertEquals(AppTheme.OBSIDIAN, AppTheme.fromKey("obsidian"))
        assertEquals(AppTheme.AURORA, AppTheme.fromKey("aurora"))
        assertEquals(AppTheme.SUNSET, AppTheme.fromKey("sunset"))
        assertEquals(AppTheme.SAKURA, AppTheme.fromKey("sakura"))
        assertEquals(AppTheme.LAVENDER, AppTheme.fromKey("lavender"))
        assertEquals(AppTheme.CYBER_MINT, AppTheme.fromKey("cyber_mint"))
        assertEquals(AppTheme.CRIMSON, AppTheme.fromKey("crimson"))
        assertEquals(AppTheme.MIDNIGHT, AppTheme.fromKey("unknown-theme"))

        val nonSystemStyles = AppTheme.entries
            .filter { it != AppTheme.SYSTEM }
            .map { it.resolveSpec(true).wallpaperStyle }
        assertEquals(WallpaperStyle.entries.size, nonSystemStyles.distinct().size)
        assertFalse(AppTheme.CRYSTAL.resolveSpec(true).isDark)
        assertFalse(AppTheme.SAKURA.resolveSpec(true).isDark)
        assertTrue(AppTheme.MIDNIGHT.resolveSpec(false).isDark)
        assertEquals(CrystalSpec, AppTheme.SYSTEM.resolveSpec(false))
        assertEquals(MidnightSpec, AppTheme.SYSTEM.resolveSpec(true))
    }

    @Test fun legacySavedScriptsMigrateSafely() {
        val legacyJson = """
            [
              {"id":"a1","title":"Old Note","code":"print('hi')","note":"legacy","createdAt":100,"updatedAt":200}
            ]
        """.trimIndent()
        val parsed = SavedScriptsStore.parseList(legacyJson)
        assertEquals(1, parsed.size)
        val item = parsed.first()
        assertEquals("Old Note", item.title)
        assertEquals(ScriptCategory.GENERAL, item.category)
        assertFalse(item.pinned)
        assertTrue(item.tags.isEmpty())
        assertEquals(0, item.copyCount)
        assertNull(item.gameName)
    }

    @Test fun backupExportAndImportRoundTrip() {
        val scripts = listOf(
            SavedScript(
                id = "1",
                title = "Probe",
                code = "local x = 1\nprint(x)",
                note = "desc",
                createdAt = 10L,
                updatedAt = 20L,
                category = ScriptCategory.VISUALS,
                tags = listOf("fps", "debug"),
                pinned = true,
                copyCount = 4,
                gameName = "Universal"
            ),
            SavedScript(
                id = "2",
                title = "Helper",
                code = "return true",
                note = null,
                createdAt = 5L,
                updatedAt = 30L,
                category = ScriptCategory.SNIPPET,
                tags = listOf("util"),
                pinned = false,
                copyCount = 1,
                gameName = null
            )
        )
        val backup = SavedScriptsStore.exportBackupJson(scripts)
        val restored = SavedScriptsStore.parseList(backup)
        assertEquals(2, restored.size)
        // Pinned script sorts first regardless of updatedAt
        assertEquals("1", restored.first().id)
        assertTrue(restored.first().pinned)
        assertEquals(listOf("fps", "debug"), restored.first().tags)
        assertEquals(ScriptCategory.VISUALS, restored.first().category)
        assertEquals(4, restored.first().copyCount)
        assertEquals("Universal", restored.first().gameName)
        assertEquals(2, restored.first().lineCount)
    }

    @Test fun normalizeTagsDeduplicatesAndCaps() {
        val tags = SavedScriptsStore.normalizeTags("FPS, #fps; debug, UI, ui, a, b, c, d, e, f")
        assertEquals(8, tags.size)
        assertEquals(listOf("fps", "debug", "ui", "a", "b", "c", "d", "e"), tags)
    }

    @Test fun luaHighlighterHandlesEdgeCasesWithoutCrashing() {
        val tricky = """
            -- single line comment
            --[[ multi
            line comment ]]
            local msg = "unclosed string
            local raw = [[long string]]
            local hex = 0xFF
            game:GetService("Players"):WaitForChild('LocalPlayer')
        """.trimIndent()
        val highlighted = highlightLua(tricky, AuroraSpec.luaPalette)
        assertEquals(tricky, highlighted.text)
        assertTrue(highlighted.spanStyles.isNotEmpty())
    }
}
