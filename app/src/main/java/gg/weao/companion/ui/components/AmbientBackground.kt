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
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import gg.weao.companion.ui.theme.IosMotion
import gg.weao.companion.ui.theme.isLightTheme
import gg.weao.companion.ui.theme.motionAwareFloat
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * iOS Liquid Glass surface with crisp specular top edge, soft chromatic rim,
 * and translucent body so background spheres softly illuminate through the card.
 */
@Composable
fun Modifier.glass(
    shape: Shape = CircleShape,
    tint: Color = Color.Transparent,
    elevation: Dp = 0.dp,
    solid: Boolean = false
): Modifier {
    val light = isLightTheme()
    val base = MaterialTheme.colorScheme.surface
    val white = Color.White
    val coolRim = if (light) Color(0xFF7EA2DA) else Color(0xFF9AC6FF)
    val warmRim = if (light) Color(0xFFC8DCF8) else Color(0xFFC9B8FF)
    val opacity = when {
        solid -> 0.94f
        light -> 0.72f
        else -> 0.64f
    }
    val ambientShadow = Color(0xFF0A2152).copy(alpha = if (light) 0.14f else 0.34f)
    val spotShadow = Color(0xFF071636).copy(alpha = if (light) 0.18f else 0.42f)
    val raised = if (elevation > 0.dp) {
        shadow(elevation, shape, clip = false, ambientColor = ambientShadow, spotColor = spotShadow)
    } else {
        this
    }
    return raised
        .clip(shape)
        .background(base.copy(alpha = opacity))
        .background(tint)
        .background(
            Brush.verticalGradient(
                0f to white.copy(alpha = if (light) 0.44f else 0.125f),
                0.28f to white.copy(alpha = if (light) 0.14f else 0.032f),
                0.76f to Color.Transparent,
                1f to coolRim.copy(alpha = if (light) 0.08f else 0.085f)
            )
        )
        .border(
            width = 0.85.dp,
            brush = Brush.linearGradient(
                0f to white.copy(alpha = if (light) 0.96f else 0.40f),
                0.35f to coolRim.copy(alpha = if (light) 0.24f else 0.14f),
                0.68f to warmRim.copy(alpha = if (light) 0.18f else 0.10f),
                1f to white.copy(alpha = if (light) 0.86f else 0.24f)
            ),
            shape = shape
        )
}

@Composable
fun AmbientBackground(modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val light = isLightTheme()
    val black = colors.background == Color.Black
    val accent = colors.primary
    val blue = if (light) Color(0xFF6B9EFF) else Color(0xFF2B6DF2)
    val violet = if (light) Color(0xFFA78BFA) else Color(0xFF7B4FE8)
    val ice = if (light) Color(0xFF47D7F5) else Color(0xFF37DCFA)
    val rose = if (light) Color(0xFFFFB2DF) else Color(0xFFC47BFF)

    // Desynchronized periods produce natural organic buoyancy rather than lockstep motion.
    val transition = rememberInfiniteTransition(label = "liquidWallpaper")
    val driftA by transition.motionAwareFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(18000, easing = IosMotion.Smooth),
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
            tween(13000, easing = IosMotion.Smooth),
            RepeatMode.Reverse
        ),
        label = "breathe"
    )
    val orbit by transition.motionAwareFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            tween(32000, easing = LinearEasing),
            RepeatMode.Restart
        ),
        label = "causticOrbit"
    )

    Canvas(modifier.fillMaxSize().background(colors.background)) {
        if (black) return@Canvas
        val w = size.width
        val h = size.height
        val rad = orbit * (PI.toFloat() / 180f)
        val waveX = sin(rad) * 0.022f
        val waveY = cos(rad) * 0.018f
        val washShift = (driftA - 0.5f) * 0.08f
        val washShiftB = (driftB - 0.5f) * 0.09f

        fun wash(x: Float, y: Float, radius: Float, color: Color, strength: Float) {
            val center = Offset(w * x, h * y)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(color.copy(alpha = strength), color.copy(alpha = 0f)),
                    center = center,
                    radius = radius * w
                ),
                radius = radius * w,
                center = center
            )
        }

        // Layered atmospheric colour washes for depth behind frosted cards
        wash(0.90f + washShift, 0.05f + waveY, 0.92f, blue, if (light) 0.50f else 0.58f)
        wash(0.06f - washShiftB, 0.20f + washShift, 0.72f, lerp(accent, ice, 0.50f), if (light) 0.24f else 0.22f)
        wash(1.06f + washShiftB, 0.40f - washShift, 0.74f, violet, if (light) 0.28f else 0.38f)
        wash(-0.02f + washShift, 0.78f + washShiftB, 0.84f, blue, if (light) 0.29f else 0.36f)
        wash(0.84f - washShift, 1.03f - waveY, 0.90f, lerp(violet, accent, 0.34f), if (light) 0.26f else 0.30f)

        // Hero floating glass spheres positioned cleanly around header/content framing
        lens(
            center = Offset(
                w * (0.86f + (driftA - 0.5f) * 0.055f),
                h * (0.075f + (driftB - 0.5f) * 0.032f)
            ),
            r = w * (0.29f + (breathe - 0.5f) * 0.018f),
            hue = blue,
            gleam = ice,
            light = light,
            iridescence = rose,
            glintAngle = -24f + sin(rad) * 14f
        )
        // Small buoyant pearl bubble tucked cleanly away from the status bar & wordmark
        lens(
            center = Offset(
                w * (0.61f + (driftB - 0.5f) * 0.065f),
                h * (0.145f - (driftA - 0.5f) * 0.028f)
            ),
            r = w * (0.058f + (breathe - 0.5f) * 0.006f),
            hue = violet,
            gleam = ice,
            light = light,
            iridescence = rose,
            glintAngle = -35f + cos(rad) * 18f
        )
        // Mid-right liquid orb softly refracting behind section headers
        lens(
            center = Offset(
                w * (1.02f + (driftB - 0.5f) * 0.048f),
                h * (0.415f + (driftA - 0.5f) * 0.046f)
            ),
            r = w * (0.24f + (1f - breathe - 0.5f) * 0.016f),
            hue = violet,
            gleam = blue,
            light = light,
            iridescence = ice,
            glintAngle = -18f - sin(rad) * 12f
        )
        // Delicate tiny upper-left dew bubble for asymmetric iOS wallpaper depth
        lens(
            center = Offset(
                w * (0.11f + waveX * 1.6f),
                h * (0.31f + (driftB - 0.5f) * 0.038f)
            ),
            r = w * (0.044f + (breathe - 0.5f) * 0.005f),
            hue = ice,
            gleam = accent,
            light = light,
            iridescence = violet,
            glintAngle = -30f + sin(rad * 2f) * 16f
        )
        // Large lower-left deep glass sphere anchoring the list & dock
        lens(
            center = Offset(
                w * (-0.09f + (driftA - 0.5f) * 0.062f),
                h * (0.76f - (driftB - 0.5f) * 0.042f)
            ),
            r = w * (0.41f + (1f - breathe - 0.5f) * 0.022f),
            hue = blue,
            gleam = violet,
            light = light,
            iridescence = ice,
            glintAngle = -28f + cos(rad) * 10f
        )
        // Bottom-right luminous bubble floating gently behind the floating nav bar
        lens(
            center = Offset(
                w * (0.82f - (driftB - 0.5f) * 0.056f),
                h * (0.91f + (driftA - 0.5f) * 0.030f)
            ),
            r = w * (0.165f + (breathe - 0.5f) * 0.014f),
            hue = violet,
            gleam = ice,
            light = light,
            iridescence = rose,
            glintAngle = -20f + sin(rad) * 15f
        )
    }
}

/**
 * Optical iOS Liquid Glass sphere with soft outer caustics, smooth Fresnel falloff,
 * chromatic iridescence, and curved specular window reflections.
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

    // 1. Soft atmospheric caustic halo so the bubble melts organically into the wallpaper
    drawCircle(
        brush = Brush.radialGradient(
            0f to hue.copy(alpha = if (light) 0.14f else 0.18f),
            0.55f to gleam.copy(alpha = if (light) 0.08f else 0.09f),
            1f to Color.Transparent,
            center = center + Offset(r * 0.06f, r * 0.12f),
            radius = r * 1.42f
        ),
        radius = r * 1.42f,
        center = center + Offset(r * 0.06f, r * 0.12f)
    )

    // 2. Smooth translucent glass body with inner shadow weight & soft Fresnel brightening
    drawCircle(
        brush = Brush.radialGradient(
            0f to pearl.copy(alpha = if (light) 0.14f else 0.045f),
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

    // 3. Opposite-side subsurface caustic bounce (gives authentic rounded liquid depth)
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

    // 4. Broad diffused skylight dome on upper-left quadrant
    val domeCenter = center - Offset(r * 0.34f, r * 0.42f)
    drawCircle(
        brush = Brush.radialGradient(
            0f to pearl.copy(alpha = if (light) 0.56f else 0.24f),
            0.42f to pearl.copy(alpha = if (light) 0.22f else 0.09f),
            1f to Color.Transparent,
            center = domeCenter,
            radius = r * 0.66f
        ),
        radius = r,
        center = center
    )

    // 5. Crisp yet delicate chromatic Fresnel outer hairline (no harsh wireframe stroke)
    val rimWidth = (r * 0.018f).coerceIn(0.65.dp.toPx(), 1.4.dp.toPx())
    val rimBrush = Brush.sweepGradient(
        0.0f to hue.copy(alpha = 0.08f),
        0.14f to iridescence.copy(alpha = if (light) 0.55f else 0.42f),
        0.28f to pearl.copy(alpha = if (light) 0.45f else 0.22f),
        0.46f to hue.copy(alpha = 0.06f),
        0.62f to gleam.copy(alpha = if (light) 0.62f else 0.54f),
        0.78f to pearl.copy(alpha = if (light) 0.85f else 0.62f),
        0.90f to gleam.copy(alpha = if (light) 0.35f else 0.26f),
        1.0f to hue.copy(alpha = 0.08f),
        center = center
    )
    drawCircle(
        brush = rimBrush,
        radius = r - rimWidth * 0.5f,
        center = center,
        style = Stroke(width = rimWidth)
    )

    // 6. Smooth layered specular crescents rotating gently with ambient light angle
    rotate(degrees = glintAngle, pivot = center) {
        val topInset = r * 0.088f
        val topDiameter = (r - topInset) * 2f
        val topLeft = center - Offset(r - topInset, r - topInset)
        val topSize = Size(topDiameter, topDiameter)
        val baseStroke = (r * 0.048f).coerceIn(1.2.dp.toPx(), 6.dp.toPx())
        // Multi-pass soft falloff eliminates hard double-ring edges on large spheres.
        val layers = listOf(
            Triple(2.4f, if (light) 0.14f else 0.075f, 196f to 76f),
            Triple(1.55f, if (light) 0.24f else 0.135f, 200f to 68f),
            Triple(0.92f, if (light) 0.42f else 0.28f, 204f to 58f),
            Triple(0.46f, if (light) 0.72f else 0.56f, 208f to 46f)
        )
        layers.forEach { (widthFactor, alphaScale, arcAngles) ->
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

        // Subtle opposing bottom-right internal refraction arc with soft falloff
        val bottomInset = r * 0.078f
        val bottomDiameter = (r - bottomInset) * 2f
        val bottomLeft = center - Offset(r - bottomInset, r - bottomInset)
        val bottomSize = Size(bottomDiameter, bottomDiameter)
        val bottomStroke = (r * 0.030f).coerceIn(0.9.dp.toPx(), 3.2.dp.toPx())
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
