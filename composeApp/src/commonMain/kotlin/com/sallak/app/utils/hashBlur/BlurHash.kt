package com.sallak.app.utils.hashBlur

import androidx.compose.ui.graphics.ImageBitmap

internal const val DEFAULT_PUNCH = 1f

expect object BlurHash {

    fun clearCache()

    fun averageColor(
        blurHash: String,
        punch: Float = DEFAULT_PUNCH
    ): Int?

    fun decodeToImageBitmap(
        blurHash: String,
        width: Int,
        height: Int,
        punch: Float = DEFAULT_PUNCH
    ): ImageBitmap?
}