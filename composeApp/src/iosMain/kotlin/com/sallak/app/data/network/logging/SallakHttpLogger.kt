package com.sallak.app.data.network.logging

import io.ktor.client.plugins.logging.Logger

internal actual object SallakHttpLogger : Logger {
    actual override fun log(message: String) {
        platform.Foundation.NSLog("[SallakNetwork] $message")
    }
}
