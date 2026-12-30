package com.example.util

import android.graphics.Bitmap
import android.graphics.Color
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class PhotoAnalysisSummary(
    val width: Int,
    val height: Int,
    val orientation: String,
    val brightnessLabel: String,
    val dominantTone: String
) {
    fun toDisplayLine(): String =
        "${width}×${height} • $orientation • $brightnessLabel • $dominantTone"
}

object PhotoInspector {
    suspend fun inspect(bitmap: Bitmap): PhotoAnalysisSummary = withContext(Dispatchers.Default) {
        val w = bitmap.width.coerceAtLeast(1)
        val h = bitmap.height.coerceAtLeast(1)
        val orientation = when {
            w > h * 1.15f -> "Landscape"
            h > w * 1.15f -> "Portrait"
            else -> "Square"
        }

        // Sample an evenly spaced lightweight grid (max ~100 pixels) so it takes < 2ms
        var rSum = 0L
        var gSum = 0L
        var bSum = 0L
        var count = 0L
        val stepX = (w / 10).coerceAtLeast(1)
        val stepY = (h / 10).coerceAtLeast(1)

        var y = 0
        while (y < h) {
            var x = 0
            while (x < w) {
                val px = bitmap.getPixel(x, y)
                rSum += Color.red(px)
                gSum += Color.green(px)
                bSum += Color.blue(px)
                count++
                x += stepX
            }
            y += stepY
        }

        val rAvg = if (count > 0) (rSum / count).toInt() else 128
        val gAvg = if (count > 0) (gSum / count).toInt() else 128
        val bAvg = if (count > 0) (bSum / count).toInt() else 128
        val lum = (0.299 * rAvg + 0.587 * gAvg + 0.114 * bAvg).toInt()

        val brightness = when {
            lum >= 180 -> "Bright / روشن"
            lum >= 100 -> "Balanced / معتدل"
            else -> "Dark / مدھم"
        }
        val tone = when {
            gAvg > rAvg + 18 && gAvg > bAvg + 18 -> "Green Tone (Plants/Nature)"
            rAvg > bAvg + 25 -> "Warm Tone"
            bAvg > rAvg + 25 -> "Cool / Sky Tone"
            else -> "Neutral Tone"
        }

        PhotoAnalysisSummary(
            width = w,
            height = h,
            orientation = orientation,
            brightnessLabel = brightness,
            dominantTone = tone
        )
    }
}
