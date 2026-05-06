package com.sallak.app.utils.hashBlur

/** Counterpart of [PixelReader]. */
internal interface PixelWriter<T : Any> {
    fun write(x: Int, y: Int, width: Int, red: Int, green: Int, blue: Int)

    fun get(): T
}