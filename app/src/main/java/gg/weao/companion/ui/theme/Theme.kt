package gg.weao.companion.ui.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import gg.weao.companion.R
import gg.weao.companion.data.AppTextSize

// Semantic reference hues preserved for backwards compatibility with secondary screens.
val WEAOGreen = Color(0xFF37D88A)
val WEAOAmber = Color(0xFFF59E0B)
val WEAORed = Color(0xFFFF646D)
val WEAOBlue = Color(0xFF64A9FF)
val WEAOPurple = Color(0xFFA78BFA)

val StatusGreen = Color(0xFF15803D)
val StatusRed = Color(0xFFB91C1C)
val StatusBlue = Color(0xFF1D4ED8)

val MontserratFamily = FontFamily(
    Font(R.font.montserrat_400, FontWeight.Normal, FontStyle.Normal),
    Font(R.font.montserrat_500, FontWeight.Medium, FontStyle.Normal),
    Font(R.font.montserrat_600, FontWeight.SemiBold, FontStyle.Normal),
    Font(R.font.montserrat_700, FontWeight.Bold, FontStyle.Normal)
)

val PoppinsFamily = FontFamily(
    Font(R.font.poppins_semibold, FontWeight.SemiBold, FontStyle.Normal)
)

enum class WallpaperStyle {
    ORBITAL_SPHERES,
    SUNLIT_BUBBLES,
    LUNAR_HALOS,
    AURORA_CURTAINS,
    SOLAR_HORIZON,
    SAKURA_PETALS,
    NEBULA_PRISMS,
    SONAR_RINGS,
    VELVET_BEAMS
}

@Immutable
data class LuaPalette(
    val keyword: Color,
    val global: Color,
    val string: Color,
    val comment: Color,
    val number: Color,
    val function: Color,
    val plain: Color,
    val gutter: Color
)

@Immutable
data class ThemeSpec(
    val isDark: Boolean,
    val colors: ColorScheme,
    val bgTop: Color,
    val bgBottom: Color,
    val glassBase: Color,
    val glassOpacity: Float,
    val glassOpacitySolid: Float,
    val glassRimCool: Color,
    val glassRimWarm: Color,
    val navBase: Color,
    val navGlow: Color,
    val orbA: Color,
    val orbB: Color,
    val orbC: Color,
    val orbD: Color,
    val wallpaperStyle: WallpaperStyle,
    val statusUpdated: Color,
    val statusOutdated: Color,
    val statusKey: Color,
    val luaPalette: LuaPalette
)

enum class AppTheme(
    val key: String,
    val labelRes: Int,
    val subtitleRes: Int
) {
    SYSTEM("system", R.string.theme_system, R.string.theme_system_sub),
    MIDNIGHT("dark", R.string.theme_midnight, R.string.theme_midnight_sub),
    CRYSTAL("light", R.string.theme_crystal, R.string.theme_crystal_sub),
    OBSIDIAN("amoled", R.string.theme_obsidian, R.string.theme_obsidian_sub),
    AURORA("aurora", R.string.theme_aurora, R.string.theme_aurora_sub),
    SUNSET("sunset", R.string.theme_sunset, R.string.theme_sunset_sub),
    SAKURA("sakura", R.string.theme_sakura, R.string.theme_sakura_sub),
    LAVENDER("lavender", R.string.theme_lavender, R.string.theme_lavender_sub),
    CYBER_MINT("cyber_mint", R.string.theme_cyber_mint, R.string.theme_cyber_mint_sub),
    CRIMSON("crimson", R.string.theme_crimson, R.string.theme_crimson_sub);

    companion object {
        fun fromKey(key: String?): AppTheme = when (key?.lowercase()) {
            "system" -> SYSTEM
            "dark", "midnight" -> MIDNIGHT
            "light", "crystal" -> CRYSTAL
            "amoled", "obsidian" -> OBSIDIAN
            "aurora" -> AURORA
            "sunset" -> SUNSET
            "sakura" -> SAKURA
            "lavender" -> LAVENDER
            "cyber_mint", "cybermint" -> CYBER_MINT
            "crimson" -> CRIMSON
            else -> MIDNIGHT
        }
    }
}

private fun makeDarkScheme(
    bg: Color,
    surface: Color,
    surfaceLow: Color,
    surfaceHigh: Color,
    surfaceHighest: Color,
    onBg: Color,
    onMuted: Color,
    primary: Color,
    secondary: Color,
    tertiary: Color,
    outline: Color,
    outlineVariant: Color,
    error: Color = Color(0xFFFF6B7A)
): ColorScheme {
    val onPrimary = if (primary.luminance() > 0.42f) Color(0xFF071018) else Color.White
    val onSecondary = if (secondary.luminance() > 0.42f) Color(0xFF071018) else Color.White
    val onTertiary = if (tertiary.luminance() > 0.42f) Color(0xFF071018) else Color.White
    return darkColorScheme(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = lerp(primary, bg, 0.72f),
        onPrimaryContainer = lerp(primary, Color.White, 0.72f),
        inversePrimary = lerp(primary, Color.Black, 0.30f),
        secondary = secondary,
        onSecondary = onSecondary,
        secondaryContainer = lerp(secondary, bg, 0.72f),
        onSecondaryContainer = lerp(secondary, Color.White, 0.72f),
        tertiary = tertiary,
        onTertiary = onTertiary,
        tertiaryContainer = lerp(tertiary, bg, 0.72f),
        onTertiaryContainer = lerp(tertiary, Color.White, 0.72f),
        background = bg,
        onBackground = onBg,
        surface = surface,
        onSurface = onBg,
        surfaceVariant = surfaceHigh,
        onSurfaceVariant = onMuted,
        surfaceTint = primary,
        inverseSurface = onBg,
        inverseOnSurface = bg,
        error = error,
        onError = Color(0xFF2B060B),
        errorContainer = lerp(error, bg, 0.74f),
        onErrorContainer = lerp(error, Color.White, 0.72f),
        outline = outline,
        outlineVariant = outlineVariant,
        scrim = Color.Black,
        surfaceBright = surfaceHighest,
        surfaceDim = bg,
        surfaceContainerLowest = bg,
        surfaceContainerLow = surfaceLow,
        surfaceContainer = surface,
        surfaceContainerHigh = surfaceHigh,
        surfaceContainerHighest = surfaceHighest
    )
}

private fun makeLightScheme(
    bg: Color,
    surface: Color,
    surfaceLow: Color,
    surfaceHigh: Color,
    surfaceHighest: Color,
    onBg: Color,
    onMuted: Color,
    primary: Color,
    secondary: Color,
    tertiary: Color,
    outline: Color,
    outlineVariant: Color,
    error: Color = Color(0xFFDC2626)
): ColorScheme {
    val onPrimary = if (primary.luminance() > 0.62f) onBg else Color.White
    val onSecondary = if (secondary.luminance() > 0.62f) onBg else Color.White
    val onTertiary = if (tertiary.luminance() > 0.62f) onBg else Color.White
    return lightColorScheme(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = lerp(primary, Color.White, 0.85f),
        onPrimaryContainer = lerp(primary, Color.Black, 0.56f),
        inversePrimary = lerp(primary, Color.White, 0.35f),
        secondary = secondary,
        onSecondary = onSecondary,
        secondaryContainer = lerp(secondary, Color.White, 0.86f),
        onSecondaryContainer = lerp(secondary, Color.Black, 0.56f),
        tertiary = tertiary,
        onTertiary = onTertiary,
        tertiaryContainer = lerp(tertiary, Color.White, 0.86f),
        onTertiaryContainer = lerp(tertiary, Color.Black, 0.54f),
        background = bg,
        onBackground = onBg,
        surface = surface,
        onSurface = onBg,
        surfaceVariant = surfaceHigh,
        onSurfaceVariant = onMuted,
        surfaceTint = primary,
        inverseSurface = onBg,
        inverseOnSurface = Color.White,
        error = error,
        onError = Color.White,
        errorContainer = lerp(error, Color.White, 0.86f),
        onErrorContainer = lerp(error, Color.Black, 0.45f),
        outline = outline,
        outlineVariant = outlineVariant,
        scrim = Color.Black,
        surfaceBright = Color.White,
        surfaceDim = surfaceHigh,
        surfaceContainerLowest = Color.White,
        surfaceContainerLow = surfaceLow,
        surfaceContainer = surface,
        surfaceContainerHigh = surfaceHigh,
        surfaceContainerHighest = surfaceHighest
    )
}

val MidnightSpec = ThemeSpec(
    isDark = true,
    colors = makeDarkScheme(
        bg = Color(0xFF070D1D),
        surface = Color(0xFF172238),
        surfaceLow = Color(0xFF0F192D),
        surfaceHigh = Color(0xFF24334F),
        surfaceHighest = Color(0xFF304264),
        onBg = Color(0xFFF5F8FF),
        onMuted = Color(0xFFB9C6E0),
        primary = Color(0xFF64A9FF),
        secondary = Color(0xFF37DCFA),
        tertiary = Color(0xFFA78BFA),
        outline = Color(0xFF536689),
        outlineVariant = Color(0xFF2F3E5B)
    ),
    bgTop = Color(0xFF0E1B38),
    bgBottom = Color(0xFF050A16),
    glassBase = Color(0xFF16223A),
    glassOpacity = 0.62f,
    glassOpacitySolid = 0.94f,
    glassRimCool = Color(0xFF96C7FF),
    glassRimWarm = Color(0xFFCBB8FF),
    navBase = Color(0xFF101A2F),
    navGlow = Color(0xFF64A9FF),
    orbA = Color(0xFF2B6DF2),
    orbB = Color(0xFF7B4FE8),
    orbC = Color(0xFF37DCFA),
    orbD = Color(0xFFC47BFF),
    wallpaperStyle = WallpaperStyle.ORBITAL_SPHERES,
    statusUpdated = Color(0xFF4ADE98),
    statusOutdated = Color(0xFFFF7A85),
    statusKey = Color(0xFFFFCB70),
    luaPalette = LuaPalette(
        keyword = Color(0xFFC59BFF),
        global = Color(0xFF6ED8FF),
        string = Color(0xFF6BE8A8),
        comment = Color(0xFF7385A6),
        number = Color(0xFFFFC978),
        function = Color(0xFF7AB8FF),
        plain = Color(0xFFE7EFFD),
        gutter = Color(0xFF5E7194)
    )
)

val CrystalSpec = ThemeSpec(
    isDark = false,
    colors = makeLightScheme(
        bg = Color(0xFFD0E0F2),
        surface = Color(0xFFFFFFFF),
        surfaceLow = Color(0xFFF1F6FD),
        surfaceHigh = Color(0xFFE1ECF8),
        surfaceHighest = Color(0xFFCEDFF4),
        onBg = Color(0xFF0B192E),
        onMuted = Color(0xFF39506E),
        primary = Color(0xFF0058CC),
        secondary = Color(0xFF0369A1),
        tertiary = Color(0xFF6D28D9),
        outline = Color(0xFF7B98BE),
        outlineVariant = Color(0xFFB7CBE3)
    ),
    bgTop = Color(0xFFBDD4F0),
    bgBottom = Color(0xFFDFEAF7),
    glassBase = Color(0xFFFFFFFF),
    glassOpacity = 0.89f,
    glassOpacitySolid = 0.98f,
    glassRimCool = Color(0xFF6A8FC0),
    glassRimWarm = Color(0xFF93ADDE),
    navBase = Color(0xFFF5F9FF),
    navGlow = Color(0xFF0058CC),
    orbA = Color(0xFF5D92E8),
    orbB = Color(0xFF8C72E6),
    orbC = Color(0xFF2CB5DB),
    orbD = Color(0xFFD98EC2),
    wallpaperStyle = WallpaperStyle.SUNLIT_BUBBLES,
    statusUpdated = Color(0xFF157A39),
    statusOutdated = Color(0xFFB31919),
    statusKey = Color(0xFF8F4700),
    luaPalette = LuaPalette(
        keyword = Color(0xFF6D28D9),
        global = Color(0xFF0369A1),
        string = Color(0xFF117537),
        comment = Color(0xFF5B6F8A),
        number = Color(0xFF9A4400),
        function = Color(0xFF1D4ED8),
        plain = Color(0xFF0E1D34),
        gutter = Color(0xFF647896)
    )
)

val ObsidianSpec = ThemeSpec(
    isDark = true,
    colors = makeDarkScheme(
        bg = Color(0xFF000000),
        surface = Color(0xFF0E1117),
        surfaceLow = Color(0xFF07090D),
        surfaceHigh = Color(0xFF171C26),
        surfaceHighest = Color(0xFF222938),
        onBg = Color(0xFFF8FAFC),
        onMuted = Color(0xFF9AA5B8),
        primary = Color(0xFF7DD3FC),
        secondary = Color(0xFFCBD5E1),
        tertiary = Color(0xFF38BDF8),
        outline = Color(0xFF3A4458),
        outlineVariant = Color(0xFF212836)
    ),
    bgTop = Color(0xFF000000),
    bgBottom = Color(0xFF000000),
    glassBase = Color(0xFF0C1018),
    glassOpacity = 0.68f,
    glassOpacitySolid = 0.96f,
    glassRimCool = Color(0xFF94E2FF),
    glassRimWarm = Color(0xFFDDE7F5),
    navBase = Color(0xFF090C12),
    navGlow = Color(0xFF7DD3FC),
    orbA = Color(0xFF94A3B8),
    orbB = Color(0xFF38BDF8),
    orbC = Color(0xFFE2E8F0),
    orbD = Color(0xFF64748B),
    wallpaperStyle = WallpaperStyle.LUNAR_HALOS,
    statusUpdated = Color(0xFF34D399),
    statusOutdated = Color(0xFFFB7185),
    statusKey = Color(0xFFFCD34D),
    luaPalette = LuaPalette(
        keyword = Color(0xFF93C5FD),
        global = Color(0xFF67E8F9),
        string = Color(0xFF6EE7B7),
        comment = Color(0xFF64748B),
        number = Color(0xFFFDE68A),
        function = Color(0xFFE2E8F0),
        plain = Color(0xFFF1F5F9),
        gutter = Color(0xFF475569)
    )
)

val AuroraSpec = ThemeSpec(
    isDark = true,
    colors = makeDarkScheme(
        bg = Color(0xFF041315),
        surface = Color(0xFF0D2529),
        surfaceLow = Color(0xFF071A1D),
        surfaceHigh = Color(0xFF16363B),
        surfaceHighest = Color(0xFF1F474D),
        onBg = Color(0xFFEBFFF9),
        onMuted = Color(0xFFA2CCC3),
        primary = Color(0xFF34F5B8),
        secondary = Color(0xFF38BDF8),
        tertiary = Color(0xFFA78BFA),
        outline = Color(0xFF35636B),
        outlineVariant = Color(0xFF1F4247)
    ),
    bgTop = Color(0xFF08242B),
    bgBottom = Color(0xFF030D10),
    glassBase = Color(0xFF0C2428),
    glassOpacity = 0.58f,
    glassOpacitySolid = 0.94f,
    glassRimCool = Color(0xFF67F9D0),
    glassRimWarm = Color(0xFF7AD8FF),
    navBase = Color(0xFF081D21),
    navGlow = Color(0xFF34F5B8),
    orbA = Color(0xFF19D89B),
    orbB = Color(0xFF28B8F6),
    orbC = Color(0xFF8B5CF6),
    orbD = Color(0xFF6EE7C8),
    wallpaperStyle = WallpaperStyle.AURORA_CURTAINS,
    statusUpdated = Color(0xFF34F5B8),
    statusOutdated = Color(0xFFFF7A8F),
    statusKey = Color(0xFFFCD34D),
    luaPalette = LuaPalette(
        keyword = Color(0xFFC4B5FD),
        global = Color(0xFF38BDF8),
        string = Color(0xFF34F5B8),
        comment = Color(0xFF618B87),
        number = Color(0xFFFCD34D),
        function = Color(0xFF67E8F9),
        plain = Color(0xFFE6FFF8),
        gutter = Color(0xFF477270)
    )
)

val SunsetSpec = ThemeSpec(
    isDark = true,
    colors = makeDarkScheme(
        bg = Color(0xFF160B12),
        surface = Color(0xFF2B1721),
        surfaceLow = Color(0xFF1F1018),
        surfaceHigh = Color(0xFF3C222E),
        surfaceHighest = Color(0xFF4D2D3B),
        onBg = Color(0xFFFFF5EE),
        onMuted = Color(0xFFDAB9B2),
        primary = Color(0xFFFF9659),
        secondary = Color(0xFFFFD166),
        tertiary = Color(0xFFFF5E8A),
        outline = Color(0xFF734857),
        outlineVariant = Color(0xFF4B2B37)
    ),
    bgTop = Color(0xFF2D1420),
    bgBottom = Color(0xFF10070C),
    glassBase = Color(0xFF291620),
    glassOpacity = 0.60f,
    glassOpacitySolid = 0.94f,
    glassRimCool = Color(0xFFFFC18A),
    glassRimWarm = Color(0xFFFF8AA8),
    navBase = Color(0xFF22111A),
    navGlow = Color(0xFFFF9659),
    orbA = Color(0xFFFF7A45),
    orbB = Color(0xFFFFB84D),
    orbC = Color(0xFFFF4D7D),
    orbD = Color(0xFF9D4EDD),
    wallpaperStyle = WallpaperStyle.SOLAR_HORIZON,
    statusUpdated = Color(0xFF6EE7B7),
    statusOutdated = Color(0xFFFF6B7A),
    statusKey = Color(0xFFFFD166),
    luaPalette = LuaPalette(
        keyword = Color(0xFFFF80A8),
        global = Color(0xFFFFCA70),
        string = Color(0xFF8BE8B5),
        comment = Color(0xFF9E777F),
        number = Color(0xFFFFB074),
        function = Color(0xFFFFD9A0),
        plain = Color(0xFFFFF2EA),
        gutter = Color(0xFF7C5A63)
    )
)

val SakuraSpec = ThemeSpec(
    isDark = false,
    colors = makeLightScheme(
        bg = Color(0xFFEDD2E0),
        surface = Color(0xFFFFFBFD),
        surfaceLow = Color(0xFFFAF0F5),
        surfaceHigh = Color(0xFFEEDDE6),
        surfaceHighest = Color(0xFFE3C8D6),
        onBg = Color(0xFF260E1C),
        onMuted = Color(0xFF5D374E),
        primary = Color(0xFFC12A68),
        secondary = Color(0xFF7E22CE),
        tertiary = Color(0xFFB45309),
        outline = Color(0xFFBC809E),
        outlineVariant = Color(0xFFDCC0CE)
    ),
    bgTop = Color(0xFFE6C2D5),
    bgBottom = Color(0xFFF2DDE8),
    glassBase = Color(0xFFFFFBFD),
    glassOpacity = 0.90f,
    glassOpacitySolid = 0.98f,
    glassRimCool = Color(0xFFC27CA0),
    glassRimWarm = Color(0xFFD69CB9),
    navBase = Color(0xFFFFF7FB),
    navGlow = Color(0xFFC12A68),
    orbA = Color(0xFFDE669A),
    orbB = Color(0xFFAE76DE),
    orbC = Color(0xFFE39874),
    orbD = Color(0xFFE8B4CB),
    wallpaperStyle = WallpaperStyle.SAKURA_PETALS,
    statusUpdated = Color(0xFF157A39),
    statusOutdated = Color(0xFFB3123A),
    statusKey = Color(0xFF8F4200),
    luaPalette = LuaPalette(
        keyword = Color(0xFFAD1457),
        global = Color(0xFF6D28D9),
        string = Color(0xFF117537),
        comment = Color(0xFF785266),
        number = Color(0xFF9A4400),
        function = Color(0xFF880E4F),
        plain = Color(0xFF2B1120),
        gutter = Color(0xFF8D677B)
    )
)

val LavenderSpec = ThemeSpec(
    isDark = true,
    colors = makeDarkScheme(
        bg = Color(0xFF100921),
        surface = Color(0xFF21163A),
        surfaceLow = Color(0xFF170F2C),
        surfaceHigh = Color(0xFF302252),
        surfaceHighest = Color(0xFF3F2E6A),
        onBg = Color(0xFFF7F2FF),
        onMuted = Color(0xFFC5B9E3),
        primary = Color(0xFFB89CFF),
        secondary = Color(0xFFF472B6),
        tertiary = Color(0xFF67E8F9),
        outline = Color(0xFF5D4C87),
        outlineVariant = Color(0xFF3A2D5C)
    ),
    bgTop = Color(0xFF1C103A),
    bgBottom = Color(0xFF0A0516),
    glassBase = Color(0xFF201538),
    glassOpacity = 0.60f,
    glassOpacitySolid = 0.94f,
    glassRimCool = Color(0xFFCBB6FF),
    glassRimWarm = Color(0xFFF8A5D4),
    navBase = Color(0xFF19102F),
    navGlow = Color(0xFFB89CFF),
    orbA = Color(0xFF8B5CF6),
    orbB = Color(0xFFEC4899),
    orbC = Color(0xFF6366F1),
    orbD = Color(0xFF67E8F9),
    wallpaperStyle = WallpaperStyle.NEBULA_PRISMS,
    statusUpdated = Color(0xFF4ADE98),
    statusOutdated = Color(0xFFFF7A96),
    statusKey = Color(0xFFFCD34D),
    luaPalette = LuaPalette(
        keyword = Color(0xFFF472B6),
        global = Color(0xFF67E8F9),
        string = Color(0xFF7CF0BE),
        comment = Color(0xFF8273A8),
        number = Color(0xFFFCD34D),
        function = Color(0xFFC4B5FD),
        plain = Color(0xFFF2ECFF),
        gutter = Color(0xFF695A8C)
    )
)

val CyberMintSpec = ThemeSpec(
    isDark = true,
    colors = makeDarkScheme(
        bg = Color(0xFF061114),
        surface = Color(0xFF102329),
        surfaceLow = Color(0xFF09181D),
        surfaceHigh = Color(0xFF1A353D),
        surfaceHighest = Color(0xFF244650),
        onBg = Color(0xFFE8FFF8),
        onMuted = Color(0xFF9EC7C2),
        primary = Color(0xFF2EE6A6),
        secondary = Color(0xFF22D3EE),
        tertiary = Color(0xFFA3E635),
        outline = Color(0xFF346269),
        outlineVariant = Color(0xFF1E3F45)
    ),
    bgTop = Color(0xFF0A2026),
    bgBottom = Color(0xFF040B0D),
    glassBase = Color(0xFF0F2227),
    glassOpacity = 0.62f,
    glassOpacitySolid = 0.94f,
    glassRimCool = Color(0xFF5DF5C4),
    glassRimWarm = Color(0xFF67E8F9),
    navBase = Color(0xFF0B1C21),
    navGlow = Color(0xFF2EE6A6),
    orbA = Color(0xFF10B981),
    orbB = Color(0xFF06B6D4),
    orbC = Color(0xFF84CC16),
    orbD = Color(0xFF2DD4BF),
    wallpaperStyle = WallpaperStyle.SONAR_RINGS,
    statusUpdated = Color(0xFF2EE6A6),
    statusOutdated = Color(0xFFFF6E7F),
    statusKey = Color(0xFFFDE047),
    luaPalette = LuaPalette(
        keyword = Color(0xFF38BDF8),
        global = Color(0xFFA3E635),
        string = Color(0xFF2EE6A6),
        comment = Color(0xFF5B8280),
        number = Color(0xFFFDE047),
        function = Color(0xFF67E8F9),
        plain = Color(0xFFE6FFF8),
        gutter = Color(0xFF446A68)
    )
)

val CrimsonSpec = ThemeSpec(
    isDark = true,
    colors = makeDarkScheme(
        bg = Color(0xFF15070D),
        surface = Color(0xFF2B121D),
        surfaceLow = Color(0xFF1E0B13),
        surfaceHigh = Color(0xFF3E1B2B),
        surfaceHighest = Color(0xFF502438),
        onBg = Color(0xFFFFF1F4),
        onMuted = Color(0xFFDAB4BE),
        primary = Color(0xFFFF5773),
        secondary = Color(0xFFFFB057),
        tertiary = Color(0xFFE879F9),
        outline = Color(0xFF733F51),
        outlineVariant = Color(0xFF4B2433)
    ),
    bgTop = Color(0xFF2B0E1A),
    bgBottom = Color(0xFF0E0408),
    glassBase = Color(0xFF29111B),
    glassOpacity = 0.60f,
    glassOpacitySolid = 0.94f,
    glassRimCool = Color(0xFFFF889E),
    glassRimWarm = Color(0xFFFFC580),
    navBase = Color(0xFF210D16),
    navGlow = Color(0xFFFF5773),
    orbA = Color(0xFFE11D48),
    orbB = Color(0xFFF97316),
    orbC = Color(0xFFC026D3),
    orbD = Color(0xFFFF758F),
    wallpaperStyle = WallpaperStyle.VELVET_BEAMS,
    statusUpdated = Color(0xFF52E5A8),
    statusOutdated = Color(0xFFFF7084),
    statusKey = Color(0xFFFFC46B),
    luaPalette = LuaPalette(
        keyword = Color(0xFFFF7793),
        global = Color(0xFFFFBC6B),
        string = Color(0xFF7EE8B8),
        comment = Color(0xFF9C6E7B),
        number = Color(0xFFFDE08D),
        function = Color(0xFFF0ABFC),
        plain = Color(0xFFFFEEF2),
        gutter = Color(0xFF7D5360)
    )
)

fun AppTheme.resolveSpec(systemDark: Boolean): ThemeSpec = when (this) {
    AppTheme.SYSTEM -> if (systemDark) MidnightSpec else CrystalSpec
    AppTheme.MIDNIGHT -> MidnightSpec
    AppTheme.CRYSTAL -> CrystalSpec
    AppTheme.OBSIDIAN -> ObsidianSpec
    AppTheme.AURORA -> AuroraSpec
    AppTheme.SUNSET -> SunsetSpec
    AppTheme.SAKURA -> SakuraSpec
    AppTheme.LAVENDER -> LavenderSpec
    AppTheme.CYBER_MINT -> CyberMintSpec
    AppTheme.CRIMSON -> CrimsonSpec
}

val WeaoTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = MontserratFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 32.sp,
        lineHeight = 40.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = MontserratFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 26.sp,
        lineHeight = 34.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = MontserratFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 30.sp
    ),
    titleLarge = TextStyle(
        fontFamily = MontserratFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 27.sp
    ),
    titleMedium = TextStyle(
        fontFamily = MontserratFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 23.sp
    ),
    titleSmall = TextStyle(
        fontFamily = MontserratFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = MontserratFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = MontserratFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 21.sp
    ),
    bodySmall = TextStyle(
        fontFamily = MontserratFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 18.sp
    ),
    labelLarge = TextStyle(
        fontFamily = MontserratFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = MontserratFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontFamily = MontserratFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 15.sp
    )
)

val WeaoShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(17.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(27.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

val LocalReduceMotion = staticCompositionLocalOf { false }
val LocalThemeSpec = staticCompositionLocalOf { MidnightSpec }

@Composable
fun isLightTheme(): Boolean = MaterialTheme.colorScheme.background.luminance() > 0.5f

@Composable
fun WeaoTheme(
    theme: AppTheme,
    textSize: AppTextSize = AppTextSize.DEFAULT,
    reduceMotion: Boolean = false,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val rawSpec = theme.resolveSpec(systemDark)
    val animatedSpec = if (reduceMotion) rawSpec else animateThemeSpec(rawSpec)
    val dark = rawSpec.isDark

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val activity = view.context.findActivity() ?: return@SideEffect
            WindowCompat.getInsetsController(activity.window, view).apply {
                isAppearanceLightStatusBars = !dark
                isAppearanceLightNavigationBars = !dark
            }
        }
    }

    val baseDensity = LocalDensity.current
    val textDensity = Density(
        density = baseDensity.density,
        fontScale = baseDensity.fontScale * textSize.scale
    )
    CompositionLocalProvider(
        LocalDensity provides textDensity,
        LocalReduceMotion provides reduceMotion,
        LocalThemeSpec provides animatedSpec
    ) {
        MaterialTheme(
            colorScheme = animatedSpec.colors,
            typography = WeaoTypography,
            shapes = WeaoShapes,
            content = content
        )
    }
}

@Composable
private fun animateThemeSpec(target: ThemeSpec): ThemeSpec {
    val spec = tween<Color>(durationMillis = 360, easing = IosMotion.Smooth)
    @Composable fun c(value: Color, label: String): Color =
        animateColorAsState(value, spec, label = label).value
    val t = target.colors
    val colors = t.copy(
        primary = c(t.primary, "thPrimary"),
        onPrimary = c(t.onPrimary, "thOnPrimary"),
        primaryContainer = c(t.primaryContainer, "thPrimaryContainer"),
        onPrimaryContainer = c(t.onPrimaryContainer, "thOnPrimaryContainer"),
        secondary = c(t.secondary, "thSecondary"),
        tertiary = c(t.tertiary, "thTertiary"),
        background = c(t.background, "thBackground"),
        onBackground = c(t.onBackground, "thOnBackground"),
        surface = c(t.surface, "thSurface"),
        onSurface = c(t.onSurface, "thOnSurface"),
        surfaceVariant = c(t.surfaceVariant, "thSurfaceVariant"),
        onSurfaceVariant = c(t.onSurfaceVariant, "thOnSurfaceVariant"),
        error = c(t.error, "thError"),
        outline = c(t.outline, "thOutline"),
        outlineVariant = c(t.outlineVariant, "thOutlineVariant"),
        surfaceContainerLow = c(t.surfaceContainerLow, "thSurfaceLow"),
        surfaceContainer = c(t.surfaceContainer, "thSurface"),
        surfaceContainerHigh = c(t.surfaceContainerHigh, "thSurfaceHigh"),
        surfaceContainerHighest = c(t.surfaceContainerHighest, "thSurfaceHighest")
    )
    return target.copy(
        colors = colors,
        bgTop = c(target.bgTop, "thBgTop"),
        bgBottom = c(target.bgBottom, "thBgBottom"),
        glassBase = c(target.glassBase, "thGlassBase"),
        glassRimCool = c(target.glassRimCool, "thRimCool"),
        glassRimWarm = c(target.glassRimWarm, "thRimWarm"),
        navBase = c(target.navBase, "thNavBase"),
        navGlow = c(target.navGlow, "thNavGlow"),
        orbA = c(target.orbA, "thOrbA"),
        orbB = c(target.orbB, "thOrbB"),
        orbC = c(target.orbC, "thOrbC"),
        orbD = c(target.orbD, "thOrbD"),
        statusUpdated = c(target.statusUpdated, "thUpdated"),
        statusOutdated = c(target.statusOutdated, "thOutdated"),
        statusKey = c(target.statusKey, "thKey")
    )
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
