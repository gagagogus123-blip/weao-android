package gg.weao.companion.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import gg.weao.companion.ui.theme.IosMotion
import gg.weao.companion.ui.theme.LocalThemeSpec
import gg.weao.companion.ui.theme.ThemeSpec
import gg.weao.companion.ui.theme.WallpaperStyle
import gg.weao.companion.ui.theme.motionAwareFloat
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Harmonized iOS Liquid Glass surface tinted dynamically from the active ThemeSpec.
 */
@Composable
fun Modifier.glass(
    shape: Shape = CircleShape,
    tint: Color = Color.Transparent,
    elevation: Dp = 0.dp,
    solid: Boolean = false
): Modifier {
    val spec = LocalThemeSpec.current
    val light = !spec.isDark
    val white = Color.White
    val opacity = if (solid) spec.glassOpacitySolid else spec.glassOpacity
    val shadowTint = if (light) spec.colors.onBackground.copy(alpha = 0.14f) else Color.Black.copy(alpha = 0.42f)
    val raised = if (elevation > 0.dp) {
        shadow(elevation, shape, clip = false, ambientColor = shadowTint, spotColor = shadowTint)
    } else {
        this
    }
    return raised
        .clip(shape)
        .background(spec.glassBase.copy(alpha = opacity))
        .background(tint)
        .background(
            Brush.verticalGradient(
                0f to white.copy(alpha = if (light) 0.22f else 0.125f),
                0.30f to white.copy(alpha = if (light) 0.06f else 0.030f),
                0.76f to Color.Transparent,
                1f to spec.glassRimCool.copy(alpha = if (light) 0.08f else 0.085f)
            )
        )
        .border(
            width = if (light) 1.dp else 0.85.dp,
            brush = Brush.linearGradient(
                0f to if (light) spec.glassRimCool.copy(alpha = 0.46f) else white.copy(alpha = 0.38f),
                0.34f to spec.glassRimCool.copy(alpha = if (light) 0.32f else 0.16f),
                0.68f to spec.glassRimWarm.copy(alpha = if (light) 0.26f else 0.12f),
                1f to if (light) spec.glassRimCool.copy(alpha = 0.40f) else white.copy(alpha = 0.24f)
            ),
            shape = shape
        )
}

@Composable
fun AmbientBackground(modifier: Modifier = Modifier) {
    val spec = LocalThemeSpec.current
    val transition = rememberInfiniteTransition(label = "themeWallpaper")
    val driftA by transition.motionAwareFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(17500, easing = IosMotion.Smooth),
            RepeatMode.Reverse
        ),
        label = "driftA"
    )
    val driftB by transition.motionAwareFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(23500, easing = IosMotion.Smooth),
            RepeatMode.Reverse
        ),
        label = "driftB"
    )
    val breathe by transition.motionAwareFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(12500, easing = IosMotion.Smooth),
            RepeatMode.Reverse
        ),
        label = "breathe"
    )
    val orbit by transition.motionAwareFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            tween(30000, easing = LinearEasing),
            RepeatMode.Restart
        ),
        label = "orbit"
    )

    Canvas(modifier.fillMaxSize()) {
        drawThemeWallpaper(spec, driftA, driftB, breathe, orbit, isMini = false)
    }
}

/**
 * Static miniature preview of a theme's unique wallpaper for the Theme Gallery picker.
 */
@Composable
fun MiniThemeWallpaper(
    spec: ThemeSpec,
    modifier: Modifier = Modifier
) {
    Canvas(modifier) {
        drawThemeWallpaper(spec, driftA = 0.42f, driftB = 0.62f, breathe = 0.50f, orbit = 38f, isMini = true)
    }
}

private fun DrawScope.drawThemeWallpaper(
    spec: ThemeSpec,
    driftA: Float,
    driftB: Float,
    breathe: Float,
    orbit: Float,
    isMini: Boolean
) {
    // Rich vertical base gradient
    drawRect(
        brush = Brush.verticalGradient(listOf(spec.bgTop, spec.colors.background, spec.bgBottom))
    )
    when (spec.wallpaperStyle) {
        WallpaperStyle.ORBITAL_SPHERES -> drawOrbitalSpheres(spec, driftA, driftB, breathe, orbit, isMini)
        WallpaperStyle.SUNLIT_BUBBLES -> drawSunlitBubbles(spec, driftA, driftB, breathe, orbit, isMini)
        WallpaperStyle.LUNAR_HALOS -> drawLunarHalos(spec, driftA, driftB, breathe, orbit, isMini)
        WallpaperStyle.AURORA_CURTAINS -> drawAuroraCurtains(spec, driftA, driftB, breathe, orbit, isMini)
        WallpaperStyle.SOLAR_HORIZON -> drawSolarHorizon(spec, driftA, driftB, breathe, orbit, isMini)
        WallpaperStyle.SAKURA_PETALS -> drawSakuraPetals(spec, driftA, driftB, breathe, orbit, isMini)
        WallpaperStyle.NEBULA_PRISMS -> drawNebulaPrisms(spec, driftA, driftB, breathe, orbit, isMini)
        WallpaperStyle.SONAR_RINGS -> drawSonarRings(spec, driftA, driftB, breathe, orbit, isMini)
        WallpaperStyle.VELVET_BEAMS -> drawVelvetBeams(spec, driftA, driftB, breathe, orbit, isMini)
    }
}

private fun DrawScope.wash(x: Float, y: Float, radiusFactor: Float, color: Color, strength: Float) {
    val c = Offset(size.width * x, size.height * y)
    val r = size.width * radiusFactor
    drawCircle(
        brush = Brush.radialGradient(
            listOf(color.copy(alpha = strength), Color.Transparent),
            center = c,
            radius = r
        ),
        radius = r,
        center = c
    )
}

/** 1. Midnight Glass — deep orbital liquid glass spheres with caustic ice rims. */
private fun DrawScope.drawOrbitalSpheres(
    spec: ThemeSpec, dA: Float, dB: Float, br: Float, orbit: Float, mini: Boolean
) {
    val w = size.width; val h = size.height
    val rad = orbit * (PI.toFloat() / 180f)
    val shift = (dA - 0.5f) * 0.07f
    val shiftB = (dB - 0.5f) * 0.08f
    wash(0.90f + shift, 0.06f, 0.92f, spec.orbA, 0.58f)
    wash(0.06f - shiftB, 0.22f, 0.72f, lerp(spec.orbC, spec.orbA, 0.45f), 0.24f)
    wash(1.06f + shiftB, 0.42f, 0.76f, spec.orbB, 0.38f)
    wash(0.0f + shift, 0.80f, 0.86f, spec.orbA, 0.38f)
    wash(0.84f - shift, 1.02f, 0.88f, spec.orbB, 0.30f)

    lens(Offset(w * (0.86f + shift * 0.8f), h * (0.09f + shiftB * 0.4f)),
        w * (0.29f + (br - 0.5f) * 0.02f), spec.orbA, spec.orbC, false, spec.orbD, -24f + sin(rad) * 14f)
    lens(Offset(w * (0.61f + shiftB * 0.8f), h * (0.16f - shift * 0.4f)),
        w * 0.062f, spec.orbB, spec.orbC, false, spec.orbD, -34f + cos(rad) * 16f)
    lens(Offset(w * (1.02f + shiftB * 0.6f), h * (0.43f + shift * 0.6f)),
        w * 0.24f, spec.orbB, spec.orbA, false, spec.orbC, -18f - sin(rad) * 12f)
    if (!mini) {
        lens(Offset(w * (0.11f + sin(rad) * 0.03f), h * (0.31f + shiftB * 0.5f)),
            w * 0.045f, spec.orbC, spec.orbA, false, spec.orbB, -30f)
    }
    lens(Offset(w * (-0.08f + shift * 0.9f), h * (0.76f - shiftB * 0.5f)),
        w * 0.40f, spec.orbA, spec.orbB, false, spec.orbC, -28f + cos(rad) * 10f)
    lens(Offset(w * (0.82f - shiftB * 0.7f), h * (0.91f + shift * 0.4f)),
        w * 0.165f, spec.orbB, spec.orbC, false, spec.orbD, -20f)
}

/** 2. Crystal Day — airy porcelain sky with sunlit daylight crystal bubbles. */
private fun DrawScope.drawSunlitBubbles(
    spec: ThemeSpec, dA: Float, dB: Float, br: Float, orbit: Float, mini: Boolean
) {
    val w = size.width; val h = size.height
    val rad = orbit * (PI.toFloat() / 180f)
    val sA = (dA - 0.5f) * 0.07f
    val sB = (dB - 0.5f) * 0.07f
    wash(0.18f + sA, 0.06f, 0.78f, Color.White, 0.24f)
    wash(0.92f - sB, 0.12f, 0.85f, spec.orbA, 0.32f)
    wash(0.08f + sB, 0.46f, 0.75f, spec.orbC, 0.22f)
    wash(0.95f + sA, 0.68f, 0.82f, spec.orbB, 0.22f)
    wash(0.28f - sA, 0.96f, 0.78f, spec.orbD, 0.16f)

    lens(Offset(w * (0.84f + sA), h * (0.12f + sB * 0.4f)),
        w * (0.28f + (br - 0.5f) * 0.018f), spec.orbA, spec.orbC, true, spec.orbD, -22f + sin(rad) * 12f)
    lens(Offset(w * (0.22f - sB), h * (0.24f + sA * 0.5f)),
        w * 0.11f, spec.orbC, spec.orbA, true, spec.orbB, -28f)
    lens(Offset(w * (0.94f + sB), h * (0.55f - sA * 0.5f)),
        w * 0.22f, spec.orbB, spec.orbC, true, spec.orbD, -16f)
    if (!mini) {
        lens(Offset(w * (0.64f + sA * 0.9f), h * (0.36f - sB * 0.5f)),
            w * 0.055f, spec.orbD, spec.orbC, true, spec.orbB, -36f)
    }
    lens(Offset(w * (0.08f + sA * 0.7f), h * (0.84f + sB * 0.4f)),
        w * 0.34f, spec.orbA, spec.orbB, true, spec.orbC, -25f)
}

/** 3. Obsidian OLED — pure black void with razor-thin lunar crescent halos. */
private fun DrawScope.drawLunarHalos(
    spec: ThemeSpec, dA: Float, dB: Float, br: Float, orbit: Float, mini: Boolean
) {
    val w = size.width; val h = size.height
    val rad = orbit * (PI.toFloat() / 180f)
    val drift = (dA - 0.5f) * 0.04f
    val driftY = (dB - 0.5f) * 0.03f
    // Subtle deep-ice sheen (stays overwhelmingly #000000 for OLED battery savings)
    wash(0.86f + drift, 0.12f, 0.62f, spec.orbB, 0.14f)
    wash(0.10f - drift, 0.86f, 0.58f, spec.orbA, 0.10f)

    fun halo(center: Offset, r: Float, startDeg: Float, sweepDeg: Float, color: Color) {
        val strokeW = (if (mini) 1.dp.toPx() else 1.25.dp.toPx())
        drawCircle(color.copy(alpha = 0.08f), r, center, style = Stroke(strokeW * 0.7f))
        drawArc(
            brush = Brush.sweepGradient(
                0f to Color.Transparent,
                0.20f to color.copy(alpha = 0.68f),
                0.45f to Color.White.copy(alpha = 0.85f),
                0.68f to color.copy(alpha = 0.25f),
                1f to Color.Transparent,
                center = center
            ),
            startAngle = startDeg,
            sweepAngle = sweepDeg,
            useCenter = false,
            topLeft = center - Offset(r, r),
            size = Size(r * 2, r * 2),
            style = Stroke(width = strokeW * 1.4f, cap = StrokeCap.Round)
        )
    }

    val r1 = w * (0.36f + (br - 0.5f) * 0.016f)
    halo(Offset(w * (0.86f + drift), h * (0.14f + driftY)), r1, 145f + sin(rad) * 18f, 175f, spec.orbB)
    halo(Offset(w * (0.86f + drift), h * (0.14f + driftY)), r1 * 0.72f, 200f - cos(rad) * 20f, 120f, spec.orbC)
    halo(Offset(w * (0.04f - drift), h * (0.78f - driftY)), w * 0.42f, -35f + cos(rad) * 14f, 140f, spec.orbA)
    if (!mini) {
        val stars = listOf(0.18f to 0.14f, 0.42f to 0.09f, 0.28f to 0.42f, 0.76f to 0.52f, 0.62f to 0.82f, 0.88f to 0.72f, 0.14f to 0.60f)
        stars.forEachIndexed { idx, (sx, sy) ->
            val twinkle = 0.28f + 0.55f * (0.5f + 0.5f * sin(rad * 2f + idx * 1.7f))
            val p = Offset(w * sx, h * sy)
            drawCircle(Color.White.copy(alpha = twinkle * 0.55f), 2.2.dp.toPx(), p)
            drawCircle(spec.orbB.copy(alpha = twinkle * 0.22f), 6.dp.toPx(), p)
        }
    }
}

/** 4. Aurora Borealis — flowing sinuous northern lights curtains + glacial droplets. */
private fun DrawScope.drawAuroraCurtains(
    spec: ThemeSpec, dA: Float, dB: Float, br: Float, orbit: Float, mini: Boolean
) {
    val w = size.width; val h = size.height
    val rad = orbit * (PI.toFloat() / 180f)
    wash(0.24f, 0.12f, 0.90f, spec.orbA, 0.28f)
    wash(0.84f, 0.28f, 0.85f, spec.orbB, 0.28f)
    wash(0.55f, 0.82f, 0.90f, spec.orbC, 0.24f)

    fun curtain(yBase: Float, amp: Float, thickness: Float, color: Color, phaseOff: Float, alpha: Float) {
        val path = Path().apply {
            moveTo(-w * 0.1f, h * yBase)
            cubicTo(
                w * 0.22f, h * (yBase - amp) + sin(rad + phaseOff) * h * 0.03f,
                w * 0.58f, h * (yBase + amp) + cos(rad + phaseOff) * h * 0.035f,
                w * 1.12f, h * (yBase - amp * 0.45f)
            )
            lineTo(w * 1.12f, h * (yBase + thickness))
            cubicTo(
                w * 0.62f, h * (yBase + thickness + amp * 0.7f),
                w * 0.24f, h * (yBase + thickness - amp * 0.6f),
                -w * 0.1f, h * (yBase + thickness * 0.8f)
            )
            close()
        }
        drawPath(
            path,
            brush = Brush.verticalGradient(
                0f to Color.Transparent,
                0.35f to color.copy(alpha = alpha),
                0.65f to lerp(color, spec.orbB, 0.45f).copy(alpha = alpha * 0.55f),
                1f to Color.Transparent,
                startY = h * (yBase - amp - 0.04f),
                endY = h * (yBase + thickness + amp + 0.04f)
            )
        )
        // Bright shimmering crest ribbon
        val crest = Path().apply {
            moveTo(-w * 0.1f, h * (yBase + thickness * 0.18f))
            cubicTo(
                w * 0.22f, h * (yBase - amp + thickness * 0.18f) + sin(rad + phaseOff) * h * 0.03f,
                w * 0.58f, h * (yBase + amp + thickness * 0.18f) + cos(rad + phaseOff) * h * 0.035f,
                w * 1.12f, h * (yBase - amp * 0.45f + thickness * 0.18f)
            )
        }
        drawPath(
            crest,
            brush = Brush.horizontalGradient(listOf(Color.Transparent, color.copy(alpha = alpha * 1.3f), Color.White.copy(alpha = alpha * 0.7f), Color.Transparent)),
            style = Stroke(width = if (mini) 1.5.dp.toPx() else 3.dp.toPx(), cap = StrokeCap.Round)
        )
    }

    curtain(0.08f + (dA - 0.5f) * 0.04f, 0.09f, 0.26f, spec.orbA, 0f, 0.34f)
    curtain(0.24f + (dB - 0.5f) * 0.05f, -0.07f, 0.22f, spec.orbB, 1.8f, 0.26f)
    curtain(0.68f - (dA - 0.5f) * 0.04f, 0.08f, 0.24f, spec.orbC, 3.2f, 0.22f)

    // Drifting frosted glacial droplets
    lens(Offset(w * (0.85f + (dB - 0.5f) * 0.05f), h * 0.16f), w * (0.14f + (br - 0.5f) * 0.014f), spec.orbA, spec.orbB, false, spec.orbC, -20f)
    lens(Offset(w * (0.14f + (dA - 0.5f) * 0.05f), h * 0.84f), w * 0.21f, spec.orbB, spec.orbA, false, spec.orbC, -28f)
}

/** 5. Sunset Amber — glowing twilight solar horizon discs + floating ember orbs. */
private fun DrawScope.drawSolarHorizon(
    spec: ThemeSpec, dA: Float, dB: Float, br: Float, orbit: Float, mini: Boolean
) {
    val w = size.width; val h = size.height
    val rad = orbit * (PI.toFloat() / 180f)
    val sY = (dA - 0.5f) * 0.03f
    wash(0.50f, 0.18f + sY, 1.05f, spec.orbA, 0.42f)
    wash(0.84f, 0.08f, 0.72f, spec.orbB, 0.34f)
    wash(0.12f, 0.42f, 0.80f, spec.orbC, 0.34f)
    wash(0.75f, 0.88f, 0.90f, spec.orbD, 0.30f)

    // Giant sinking solar glass disc behind top-right
    val sunCenter = Offset(w * (0.76f + (dB - 0.5f) * 0.04f), h * (0.19f + sY))
    val sunR = w * (0.31f + (br - 0.5f) * 0.02f)
    drawCircle(
        brush = Brush.verticalGradient(
            0f to spec.orbB.copy(alpha = 0.52f),
            0.55f to spec.orbA.copy(alpha = 0.34f),
            1f to spec.orbC.copy(alpha = 0.06f),
            startY = sunCenter.y - sunR,
            endY = sunCenter.y + sunR
        ),
        radius = sunR,
        center = sunCenter
    )
    drawCircle(
        brush = Brush.linearGradient(
            listOf(Color.White.copy(alpha = 0.55f), spec.orbB.copy(alpha = 0.25f), Color.Transparent),
            start = sunCenter - Offset(sunR, sunR),
            end = sunCenter + Offset(sunR, sunR)
        ),
        radius = sunR,
        center = sunCenter,
        style = Stroke(width = if (mini) 1.dp.toPx() else 1.4.dp.toPx())
    )

    // Warm sweeping horizon band
    val horizonY = h * (0.48f + (dB - 0.5f) * 0.02f)
    drawRect(
        brush = Brush.verticalGradient(
            0f to Color.Transparent,
            0.5f to spec.orbA.copy(alpha = 0.16f),
            1f to Color.Transparent,
            startY = horizonY - h * 0.14f,
            endY = horizonY + h * 0.14f
        ),
        topLeft = Offset(0f, horizonY - h * 0.14f),
        size = Size(w, h * 0.28f)
    )

    // Floating warm amber glass spheres
    lens(Offset(w * (0.12f + (dA - 0.5f) * 0.05f), h * 0.72f), w * 0.28f, spec.orbA, spec.orbB, false, spec.orbC, -26f + sin(rad) * 10f)
    lens(Offset(w * (0.86f - (dB - 0.5f) * 0.04f), h * 0.88f), w * 0.16f, spec.orbC, spec.orbB, false, spec.orbA, -18f)
    if (!mini) {
        lens(Offset(w * (0.28f + sin(rad) * 0.03f), h * 0.29f), w * 0.05f, spec.orbB, spec.orbA, false, spec.orbC, -30f)
    }
}

/** 6. Sakura Mist — delicate blush-pearl light theme with drifting glass petals. */
private fun DrawScope.drawSakuraPetals(
    spec: ThemeSpec, dA: Float, dB: Float, br: Float, orbit: Float, mini: Boolean
) {
    val w = size.width; val h = size.height
    val rad = orbit * (PI.toFloat() / 180f)
    wash(0.16f, 0.08f, 0.78f, Color.White, 0.22f)
    wash(0.88f, 0.14f, 0.88f, spec.orbA, 0.26f)
    wash(0.08f, 0.58f, 0.82f, spec.orbB, 0.20f)
    wash(0.92f, 0.86f, 0.86f, spec.orbC, 0.22f)

    // Soft rose bokeh blooms
    lens(Offset(w * (0.85f + (dA - 0.5f) * 0.05f), h * 0.12f), w * 0.26f, spec.orbA, spec.orbC, true, spec.orbB, -24f)
    lens(Offset(w * (0.06f + (dB - 0.5f) * 0.05f), h * 0.82f), w * 0.32f, spec.orbB, spec.orbA, true, spec.orbC, -20f)

    // Graceful translucent floating petals
    val petals = if (mini) {
        listOf(Triple(0.28f, 0.28f, 0.10f), Triple(0.76f, 0.56f, 0.12f), Triple(0.42f, 0.76f, 0.08f))
    } else {
        listOf(
            Triple(0.22f, 0.24f, 0.085f), Triple(0.72f, 0.36f, 0.072f),
            Triple(0.14f, 0.52f, 0.065f), Triple(0.84f, 0.62f, 0.095f),
            Triple(0.58f, 0.18f, 0.052f), Triple(0.68f, 0.86f, 0.078f)
        )
    }
    petals.forEachIndexed { i, (px, py, sizeF) ->
        val cx = w * (px + sin(rad + i * 1.4f) * 0.032f)
        val cy = h * (py + cos(rad * 0.8f + i * 1.1f) * 0.025f)
        val pw = w * sizeF * (1f + (br - 0.5f) * 0.08f)
        val ph = pw * 1.65f
        rotate(degrees = 24f + i * 37f + sin(rad + i) * 14f, pivot = Offset(cx, cy)) {
            drawOval(
                brush = Brush.linearGradient(
                    listOf(Color.White.copy(alpha = 0.72f), spec.orbA.copy(alpha = 0.36f), spec.orbC.copy(alpha = 0.18f)),
                    start = Offset(cx - pw / 2, cy - ph / 2),
                    end = Offset(cx + pw / 2, cy + ph / 2)
                ),
                topLeft = Offset(cx - pw / 2, cy - ph / 2),
                size = Size(pw, ph)
            )
            drawOval(
                color = Color.White.copy(alpha = 0.65f),
                topLeft = Offset(cx - pw / 2, cy - ph / 2),
                size = Size(pw, ph),
                style = Stroke(width = 0.9.dp.toPx())
            )
        }
    }
}

/** 7. Lavender Dusk — diagonal nebula silk sweeps + translucent floating prisms. */
private fun DrawScope.drawNebulaPrisms(
    spec: ThemeSpec, dA: Float, dB: Float, br: Float, orbit: Float, mini: Boolean
) {
    val w = size.width; val h = size.height
    val rad = orbit * (PI.toFloat() / 180f)
    wash(0.18f, 0.14f, 0.86f, spec.orbC, 0.32f)
    wash(0.86f, 0.18f, 0.90f, spec.orbA, 0.44f)
    wash(0.82f, 0.74f, 0.90f, spec.orbB, 0.32f)
    wash(0.12f, 0.88f, 0.76f, spec.orbD, 0.22f)

    // Diagonal silky nebula wave
    rotate(degrees = -22f, pivot = Offset(w * 0.5f, h * 0.5f)) {
        val bandY = h * (0.42f + (dA - 0.5f) * 0.05f)
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color.Transparent, spec.orbB.copy(alpha = 0.16f), spec.orbA.copy(alpha = 0.20f), Color.Transparent),
                startY = bandY - h * 0.20f,
                endY = bandY + h * 0.20f
            ),
            topLeft = Offset(-w * 0.3f, bandY - h * 0.20f),
            size = Size(w * 1.6f, h * 0.40f)
        )
    }

    // Translucent glass diamond prisms
    val prisms = listOf(
        Triple(0.84f, 0.18f, 0.24f),
        Triple(0.12f, 0.76f, 0.28f),
        Triple(0.86f, 0.86f, 0.14f)
    )
    prisms.forEachIndexed { idx, (px, py, sF) ->
        val cx = w * (px + (dB - 0.5f) * if (idx % 2 == 0) 0.04f else -0.04f)
        val cy = h * (py + (dA - 0.5f) * 0.03f)
        val s = w * sF * (1f + (br - 0.5f) * 0.06f)
        rotate(degrees = 45f + idx * 19f + sin(rad + idx) * 10f, pivot = Offset(cx, cy)) {
            drawRoundRect(
                brush = Brush.linearGradient(
                    listOf(Color.White.copy(alpha = 0.24f), spec.orbA.copy(alpha = 0.22f), spec.orbB.copy(alpha = 0.12f)),
                    start = Offset(cx - s / 2, cy - s / 2),
                    end = Offset(cx + s / 2, cy + s / 2)
                ),
                topLeft = Offset(cx - s / 2, cy - s / 2),
                size = Size(s, s),
                cornerRadius = CornerRadius(s * 0.24f, s * 0.24f)
            )
            drawRoundRect(
                brush = Brush.linearGradient(
                    listOf(Color.White.copy(alpha = 0.65f), spec.orbD.copy(alpha = 0.24f), spec.orbB.copy(alpha = 0.35f)),
                    start = Offset(cx - s / 2, cy - s / 2),
                    end = Offset(cx + s / 2, cy + s / 2)
                ),
                topLeft = Offset(cx - s / 2, cy - s / 2),
                size = Size(s, s),
                cornerRadius = CornerRadius(s * 0.24f, s * 0.24f),
                style = Stroke(width = if (mini) 1.dp.toPx() else 1.25.dp.toPx())
            )
        }
    }
    if (!mini) {
        listOf(0.24f to 0.12f, 0.56f to 0.09f, 0.72f to 0.44f, 0.22f to 0.38f, 0.46f to 0.88f).forEachIndexed { i, (sx, sy) ->
            val a = 0.25f + 0.45f * (0.5f + 0.5f * cos(rad * 2f + i * 2.1f))
            drawCircle(Color.White.copy(alpha = a * 0.7f), 2.dp.toPx(), Offset(w * sx, h * sy))
        }
    }
}

/** 8. Cyber Mint — concentric translucent sonar rings + crisp frosted capsules. */
private fun DrawScope.drawSonarRings(
    spec: ThemeSpec, dA: Float, dB: Float, br: Float, orbit: Float, mini: Boolean
) {
    val w = size.width; val h = size.height
    val rad = orbit * (PI.toFloat() / 180f)
    wash(0.86f, 0.10f, 0.84f, spec.orbA, 0.34f)
    wash(0.08f, 0.82f, 0.88f, spec.orbB, 0.32f)
    wash(0.92f, 0.62f, 0.65f, spec.orbC, 0.16f)

    // Concentric sonar ripples anchored at top-right and bottom-left
    val topCenter = Offset(w * 0.88f, h * 0.10f)
    for (i in 1..4) {
        val rr = w * (0.12f + i * 0.145f + (br - 0.5f) * 0.025f)
        drawCircle(
            color = spec.orbA.copy(alpha = (0.34f - i * 0.06f).coerceAtLeast(0.07f)),
            radius = rr,
            center = topCenter,
            style = Stroke(width = if (mini) 0.9.dp.toPx() else 1.25.dp.toPx())
        )
    }
    val botCenter = Offset(w * 0.06f, h * 0.84f)
    for (i in 1..3) {
        val rr = w * (0.14f + i * 0.16f + (1f - br - 0.5f) * 0.025f)
        drawCircle(
            color = spec.orbB.copy(alpha = (0.30f - i * 0.065f).coerceAtLeast(0.07f)),
            radius = rr,
            center = botCenter,
            style = Stroke(width = if (mini) 0.9.dp.toPx() else 1.2.dp.toPx())
        )
    }
    // Crisp glass orb accents
    lens(Offset(w * (0.82f + (dA - 0.5f) * 0.04f), h * 0.14f), w * 0.16f, spec.orbA, spec.orbB, false, spec.orbC, -20f + sin(rad) * 14f)
    lens(Offset(w * (0.10f + (dB - 0.5f) * 0.04f), h * 0.82f), w * 0.22f, spec.orbB, spec.orbA, false, spec.orbC, -28f)
}

/** 9. Crimson Velvet — dramatic diagonal ruby light beams + garnet glass domes. */
private fun DrawScope.drawVelvetBeams(
    spec: ThemeSpec, dA: Float, dB: Float, br: Float, orbit: Float, mini: Boolean
) {
    val w = size.width; val h = size.height
    val rad = orbit * (PI.toFloat() / 180f)
    wash(0.84f, 0.08f, 0.88f, spec.orbA, 0.44f)
    wash(0.08f, 0.34f, 0.72f, spec.orbC, 0.24f)
    wash(0.14f, 0.88f, 0.88f, spec.orbB, 0.28f)

    // Dramatic soft diagonal velvet light shafts
    rotate(degrees = 26f, pivot = Offset(w * 0.5f, h * 0.4f)) {
        val sx = w * (0.28f + (dA - 0.5f) * 0.08f)
        drawRect(
            brush = Brush.horizontalGradient(
                listOf(Color.Transparent, spec.orbA.copy(alpha = 0.20f), spec.orbB.copy(alpha = 0.10f), Color.Transparent),
                startX = sx - w * 0.18f,
                endX = sx + w * 0.18f
            ),
            topLeft = Offset(sx - w * 0.18f, -h * 0.3f),
            size = Size(w * 0.36f, h * 1.6f)
        )
        val sx2 = w * (0.76f - (dB - 0.5f) * 0.06f)
        drawRect(
            brush = Brush.horizontalGradient(
                listOf(Color.Transparent, spec.orbC.copy(alpha = 0.16f), spec.orbA.copy(alpha = 0.12f), Color.Transparent),
                startX = sx2 - w * 0.14f,
                endX = sx2 + w * 0.14f
            ),
            topLeft = Offset(sx2 - w * 0.14f, -h * 0.3f),
            size = Size(w * 0.28f, h * 1.6f)
        )
    }

    // Deep luminous garnet glass domes
    lens(Offset(w * (0.86f + (dA - 0.5f) * 0.05f), h * 0.11f),
        w * (0.27f + (br - 0.5f) * 0.018f), spec.orbA, spec.orbB, false, spec.orbC, -22f + sin(rad) * 12f)
    lens(Offset(w * (0.04f + (dB - 0.5f) * 0.05f), h * 0.78f),
        w * 0.35f, spec.orbA, spec.orbC, false, spec.orbB, -30f)
    if (!mini) {
        lens(Offset(w * (0.82f - (dB - 0.5f) * 0.04f), h * 0.89f),
            w * 0.14f, spec.orbB, spec.orbA, false, spec.orbD, -18f)
    }
}

/**
 * Optical iOS Liquid Glass sphere with soft outer caustics, smooth Fresnel falloff,
 * chromatic iridescence, and multi-pass feathered specular crescents.
 */
internal fun DrawScope.lens(
    center: Offset,
    r: Float,
    hue: Color,
    gleam: Color,
    light: Boolean,
    iridescence: Color = lerp(hue, Color(0xFFFFB6E6), 0.45f),
    glintAngle: Float = -24f
) {
    if (r <= 1f) return
    val pearl = Color.White
    val deepTone = if (light) lerp(hue, Color.White, 0.35f) else lerp(hue, Color(0xFF040D26), 0.72f)

    // Soft atmospheric caustic halo
    drawCircle(
        brush = Brush.radialGradient(
            0f to hue.copy(alpha = if (light) 0.14f else 0.18f),
            0.55f to gleam.copy(alpha = if (light) 0.08f else 0.09f),
            1f to Color.Transparent,
            center = center + Offset(r * 0.06f, r * 0.12f),
            radius = r * 1.40f
        ),
        radius = r * 1.40f,
        center = center + Offset(r * 0.06f, r * 0.12f)
    )

    // Translucent glass body with Fresnel rim brightening
    drawCircle(
        brush = Brush.radialGradient(
            0f to pearl.copy(alpha = if (light) 0.16f else 0.045f),
            0.48f to deepTone.copy(alpha = if (light) 0.07f else 0.11f),
            0.78f to hue.copy(alpha = if (light) 0.18f else 0.24f),
            0.91f to gleam.copy(alpha = if (light) 0.28f else 0.27f),
            0.97f to iridescence.copy(alpha = if (light) 0.22f else 0.18f),
            1f to pearl.copy(alpha = if (light) 0.32f else 0.14f),
            center = center + Offset(r * 0.08f, r * 0.09f),
            radius = r
        ),
        radius = r,
        center = center
    )

    // Opposite-side subsurface caustic bounce
    val bounceCenter = center + Offset(r * 0.28f, r * 0.36f)
    drawCircle(
        brush = Brush.radialGradient(
            0f to iridescence.copy(alpha = if (light) 0.16f else 0.14f),
            0.52f to gleam.copy(alpha = if (light) 0.10f else 0.09f),
            1f to Color.Transparent,
            center = bounceCenter,
            radius = r * 0.62f
        ),
        radius = r,
        center = center
    )

    // Upper-left skylight dome
    val domeCenter = center - Offset(r * 0.34f, r * 0.42f)
    drawCircle(
        brush = Brush.radialGradient(
            0f to pearl.copy(alpha = if (light) 0.34f else 0.24f),
            0.42f to pearl.copy(alpha = if (light) 0.12f else 0.09f),
            1f to Color.Transparent,
            center = domeCenter,
            radius = r * 0.66f
        ),
        radius = r,
        center = center
    )

    // Chromatic Fresnel outer hairline
    val rimWidth = (r * 0.018f).coerceIn(0.65.dp.toPx(), 1.4.dp.toPx())
    val rimBrush = Brush.sweepGradient(
        0.0f to hue.copy(alpha = 0.08f),
        0.14f to iridescence.copy(alpha = if (light) 0.52f else 0.42f),
        0.28f to if (light) hue.copy(alpha = 0.42f) else pearl.copy(alpha = 0.22f),
        0.46f to hue.copy(alpha = 0.06f),
        0.62f to gleam.copy(alpha = if (light) 0.58f else 0.54f),
        0.78f to if (light) pearl.copy(alpha = 0.65f) else pearl.copy(alpha = 0.62f),
        0.90f to gleam.copy(alpha = if (light) 0.38f else 0.26f),
        1.0f to hue.copy(alpha = 0.08f),
        center = center
    )
    drawCircle(
        brush = rimBrush,
        radius = r - rimWidth * 0.5f,
        center = center,
        style = Stroke(width = rimWidth)
    )

    // Multi-pass soft specular crescents
    rotate(degrees = glintAngle, pivot = center) {
        val topInset = r * 0.088f
        val topDiameter = (r - topInset) * 2f
        val topLeft = center - Offset(r - topInset, r - topInset)
        val topSize = Size(topDiameter, topDiameter)
        val baseStroke = (r * 0.048f).coerceIn(1.0.dp.toPx(), 6.dp.toPx())
        listOf(
            Triple(2.4f, if (light) 0.14f else 0.075f, 196f to 76f),
            Triple(1.55f, if (light) 0.24f else 0.135f, 200f to 68f),
            Triple(0.92f, if (light) 0.42f else 0.28f, 204f to 58f),
            Triple(0.46f, if (light) 0.72f else 0.56f, 208f to 46f)
        ).forEach { (widthFactor, alphaScale, arcAngles) ->
            drawArc(
                brush = Brush.linearGradient(
                    0f to pearl.copy(alpha = 0f),
                    0.34f to pearl.copy(alpha = alphaScale),
                    0.62f to gleam.copy(alpha = alphaScale * 0.76f),
                    1f to pearl.copy(alpha = 0f),
                    start = center + Offset(-r, -r * 0.9f),
                    end = center + Offset(r * 0.65f, -r * 0.15f)
                ),
                startAngle = arcAngles.first,
                sweepAngle = arcAngles.second,
                useCenter = false,
                topLeft = topLeft,
                size = topSize,
                style = Stroke(width = baseStroke * widthFactor, cap = StrokeCap.Round)
            )
        }

        val bottomInset = r * 0.078f
        val bottomDiameter = (r - bottomInset) * 2f
        val bottomLeft = center - Offset(r - bottomInset, r - bottomInset)
        val bottomSize = Size(bottomDiameter, bottomDiameter)
        val bottomStroke = (r * 0.030f).coerceIn(0.8.dp.toPx(), 3.2.dp.toPx())
        listOf(
            Pair(2.0f, if (light) 0.18f else 0.13f),
            Pair(0.85f, if (light) 0.42f else 0.34f)
        ).forEach { (widthFactor, alphaScale) ->
            drawArc(
                brush = Brush.linearGradient(
                    0f to gleam.copy(alpha = 0f),
                    0.45f to iridescence.copy(alpha = alphaScale),
                    0.78f to gleam.copy(alpha = alphaScale * 0.9f),
                    1f to Color.Transparent,
                    start = center + Offset(0f, r * 0.35f),
                    end = center + Offset(r, r)
                ),
                startAngle = 20f,
                sweepAngle = 64f,
                useCenter = false,
                topLeft = bottomLeft,
                size = bottomSize,
                style = Stroke(width = bottomStroke * widthFactor, cap = StrokeCap.Round)
            )
        }
    }
}
