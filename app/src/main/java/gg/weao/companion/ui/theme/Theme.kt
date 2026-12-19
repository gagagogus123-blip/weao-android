package gg.weao.companion.ui.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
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

enum class AppTheme(val key: String) {
    SYSTEM("system"),
    DARK("dark"),
    LIGHT("light"),
    AMOLED("amoled");

    companion object {
        fun fromKey(key: String?): AppTheme = entries.firstOrNull { it.key == key } ?: DARK
    }
}

enum class AppAccent(
    val key: String,
    val labelRes: Int,
    val color: Color,
    val secondary: Color,
    val tertiary: Color
) {
    GREEN("green", R.string.accent_green, WEAOGreen, WEAOBlue, WEAOAmber),
    BLUE("blue", R.string.accent_blue, Color(0xFF64A9FF), Color(0xFF06B6D4), Color(0xFFA78BFA)),
    VIOLET("violet", R.string.accent_violet, Color(0xFFA78BFA), Color(0xFF60A5FA), Color(0xFFF472B6)),
    AMBER("amber", R.string.accent_amber, Color(0xFFF59E0B), Color(0xFFFB923C), WEAOGreen),
    ROSE("rose", R.string.accent_rose, Color(0xFFF472B6), Color(0xFFC084FC), WEAOAmber),
    TEAL("teal", R.string.accent_teal, Color(0xFF2DD4BF), Color(0xFF38BDF8), WEAOAmber);

    companion object {
        fun fromKey(key: String?): AppAccent = entries.firstOrNull { it.key == key } ?: BLUE
    }
}

private fun accentScheme(base: ColorScheme, accent: AppAccent, dark: Boolean): ColorScheme {
    fun tone(color: Color): Color =
        if (dark) color else if (color == AppAccent.BLUE.color) Color(0xFF005BD3) else lerp(color, Color.Black, 0.38f)

    fun container(color: Color): Color =
        if (dark) lerp(color, Color.Black, 0.68f)
        else lerp(color, Color.White, 0.84f)

    fun onContainer(color: Color): Color =
        if (dark) lerp(color, Color.White, 0.72f)
        else lerp(color, Color.Black, 0.58f)

    val primary = tone(accent.color)
    val secondary = tone(accent.secondary)
    val tertiary = tone(accent.tertiary)
    val onAccent = if (dark) Color(0xFF07110B) else Color.White
    return base.copy(
        primary = primary,
        onPrimary = onAccent,
        primaryContainer = container(accent.color),
        onPrimaryContainer = onContainer(accent.color),
        inversePrimary = accent.color,
        secondary = secondary,
        onSecondary = onAccent,
        secondaryContainer = container(accent.secondary),
        onSecondaryContainer = onContainer(accent.secondary),
        tertiary = tertiary,
        onTertiary = onAccent,
        tertiaryContainer = container(accent.tertiary),
        onTertiaryContainer = onContainer(accent.tertiary),
        surfaceTint = primary
    )
}

private val DarkColors = darkColorScheme(
    primary = WEAOGreen,
    onPrimary = Color(0xFF04150A),
    primaryContainer = Color(0xFF0E3A23),
    onPrimaryContainer = Color(0xFFA7F3C4),
    inversePrimary = Color(0xFF15803D),
    secondary = WEAOBlue,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF1E3A8A),
    onSecondaryContainer = Color(0xFFBFDBFE),
    tertiary = WEAOAmber,
    onTertiary = Color(0xFF1C1200),
    tertiaryContainer = Color(0xFF451A03),
    onTertiaryContainer = Color(0xFFFDE68A),
    background = Color(0xFF070D1D),
    onBackground = Color.White,
    surface = Color(0xFF192338),
    onSurface = Color.White,
    surfaceVariant = Color(0xFF2C3B55),
    onSurfaceVariant = Color(0xFFC2CDE1),
    surfaceTint = WEAOGreen,
    inverseSurface = Color(0xFFE6E6E6),
    inverseOnSurface = Color(0xFF070D1D),
    error = WEAORed,
    onError = Color.White,
    errorContainer = Color(0xFF450A0A),
    onErrorContainer = Color(0xFFFECACA),
    outline = Color(0xFF586886),
    outlineVariant = Color(0xFF34425C),
    scrim = Color.Black,
    surfaceBright = Color(0xFF384766),
    surfaceDim = Color(0xFF0A1120),
    surfaceContainerLowest = Color(0xFF0A1120),
    surfaceContainerLow = Color(0xFF111B30),
    surfaceContainer = Color(0xFF192338),
    surfaceContainerHigh = Color(0xFF26344C),
    surfaceContainerHighest = Color(0xFF30405E)
)

private val AmoledColors = DarkColors.copy(
    background = Color.Black,
    surface = Color(0xFF0B0C0C),
    surfaceVariant = Color(0xFF17191A),
    surfaceDim = Color.Black,
    surfaceContainerLowest = Color.Black,
    surfaceContainerLow = Color(0xFF050505),
    surfaceContainer = Color(0xFF0B0C0C),
    surfaceContainerHigh = Color(0xFF121414),
    surfaceContainerHighest = Color(0xFF191B1B),
    outlineVariant = Color(0xFF202223)
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF15803D),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCFCE7),
    onPrimaryContainer = Color(0xFF052E16),
    inversePrimary = WEAOGreen,
    secondary = Color(0xFF2563EB),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDBEAFE),
    onSecondaryContainer = Color(0xFF172554),
    tertiary = Color(0xFFB45309),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFEF3C7),
    onTertiaryContainer = Color(0xFF451A03),
    background = Color(0xFFEDF3FF),
    onBackground = Color(0xFF0D1932),
    surface = Color.White,
    onSurface = Color(0xFF0D1932),
    surfaceVariant = Color(0xFFE6EEFC),
    onSurfaceVariant = Color(0xFF465A75),
    surfaceTint = Color(0xFF15803D),
    inverseSurface = Color(0xFF2B2F33),
    inverseOnSurface = Color(0xFFF3F4F6),
    error = Color(0xFFDC2626),
    onError = Color.White,
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF7F1D1D),
    outline = Color(0xFFC7CBD1),
    outlineVariant = Color(0xFFD2DEED),
    scrim = Color.Black,
    surfaceBright = Color.White,
    surfaceDim = Color(0xFFE8EAED),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFAFBFC),
    surfaceContainer = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFFF1F3F5),
    surfaceContainerHighest = Color(0xFFDFE9F8)
)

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

@Composable
fun isLightTheme(): Boolean = MaterialTheme.colorScheme.background.luminance() > 0.5f

@Composable
fun WeaoTheme(
    theme: AppTheme,
    accent: AppAccent = AppAccent.BLUE,
    textSize: AppTextSize = AppTextSize.DEFAULT,
    reduceMotion: Boolean = false,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val dark = when (theme) {
        AppTheme.SYSTEM -> systemDark
        AppTheme.DARK, AppTheme.AMOLED -> true
        AppTheme.LIGHT -> false
    }
    val baseColors = when {
        theme == AppTheme.AMOLED -> AmoledColors
        dark -> DarkColors
        else -> LightColors
    }
    val colors = accentScheme(baseColors, accent, dark)
    val animatedColors = if (reduceMotion) colors else animatedScheme(colors)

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
        LocalReduceMotion provides reduceMotion
    ) {
        MaterialTheme(
            colorScheme = animatedColors,
            typography = WeaoTypography,
            shapes = WeaoShapes,
            content = content
        )
    }
}

@Composable
private fun animatedScheme(target: ColorScheme): ColorScheme {
    val spec = tween<Color>(durationMillis = 260, easing = FastOutSlowInEasing)
    return target.copy(
        primary = animateColorAsState(target.primary, spec, label = "themePrimary").value,
        onPrimary = animateColorAsState(target.onPrimary, spec, label = "themeOnPrimary").value,
        primaryContainer = animateColorAsState(
            target.primaryContainer,
            spec,
            label = "themePrimaryContainer"
        ).value,
        onPrimaryContainer = animateColorAsState(
            target.onPrimaryContainer,
            spec,
            label = "themeOnPrimaryContainer"
        ).value,
        secondary = animateColorAsState(target.secondary, spec, label = "themeSecondary").value,
        tertiary = animateColorAsState(target.tertiary, spec, label = "themeTertiary").value,
        background = animateColorAsState(target.background, spec, label = "themeBackground").value,
        onBackground = animateColorAsState(
            target.onBackground,
            spec,
            label = "themeOnBackground"
        ).value,
        surface = animateColorAsState(target.surface, spec, label = "themeSurface").value,
        onSurface = animateColorAsState(target.onSurface, spec, label = "themeOnSurface").value,
        surfaceVariant = animateColorAsState(
            target.surfaceVariant,
            spec,
            label = "themeSurfaceVariant"
        ).value,
        onSurfaceVariant = animateColorAsState(
            target.onSurfaceVariant,
            spec,
            label = "themeOnSurfaceVariant"
        ).value,
        error = animateColorAsState(target.error, spec, label = "themeError").value,
        outline = animateColorAsState(target.outline, spec, label = "themeOutline").value,
        outlineVariant = animateColorAsState(
            target.outlineVariant,
            spec,
            label = "themeOutlineVariant"
        ).value,
        surfaceContainerLow = animateColorAsState(
            target.surfaceContainerLow,
            spec,
            label = "themeSurfaceContainerLow"
        ).value,
        surfaceContainer = animateColorAsState(
            target.surfaceContainer,
            spec,
            label = "themeSurfaceContainer"
        ).value,
        surfaceContainerHigh = animateColorAsState(
            target.surfaceContainerHigh,
            spec,
            label = "themeSurfaceContainerHigh"
        ).value,
        surfaceContainerHighest = animateColorAsState(
            target.surfaceContainerHighest,
            spec,
            label = "themeSurfaceContainerHighest"
        ).value
    )
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
