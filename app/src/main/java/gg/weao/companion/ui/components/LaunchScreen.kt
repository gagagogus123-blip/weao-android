package gg.weao.companion.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import gg.weao.companion.BuildConfig
import gg.weao.companion.R
import gg.weao.companion.ui.theme.LocalReduceMotion
import gg.weao.companion.ui.theme.motionAwareFloat
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun LaunchScreen(
    onSkip: () -> Unit,
    modifier: Modifier = Modifier,
    preview: Boolean = false
) {
    val light = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val appDark = MaterialTheme.colorScheme.background.luminance() <= 0.5f
    val view = LocalView.current
    val accent = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val background = if (light) Color(0xFFF6FAF6) else Color(0xFF070B09)
    val backgroundTop = if (light) Color(0xFFEAF4EC) else Color(0xFF101A15)
    val titleColor = if (light) Color(0xFF101711) else Color(0xFFF4F8F5)
    val subtleColor = if (light) Color(0xFF5B665D) else Color.White.copy(alpha = 0.62f)
    val discColor = if (light) Color(0xFFF7FBF8) else Color(0xFF101714)
    val discBorder = if (light) Color.Black.copy(alpha = 0.07f) else Color.White.copy(alpha = 0.10f)

    DisposableEffect(light, appDark) {
        val controller = view.context.findActivity()?.window?.let { window ->
            WindowCompat.getInsetsController(window, view)
        }
        controller?.isAppearanceLightStatusBars = light
        controller?.isAppearanceLightNavigationBars = light
        onDispose {
            controller?.isAppearanceLightStatusBars = !appDark
            controller?.isAppearanceLightNavigationBars = !appDark
        }
    }

    val reduceMotion = LocalReduceMotion.current
    val transition = rememberInfiniteTransition(label = "launch")
    val rotation by transition.motionAwareFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(animation = tween(12000, easing = LinearEasing)),
        label = "launchRotation"
    )
    val glow by transition.motionAwareFloat(
        initialValue = 0.35f,
        targetValue = 0.75f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "launchGlow"
    )
    val sparkle by transition.motionAwareFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "launchSparkle"
    )
    val barShift by transition.motionAwareFloat(
        initialValue = 0.35f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(animation = tween(1600, easing = LinearEasing)),
        label = "launchBar"
    )

    val statuses = listOf(
        stringResource(R.string.launch_status_connecting),
        stringResource(R.string.launch_status_exploits),
        stringResource(R.string.launch_status_versions),
        stringResource(R.string.launch_status_ready)
    )
    var statusIndex by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(950)
            statusIndex = (statusIndex + 1) % statuses.size
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(colors = listOf(backgroundTop, background)))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onSkip
            )
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val center = Offset(size.width * 0.5f, size.height * 0.42f)
            val radius = size.width * 0.95f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accent.copy(alpha = (if (light) 0.10f else 0.16f) * glow),
                        secondary.copy(alpha = (if (light) 0.04f else 0.07f) * glow),
                        Color.Transparent
                    ),
                    center = center,
                    radius = radius
                ),
                radius = radius,
                center = center
            )

            // Soft stars / dust for depth.
            val dots = listOf(
                Offset(size.width * 0.18f, size.height * 0.18f),
                Offset(size.width * 0.82f, size.height * 0.24f),
                Offset(size.width * 0.14f, size.height * 0.66f),
                Offset(size.width * 0.86f, size.height * 0.72f),
                Offset(size.width * 0.72f, size.height * 0.14f)
            )
            dots.forEachIndexed { i, p ->
                val a = if (light) 0.10f else 0.16f
                drawCircle(
                    color = accent.copy(alpha = a * (0.55f + ((i % 2) * 0.25f) + sparkle * 0.2f)),
                    radius = (2.2f + (i % 3) * 0.8f).dp.toPx(),
                    center = p
                )
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(bottom = 56.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.size(220.dp),
                contentAlignment = Alignment.Center
            ) {
                // Outer soft halo
                Box(
                    modifier = Modifier
                        .size(210.dp)
                        .background(
                            Brush.radialGradient(
                                listOf(accent.copy(alpha = 0.10f * glow), Color.Transparent)
                            ),
                            CircleShape
                        )
                )

                // Orbit ring
                Canvas(
                    modifier = Modifier
                        .size(200.dp)
                        .rotate(rotation)
                ) {
                    val stroke = 1.8.dp.toPx()
                    val inset = stroke / 2f
                    drawArc(
                        color = accent.copy(alpha = 0.18f),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = stroke),
                        topLeft = Offset(inset, inset),
                        size = Size(size.width - stroke, size.height - stroke)
                    )
                    drawArc(
                        color = accent.copy(alpha = 0.85f),
                        startAngle = -90f,
                        sweepAngle = 88f,
                        useCenter = false,
                        style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round),
                        topLeft = Offset(inset, inset),
                        size = Size(size.width - stroke, size.height - stroke)
                    )
                    val endAngle = Math.toRadians((-90f + 88f).toDouble())
                    val orbitRadius = (size.minDimension - stroke) / 2f
                    val dot = Offset(
                        x = size.width / 2f + cos(endAngle).toFloat() * orbitRadius,
                        y = size.height / 2f + sin(endAngle).toFloat() * orbitRadius
                    )
                    drawCircle(color = accent.copy(alpha = 0.20f), radius = 7.dp.toPx(), center = dot)
                    drawCircle(color = accent, radius = 2.6.dp.toPx(), center = dot)
                }

                // Logo disc
                Box(
                    modifier = Modifier
                        .size(126.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    discColor,
                                    if (light) Color(0xFFEEF5F0) else Color(0xFF0D1411)
                                )
                            )
                        )
                        .border(1.dp, discBorder, CircleShape)
                        .padding(14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.weao_logo),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Spacer(Modifier.height(28.dp))

            Text(
                text = "WEAO",
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 8.sp,
                color = titleColor
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "COMPANION",
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 5.sp,
                color = subtleColor
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "WHATEXPSARE.ONLINE",
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 2.8.sp,
                color = accent.copy(alpha = 0.9f)
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.launch_tagline),
                style = MaterialTheme.typography.bodySmall,
                color = subtleColor,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 40.dp)
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 40.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Minimal progress bar
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.52f)
                    .height(3.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(titleColor.copy(alpha = 0.08f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.34f)
                        .height(3.dp)
                        .align(Alignment.CenterStart)
                        .graphicsLayer {
                            translationX = size.width * 1.2f * barShift
                        }
                        .clip(RoundedCornerShape(99.dp))
                        .background(Brush.horizontalGradient(listOf(Color.Transparent, accent, Color.Transparent)))
                )
            }

            Spacer(Modifier.height(14.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.35f + 0.55f * sparkle))
                )
                Spacer(Modifier.width(8.dp))
                AnimatedContent(
                    targetState = statusIndex,
                    transitionSpec = {
                        if (reduceMotion) {
                            EnterTransition.None togetherWith ExitTransition.None
                        } else {
                            fadeIn(tween(220)) togetherWith fadeOut(tween(160))
                        }
                    },
                    label = "launchStatus"
                ) { index ->
                    Text(
                        text = statuses[index],
                        style = MaterialTheme.typography.labelMedium,
                        color = subtleColor
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = "v" + BuildConfig.VERSION_NAME,
                style = MaterialTheme.typography.labelSmall,
                color = titleColor.copy(alpha = 0.28f)
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(if (preview) R.string.launch_close else R.string.launch_skip),
                style = MaterialTheme.typography.labelSmall,
                color = subtleColor.copy(alpha = 0.55f)
            )
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
