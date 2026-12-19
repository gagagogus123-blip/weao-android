package gg.weao.companion.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import gg.weao.companion.ui.theme.isLightTheme
import gg.weao.companion.ui.theme.motionAwareFloat

/** The outer rim stays crisp while the fill lets the wallpaper show through. */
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
    val edge = if (light) Color(0xFF85A6D8) else Color(0xFF9DC8FF)
    val opacity = when {
        solid -> 0.96f
        light -> 0.75f
        else -> 0.69f
    }
    val shadow = Color(0xFF0A2152).copy(alpha = if (light) 0.20f else 0.40f)
    val raised = if (elevation > 0.dp) shadow(elevation, shape, false, shadow, shadow) else this
    return raised.clip(shape)
        .background(base.copy(alpha = opacity))
        .background(tint)
        .background(Brush.linearGradient(listOf(
            white.copy(alpha = if (light) 0.40f else 0.092f),
            white.copy(alpha = 0.012f),
            edge.copy(alpha = if (light) 0.045f else 0.065f)
        )))
        .border(0.9.dp, Brush.linearGradient(listOf(
            white.copy(alpha = if (light) 0.94f else 0.31f),
            edge.copy(alpha = 0.13f),
            edge.copy(alpha = 0.06f),
            white.copy(alpha = if (light) 0.85f else 0.17f)
        )), shape)
}

@Composable
fun AmbientBackground(modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val light = isLightTheme()
    val black = colors.background == Color.Black
    val accent = colors.primary
    val blue = if (light) Color(0xFF719EFF) else Color(0xFF2868E6)
    val violet = if (light) Color(0xFFA38BFF) else Color(0xFF784AE0)
    val ice = Color(0xFF32D8EE)
    val transition = rememberInfiniteTransition(label = "wallpaper")
    val phase by transition.motionAwareFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(16000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "floatingGlass"
    )
    Canvas(modifier.fillMaxSize().background(colors.background)) {
        if (black) return@Canvas
        val w = size.width
        val h = size.height
        val d = phase * 0.043f
        fun wash(x: Float, y: Float, radius: Float, color: Color, strength: Float) {
            val center = Offset(w * x, h * y)
            drawCircle(Brush.radialGradient(listOf(color.copy(alpha = strength),
                color.copy(alpha = 0f)), center, radius * w), radius * w, center)
        }
        wash(0.92f, 0.04f, 0.93f, blue, if (light) 0.54f else 0.62f)
        wash(0.07f, 0.19f, 0.68f, lerp(accent, ice, 0.52f), if (light) 0.24f else 0.20f)
        wash(1.09f, 0.36f, 0.7f, violet, if (light) 0.31f else 0.41f)
        wash(0.0f, 0.79f, 0.81f, blue, if (light) 0.31f else 0.40f)
        wash(0.85f, 1.05f, 0.9f, lerp(violet, accent, 0.32f), 0.32f)
        lens(Offset(w * (0.90f - d), h * 0.066f + d * w), w * 0.335f, blue, ice, light)
        lens(Offset(w * (0.53f + d), h * 0.044f), w * 0.071f, violet, ice, light)
        lens(Offset(w * 1.03f, h * 0.392f - d * w), w * 0.23f, violet, blue, light)
        lens(Offset(w * (-0.12f + d), h * 0.76f), w * 0.43f, blue, violet, light)
        lens(Offset(w * 0.83f, h * 0.94f + d * w), w * 0.17f, violet, ice, light)
    }
}

internal fun DrawScope.lens(center: Offset, r: Float, hue: Color, gleam: Color, light: Boolean) {
    val pearl = Color.White
    val shade = if (light) hue else Color(0xFF071336)
    drawCircle(Brush.radialGradient(
        0f to hue.copy(alpha = 0.06f), 0.68f to shade.copy(alpha = 0.12f),
        0.88f to hue.copy(alpha = 0.34f), 0.966f to gleam.copy(alpha = 0.24f),
        1f to pearl.copy(alpha = 0.10f), center = center, radius = r
    ), r, center)
    val spot = center - Offset(0.39f, 0.70f) * r
    drawCircle(Brush.radialGradient(listOf(pearl.copy(alpha = 0.40f),
        pearl.copy(alpha = 0f)), spot, r * 0.58f), r, center)
    val rim = Brush.sweepGradient(listOf(
        hue.copy(alpha = 0.02f), gleam.copy(alpha = 0.84f), pearl.copy(alpha = 0.03f),
        hue.copy(alpha = 0.23f), pearl.copy(alpha = 0.83f), hue.copy(alpha = 0.05f),
        hue.copy(alpha = 0.02f)
    ), center)
    drawCircle(rim, r, center, style = Stroke(1.dp.toPx()))
    val glint = center - Offset(0.53f, 0.68f) * r
    drawCircle(Brush.radialGradient(listOf(pearl.copy(alpha = 0.34f), pearl.copy(alpha = 0f)),
        glint, 0.15f * r), 0.15f * r, glint)
    val inner = r * 0.94f
    drawArc(rim, 200f, 77f, false, center - Offset(inner, inner),
        Size(inner * 2, inner * 2), style = Stroke(r * 0.025f, cap = StrokeCap.Round))
}
