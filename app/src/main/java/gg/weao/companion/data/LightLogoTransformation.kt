package gg.weao.companion.data

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import coil.size.Size
import coil.transform.Transformation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Many WEAO exploit logos are white line-art on a transparent background. On the light theme
 * they disappear on the pale logo tile. This transformation turns near-white opaque pixels
 * into black, but only for logos whose artwork occupies a transparent canvas. Logos with a
 * solid dark tile (Potassium, Wave, etc.) are left untouched so their white symbol stays white.
 */
object LightLogoTransformation : Transformation {

    override val cacheKey: String = "light-logo-dark-glyph-v2"

    override suspend fun transform(input: Bitmap, size: Size): Bitmap = withContext(Dispatchers.Default) {
        val width = input.width
        val height = input.height
        if (width <= 0 || height <= 0) return@withContext input

        val pixels = IntArray(width * height)
        input.getPixels(pixels, 0, width, 0, 0, width, height)

        var transparent = 0
        var opaque = 0
        var dark = 0
        var nearWhite = 0
        var colored = 0
        for (pixel in pixels) {
            val alpha = AndroidColor.alpha(pixel)
            if (alpha < 24) {
                transparent++
                continue
            }
            opaque++
            val red = AndroidColor.red(pixel)
            val green = AndroidColor.green(pixel)
            val blue = AndroidColor.blue(pixel)
            val luminance = 0.2126f * red + 0.7152f * green + 0.0722f * blue
            if (luminance < 60f) dark++
            if (luminance > 200f) nearWhite++
            val max = maxOf(red, green, blue).toFloat()
            val min = minOf(red, green, blue).toFloat()
            val saturation = if (max <= 0f) 0f else (max - min) / max
            if (saturation > 0.24f && max > 50f) colored++
        }

        if (opaque == 0) return@withContext input
        val total = pixels.size.toFloat()
        val transparentFraction = transparent / total
        val darkFraction = dark / total
        val coloredFraction = colored / opaque.toFloat()

        // Solid square/tile logos are already readable; don't turn their white symbol black.
        // Also leave colorful artwork alone so its highlights keep the original colors.
        if (transparentFraction < 0.08f ||
            darkFraction > 0.35f ||
            coloredFraction > 0.40f ||
            nearWhite == 0
        ) {
            return@withContext input
        }

        var changed = false
        for (index in pixels.indices) {
            val pixel = pixels[index]
            val alpha = AndroidColor.alpha(pixel)
            if (alpha < 24) continue
            if (luminance(pixel) > 200f) {
                pixels[index] = AndroidColor.argb(alpha, 0, 0, 0)
                changed = true
            }
        }
        if (!changed) return@withContext input

        val output = input.copy(Bitmap.Config.ARGB_8888, true) ?: return@withContext input
        output.setPixels(pixels, 0, width, 0, 0, width, height)
        output
    }

    private fun luminance(pixel: Int): Float {
        val red = AndroidColor.red(pixel)
        val green = AndroidColor.green(pixel)
        val blue = AndroidColor.blue(pixel)
        return 0.2126f * red + 0.7152f * green + 0.0722f * blue
    }
}
