package gg.weao.companion

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import gg.weao.companion.data.CatalogFilters
import gg.weao.companion.data.CatalogKeyFilter
import gg.weao.companion.data.CatalogModeFilter
import gg.weao.companion.data.CatalogOrder
import gg.weao.companion.data.CatalogPatchFilter
import gg.weao.companion.data.CatalogScopeFilter
import gg.weao.companion.data.CatalogSort
import gg.weao.companion.data.ScriptCatalogParser
import gg.weao.companion.ui.theme.CrystalSpec
import gg.weao.companion.ui.theme.SakuraSpec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.max
import kotlin.math.min

class ScriptCatalogAndThemesTest {

    private fun contrastRatio(a: Color, b: Color): Double {
        val la = a.luminance().toDouble()
        val lb = b.luminance().toDouble()
        return (max(la, lb) + 0.05) / (min(la, lb) + 0.05)
    }

    @Test
    fun lightThemesHaveHighContrastAndClearCardSeparation() {
        listOf(CrystalSpec, SakuraSpec).forEach { spec ->
            assertFalse("Theme must be light", spec.isDark)
            // Primary text on card surface must far exceed WCAG AA (4.5:1)
            assertTrue(
                "onSurface contrast on card",
                contrastRatio(spec.colors.onSurface, spec.glassBase) >= 10.0
            )
            // Muted text on card surface and canvas must meet WCAG AA (4.5:1)
            assertTrue(
                "onSurfaceVariant contrast on card",
                contrastRatio(spec.colors.onSurfaceVariant, spec.glassBase) >= 6.0
            )
            assertTrue(
                "onSurfaceVariant contrast on background",
                contrastRatio(spec.colors.onSurfaceVariant, spec.colors.background) >= 4.5
            )
            // Background canvas must be noticeably darker than white cards so cards pop!
            val bgLum = spec.colors.background.luminance()
            val cardLum = spec.glassBase.luminance()
            assertTrue(
                "Card luminance ($cardLum) must stand out cleanly above bg ($bgLum)",
                cardLum - bgLum >= 0.22f
            )
        }
    }

    @Test
    fun buildRequestUrlUsesIntegerBooleansAndVerifiedParams() {
        val trendingUrl = ScriptCatalogParser.buildRequestUrl(
            query = "",
            filters = CatalogFilters(trendingOnly = true),
            page = 1
        )
        assertEquals("https://scriptblox.com/api/script/trending", trendingUrl)

        val searchUrl = ScriptCatalogParser.buildRequestUrl(
            query = "Blox Fruits",
            filters = CatalogFilters(
                trendingOnly = true, // Ignored when query is present
                mode = CatalogModeFilter.FREE,
                keyFilter = CatalogKeyFilter.KEYLESS,
                patchFilter = CatalogPatchFilter.WORKING,
                scopeFilter = CatalogScopeFilter.UNIVERSAL,
                verifiedOnly = true,
                sortBy = CatalogSort.LIKES,
                order = CatalogOrder.DESC
            ),
            page = 2,
            max = 20
        )
        assertTrue(searchUrl.startsWith("https://scriptblox.com/api/script/search?"))
        assertTrue(searchUrl.contains("q=Blox+Fruits"))
        assertTrue(searchUrl.contains("page=2"))
        assertTrue(searchUrl.contains("mode=free"))
        assertTrue(searchUrl.contains("key=0"))
        assertTrue(searchUrl.contains("patched=0"))
        assertTrue(searchUrl.contains("universal=1"))
        assertTrue(searchUrl.contains("verified=1"))
        assertTrue(searchUrl.contains("sortBy=likeCount"))
        assertTrue(searchUrl.contains("order=desc"))
    }

    @Test
    fun parsePageResolvesRelativeImagesAndHubMetadata() {
        val json = """
            {
              "result": {
                "totalPages": 10,
                "nextPage": 2,
                "scripts": [
                  {
                    "_id": "abc123",
                    "title": "Sample Hub Entry",
                    "slug": "Sample-Hub-1",
                    "verified": true,
                    "key": false,
                    "keyless": true,
                    "views": 12500,
                    "executes": 4200,
                    "likeCount": 19,
                    "scriptType": "free",
                    "isUniversal": true,
                    "isPatched": false,
                    "isHub": true,
                    "image": "/images/sb/sample.png",
                    "game": { "gameId": 0, "name": "Script hub", "imageUrl": "/images/sb/g.png" },
                    "credits": ["AuthorOne"],
                    "script": "print('hi')"
                  }
                ]
              }
            }
        """.trimIndent()
        val page = ScriptCatalogParser.parsePage(json, requestedPage = 1)
        assertEquals(1, page.scripts.size)
        assertTrue(page.hasMore)
        val item = page.scripts.first()
        assertEquals("https://scriptblox.com/images/sb/sample.png", item.imageUrl)
        assertTrue(item.verified)
        assertTrue(item.isKeyless)
        assertTrue(item.isHub)
        assertNotNull(item.toSavedScript().gameName)
        assertEquals("sb_abc123", item.toSavedScript().id)
    }

    @Test
    fun clientSideHubFilterWorksProperly() {
        val raw = """
            {
              "result": {
                "totalPages": 1,
                "scripts": [
                  { "_id": "1", "title": "Single", "game": { "name": "Doors" }, "isHub": false },
                  { "_id": "2", "title": "Mega Hub", "game": { "name": "Script hub" }, "isHub": true }
                ]
              }
            }
        """.trimIndent()
        val items = ScriptCatalogParser.parsePage(raw, 1).scripts
        val onlyHubs = CatalogFilters(hubOnly = true).applyClientSide(items)
        assertEquals(1, onlyHubs.size)
        assertEquals("Mega Hub", onlyHubs.first().title)
    }

    @Test
    fun relativeDateLowercasingPreservesMonthNames() {
        assertTrue(gg.weao.companion.util.WeaoDates.shouldLowercaseRelative("Yesterday"))
        assertTrue(gg.weao.companion.util.WeaoDates.shouldLowercaseRelative("Вчера"))
        assertFalse(gg.weao.companion.util.WeaoDates.shouldLowercaseRelative("December 15"))
        assertFalse(gg.weao.companion.util.WeaoDates.shouldLowercaseRelative("October 22"))
        assertFalse(gg.weao.companion.util.WeaoDates.shouldLowercaseRelative("5 days ago"))
    }
}
