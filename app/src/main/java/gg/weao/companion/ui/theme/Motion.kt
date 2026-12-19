package gg.weao.companion.ui.theme

import androidx.compose.animation.core.InfiniteRepeatableSpec
import androidx.compose.animation.core.InfiniteTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember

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
