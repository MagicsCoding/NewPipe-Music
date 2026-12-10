package org.schabi.newpipe.music.ui.theme

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import coil3.imageLoader
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.request.allowHardware
import coil3.toBitmap
import kotlin.math.abs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Immutable
data class DynamicPalette(
    val primary: Color = AccentRose,
    val secondary: Color = AccentViolet,
    val deepBg: Color = ObsidianBg
)

object DynamicPaletteExtractor {
    private const val MAX_CACHE_SIZE = 48
    private val cache = object : LinkedHashMap<String, DynamicPalette>(MAX_CACHE_SIZE, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, DynamicPalette>?): Boolean = size > MAX_CACHE_SIZE
    }

    suspend fun extract(
        context: Context,
        imageUrl: String?,
        fallbackSeed: String?
    ): DynamicPalette {
        if (imageUrl.isNullOrBlank()) {
            return fallbackPaletteFor(fallbackSeed)
        }
        synchronized(cache) {
            cache[imageUrl]?.let { return it }
        }

        val extracted = withContext(Dispatchers.Default) {
            runCatching {
                val request = ImageRequest.Builder(context)
                    .data(imageUrl)
                    .size(32)
                    .allowHardware(false)
                    .build()
                val result = context.imageLoader.execute(request)
                if (result is SuccessResult) {
                    val bitmap = result.image.toBitmap()
                    extractFromBitmap(bitmap)
                } else {
                    null
                }
            }.getOrNull()
        } ?: fallbackPaletteFor(fallbackSeed)

        synchronized(cache) {
            cache[imageUrl] = extracted
        }
        return extracted
    }

    fun fallbackPaletteFor(seed: String?): DynamicPalette {
        val primary = ambientAccentFor(seed)
        val hsv = FloatArray(3)
        android.graphics.Color.colorToHSV(primary.toArgbInt(), hsv)
        val secondaryHue = (hsv[0] + 42f) % 360f
        val secondary = hsvColor(secondaryHue, 0.72f, 0.88f)
        val deepBg = hsvColor(hsv[0], 0.36f, 0.08f)
        return DynamicPalette(primary = primary, secondary = secondary, deepBg = deepBg)
    }

    private fun extractFromBitmap(bitmap: Bitmap): DynamicPalette? {
        val width = bitmap.width
        val height = bitmap.height
        if (width <= 0 || height <= 0) return null

        val bucketWeight = FloatArray(12)
        val bucketHueSum = FloatArray(12)
        val bucketSatSum = FloatArray(12)
        val bucketValSum = FloatArray(12)
        val bucketCount = IntArray(12)
        val hsv = FloatArray(3)

        for (y in 0 until height) {
            for (x in 0 until width) {
                val pixel = bitmap.getPixel(x, y)
                val alpha = android.graphics.Color.alpha(pixel)
                if (alpha < 180) continue
                android.graphics.Color.colorToHSV(pixel, hsv)
                val sat = hsv[1]
                val value = hsv[2]
                if (value < 0.12f || value > 0.98f && sat < 0.08f) continue

                val bucket = ((hsv[0] / 30f).toInt()).coerceIn(0, 11)
                val vibrancy = (sat * 1.4f + 0.15f) * (1f - abs(value - 0.62f))
                bucketWeight[bucket] += vibrancy
                bucketHueSum[bucket] += hsv[0]
                bucketSatSum[bucket] += sat
                bucketValSum[bucket] += value
                bucketCount[bucket]++
            }
        }

        val bestBucket = bucketWeight.indices.maxByOrNull { bucketWeight[it] } ?: return null
        if (bucketCount[bestBucket] == 0) return null

        val primaryHue = bucketHueSum[bestBucket] / bucketCount[bestBucket]
        val avgSat = bucketSatSum[bestBucket] / bucketCount[bestBucket]
        val primarySat = avgSat.coerceIn(0.62f, 0.90f)
        val primaryVal = (bucketValSum[bestBucket] / bucketCount[bestBucket]).coerceIn(0.76f, 0.96f)
        val primary = hsvColor(primaryHue, primarySat, primaryVal)

        val secondaryBucket = bucketWeight.indices
            .filter { bucketCount[it] > 0 && circularBucketDistance(it, bestBucket) >= 2 }
            .maxByOrNull { bucketWeight[it] }

        val secondary = if (secondaryBucket != null && bucketWeight[secondaryBucket] > 0f) {
            val secHue = bucketHueSum[secondaryBucket] / bucketCount[secondaryBucket]
            val secSat = (bucketSatSum[secondaryBucket] / bucketCount[secondaryBucket]).coerceIn(0.58f, 0.88f)
            hsvColor(secHue, secSat, 0.88f)
        } else {
            hsvColor((primaryHue + 48f) % 360f, 0.72f, 0.86f)
        }

        val deepBg = hsvColor(primaryHue, (avgSat * 0.55f).coerceIn(0.24f, 0.44f), 0.085f)
        return DynamicPalette(primary = primary, secondary = secondary, deepBg = deepBg)
    }

    private fun circularBucketDistance(a: Int, b: Int): Int {
        val diff = abs(a - b)
        return minOf(diff, 12 - diff)
    }

    private fun hsvColor(hue: Float, sat: Float, value: Float): Color = Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, sat, value)))

    private fun Color.toArgbInt(): Int = android.graphics.Color.argb(
        (alpha * 255f).toInt(),
        (red * 255f).toInt(),
        (green * 255f).toInt(),
        (blue * 255f).toInt()
    )
}
