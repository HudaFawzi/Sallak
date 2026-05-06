package com.sallak.app.utils.pinchZoom

import androidx.compose.runtime.withFrameNanos

actual suspend fun awaitNextFrame() {
    withFrameNanos { /* just wait for next frame */ }
}