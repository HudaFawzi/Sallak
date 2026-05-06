package com.sallak.app.data.network.config

internal object NetworkConfig {
    const val BASE_URL = "https://sallakapis.com/"
    const val UPLOAD_PATH = "api/files/upload/direct/batch"
    const val CONNECT_TIMEOUT_MS = 30_000L
    const val REQUEST_TIMEOUT_MS = 30_000L
    const val SOCKET_TIMEOUT_MS = 30_000L
    const val UPLOAD_REQUEST_TIMEOUT_MS = 300_000L
    const val UPLOAD_SOCKET_TIMEOUT_MS = 300_000L
}
