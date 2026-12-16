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
import androidx.compose.animation.core.animateFloat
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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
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
    modifier: Modifier = Modifier
) {
    val light = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val appDark = MaterialTheme.colorScheme.background.luminance() <= 0.5f
    val view = LocalView.current
    val accent = MaterialTheme.colorScheme.primary
    val background = if (light) Color(0xFFF4F8F3) else Color(0xFF080B09)
    val backgroundTop = if (light) Color(0xFFECF4EE) else Color(0xFF0E1713)
    val titleColor = if (light) Color(0xFF101711) else Color.White
    val subtleColor = if (light) Color(0xFF5B665D) else Color.White.copy(alpha = 0.58f)
    val discColor = if (light) Color(0xFF111814) else Color(0xFF101714)
    val discBorder = if (light) Color.Black.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.09f)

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
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing)
        ),
        label = "launchRotation"
    )
    val glow by transition.motionAwareFloat(
        initialValue = 0.32f,
        targetValue = 0.64f,
        animationSpec = infiniteRepeatable(
            animation = tween(2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "launchGlow"
    )
    val sparkle by transition.motionAwareFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "launchSparkle"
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
            .background(
                Brush.verticalGradient(
                    colors = listOf(backgroundTop, background)
                )
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onSkip
            )
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val center = Offset(size.width * 0.5f, size.height * 0.40f)
            val radius = size.width * 0.92f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accent.copy(alpha = (if (light) 0.07f else 0.11f) * glow),
                        Color.Transparent
                    ),
                    center = center,
                    radius = radius
                ),
                radius = radius,
                center = center
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(bottom = 54.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier.size(196.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(196.dp)
                            .border(
                                width = 1.dp,
                                color = accent.copy(alpha = 0.07f),
                                shape = CircleShape
                            )
                    )
                    Box(
                        modifier = Modifier
                            .size((142 + glow * 10).dp)
                            .background(
                                Brush.radialGradient(
                                    listOf(
                                        accent.copy(alpha = 0.12f * glow),
                                        Color.Transparent
                                    )
                                ),
                                CircleShape
                            )
                    )
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .rotate(rotation)
                    ) {
                        val stroke = 1.8.dp.toPx()
                        val inset = stroke / 2f
                        drawArc(
                            color = accent.copy(alpha = 0.55f),
                            startAngle = -90f,
                            sweepAngle = 74f,
                            useCenter = false,
                            style = Stroke(width = stroke, cap = StrokeCap.Round),
                            topLeft = Offset(inset, inset),
                            size = Size(size.width - stroke, size.height - stroke)
                        )
                        val endAngle = Math.toRadians((-90f + 74f).toDouble())
                        val orbitRadius = (size.minDimension - stroke) / 2f
                        val dot = Offset(
                            x = size.width / 2f + cos(endAngle).toFloat() * orbitRadius,
                            y = size.height / 2f + sin(endAngle).toFloat() * orbitRadius
                        )
                        drawCircle(
                            color = accent.copy(alpha = 0.18f),
                            radius = 6.dp.toPx(),
                            center = dot
                        )
                        drawCircle(
                            color = accent,
                            radius = 2.2.dp.toPx(),
                            center = dot
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(120.dp)
                            .clip(CircleShape)
                            .background(discColor)
                            .border(1.dp, discBorder, CircleShape)
                            .padding(12.dp)
                    ) {
                        Image(
                            painter = painterResource(R.drawable.weao_logo),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                Spacer(Modifier.height(30.dp))

                Text(
                    text = "WEAO",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 7.sp,
                    color = titleColor
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    text = "WHATEXPSARE.ONLINE",
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 3.2.sp,
                    color = accent
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.launch_tagline),
                    style = MaterialTheme.typography.bodySmall,
                    color = subtleColor,
                    textAlign = TextAlign.Center
                )
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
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
                Spacer(Modifier.height(9.dp))
                Text(
                    text = "v" + BuildConfig.VERSION_NAME,
                    style = MaterialTheme.typography.labelSmall,
                    color = titleColor.copy(alpha = 0.25f)
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.launch_skip),
                    style = MaterialTheme.typography.labelSmall,
                    color = subtleColor.copy(alpha = 0.5f)
                )
            }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
