package com.sallak.app.data.network.logging

import io.ktor.client.plugins.logging.Logger

/**
 * Platform-specific HTTP logger.
 *
 * Android → android.util.Log.d with tag "SallakNetwork"
 * iOS     → NSLog (visible in Xcode console and device console)
 */
internal expect object SallakHttpLogger : Logger {
    override fun log(message: String)
}
