package com.sallak.app.utils.hashBlur

import androidx.compose.ui.graphics.ImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

suspend fun isBlurHashLight(
    blurHash: String?,
    threshold: Double = 128.0
): Boolean {

    if (blurHash.isNullOrEmpty()) return false

    return withContext(Dispatchers.Default) {

        val bitmap = try {
            BlurHash.decodeToImageBitmap(blurHash, 32, 32)
        } catch (_: Exception) {
            null
        }

        bitmap?.isLight(threshold) == true
    }
}

fun ImageBitmap.isLight(threshold: Double = 128.0): Boolean {

    val pixels = IntArray(width * height)
    readPixels(pixels)

    var totalLuminance = 0.0

    for (pixel in pixels) {
        val r = (pixel shr 16) and 0xFF
        val g = (pixel shr 8) and 0xFF
        val b = pixel and 0xFF

        val luminance = 0.299 * r + 0.587 * g + 0.114 * b
        totalLuminance += luminance
    }

    val avgLuminance = totalLuminance / pixels.size
    return avgLuminance > threshold
}