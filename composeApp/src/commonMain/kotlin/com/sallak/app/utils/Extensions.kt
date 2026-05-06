package com.sallak.app.utils

import kotlin.math.roundToInt

fun Long.toReadableSize(): String = when {
    this >= 1024 * 1024 * 1024 -> "${(this / (1024.0 * 1024.0 * 1024.0) * 100).roundToInt() / 100.0} GB"
    this >= 1024 * 1024        -> "${(this / (1024.0 * 1024.0) * 100).roundToInt() / 100.0} MB"
    this >= 1024               -> "${(this / 1024.0 * 100).roundToInt() / 100.0} KB"
    else                       -> "$this B"
}