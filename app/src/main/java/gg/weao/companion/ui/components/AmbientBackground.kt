package gg.weao.companion.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import gg.weao.companion.ui.theme.motionAwareFloat

/**
 * Quiet branded backdrop for the whole app: a soft vertical wash, two slow
 * aurora glows and a barely visible dot grid. It stays behind cards and never
 * competes with content.
 */
@Composable
fun AmbientBackground(modifier: Modifier = Modifier) {
    val light = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val accent = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val top = if (light) Color(0xFFEDF8F1) else Color(0xFF07120D)
    val bottom = MaterialTheme.colorScheme.background
    val dot = MaterialTheme.colorScheme.onBackground.copy(
        alpha = if (light) 0.032f else 0.045f
    )

    val transition = rememberInfiniteTransition(label = "ambientBackground")
    val drift by transition.motionAwareFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(19000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ambientDrift"
    )
    val breathe by transition.motionAwareFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(7000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ambientBreathe"
    )

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(top, bottom)))
    ) {
        val glowRadius = size.width * 0.8f
        val topCenter = Offset(
            x = size.width * (0.82f + 0.08f * drift),
            y = size.height * 0.12f
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    accent.copy(alpha = 0.10f * breathe),
                    Color.Transparent
                ),
                center = topCenter,
                radius = glowRadius
            ),
            radius = glowRadius,
            center = topCenter
        )

        val bottomRadius = size.width * 0.7f
        val bottomCenter = Offset(
            x = size.width * (0.14f + 0.1f * (1f - drift)),
            y = size.height * 0.82f
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    secondary.copy(alpha = 0.065f * breathe),
                    Color.Transparent
                ),
                center = bottomCenter,
                radius = bottomRadius
            ),
            radius = bottomRadius,
            center = bottomCenter
        )

        // A very soft diagonal sheen adds depth without visible shapes.
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.Transparent,
                    Color.White.copy(alpha = if (light) 0.035f else 0.018f),
                    Color.Transparent
                ),
                start = Offset(0f, size.height * 0.2f),
                end = Offset(size.width, size.height * 0.8f)
            )
        )

        val step = 32.dp.toPx()
        var x = step / 2f
        while (x < size.width) {
            var y = step / 2f
            while (y < size.height) {
                drawCircle(
                    color = dot,
                    radius = 1f,
                    center = Offset(x, y)
                )
                y += step
            }
            x += step
        }
    }
}
