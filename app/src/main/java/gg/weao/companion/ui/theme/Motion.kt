package gg.weao.companion.ui.theme

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.DurationBasedAnimationSpec
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.InfiniteRepeatableSpec
import androidx.compose.animation.core.InfiniteTransition
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer

/**
 * Shared iOS-inspired motion curves and springs tuned for Liquid Glass surfaces.
 */
object IosMotion {
    /** Deceleration curve modeled after iOS navigation pushes, sheets, and tab reveals. */
    val Decelerate: Easing = CubicBezierEasing(0.32f, 0.72f, 0f, 1f)

    /** Balanced ease-in-out curve for morphing tints and specular glows. */
    val Smooth: Easing = CubicBezierEasing(0.25f, 0.1f, 0.25f, 1f)

    /** Responsive, taut spring for sliding glass lenses and segmented indicators. */
    fun <T> snappySpring(visibilityThreshold: T? = null): SpringSpec<T> = spring(
        dampingRatio = 0.80f,
        stiffness = 560f,
        visibilityThreshold = visibilityThreshold
    )

    /** Silky, nearly critically damped spring for container reveals and layout motion. */
    fun <T> smoothSpring(visibilityThreshold: T? = null): SpringSpec<T> = spring(
        dampingRatio = 0.86f,
        stiffness = 380f,
        visibilityThreshold = visibilityThreshold
    )

    /** Playful liquid bounce for favorite stars, icon pops, bubbles, and FABs. */
    fun <T> bouncySpring(visibilityThreshold: T? = null): SpringSpec<T> = spring(
        dampingRatio = 0.66f,
        stiffness = 460f,
        visibilityThreshold = visibilityThreshold
    )

    /** Crisp tactile spring for press compression and release. */
    fun <T> pressSpring(visibilityThreshold: T? = null): SpringSpec<T> = spring(
        dampingRatio = 0.76f,
        stiffness = 620f,
        visibilityThreshold = visibilityThreshold
    )

    fun <T> tweenSpec(
        durationMillis: Int = 320,
        delayMillis: Int = 0,
        easing: Easing = Decelerate,
        reduceMotion: Boolean = false
    ): DurationBasedAnimationSpec<T> =
        if (reduceMotion) snap(delayMillis) else tween(durationMillis, delayMillis, easing)

    fun <T> motionSpec(
        spec: AnimationSpec<T>,
        reduceMotion: Boolean
    ): AnimationSpec<T> = if (reduceMotion) snap() else spec
}

/**
 * InfiniteTransition.animateFloat variant that settles at its initial value
 * when the user asks for a calmer interface. The transition stays in the
 * composition, so animations can resume without rebuilding the screen.
 */
@Composable
fun InfiniteTransition.motionAwareFloat(
    initialValue: Float,
    targetValue: Float,
    animationSpec: InfiniteRepeatableSpec<Float>,
    label: String
): State<Float> {
    if (LocalReduceMotion.current) {
        return remember(initialValue) { mutableFloatStateOf(initialValue) }
    }
    return animateFloat(initialValue, targetValue, animationSpec, label)
}

/**
 * Subtle iOS-style press compression that respects the Reduce Motion preference.
 */
fun Modifier.iosPressScale(
    interactionSource: InteractionSource,
    pressedScale: Float = 0.962f,
    label: String = "iosPressScale"
): Modifier = composed {
    val pressed by interactionSource.collectIsPressedAsState()
    val reduceMotion = LocalReduceMotion.current
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reduceMotion) pressedScale else 1f,
        animationSpec = if (reduceMotion) snap() else IosMotion.pressSpring(),
        label = label
    )
    graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}
