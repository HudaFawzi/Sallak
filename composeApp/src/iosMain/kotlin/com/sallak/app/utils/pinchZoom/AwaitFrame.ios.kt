package com.sallak.app.utils.pinchZoom

import kotlinx.coroutines.delay

actual suspend fun awaitNextFrame() {
    delay(16L) // approx 60 FPS
}