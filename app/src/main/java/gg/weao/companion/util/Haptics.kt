package gg.weao.companion.util

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/** Short, distinct vibration patterns for the swipe deck. */
object Haptics {

    fun favorite(context: Context) {
        vibrate(context, longArrayOf(0, 16, 36, 26), intArrayOf(0, 170, 0, 255))
    }

    fun skip(context: Context) {
        vibrate(context, longArrayOf(0, 12, 28, 16), intArrayOf(0, 120, 0, 190))
    }

    fun threshold(context: Context) {
        vibrate(context, longArrayOf(0, 10), intArrayOf(0, 100))
    }

    fun undo(context: Context) {
        vibrate(context, longArrayOf(0, 12), intArrayOf(0, 120))
    }

    private fun vibrate(context: Context, pattern: LongArray, amplitudes: IntArray?) {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        } ?: return
        if (!vibrator.hasVibrator()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val effect = if (amplitudes != null && vibrator.hasAmplitudeControl()) {
                VibrationEffect.createWaveform(pattern, amplitudes, -1)
            } else {
                VibrationEffect.createWaveform(pattern, -1)
            }
            vibrator.vibrate(effect)
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(pattern, -1)
        }
    }
}
