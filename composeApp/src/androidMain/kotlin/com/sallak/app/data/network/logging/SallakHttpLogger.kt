package com.sallak.app.data.network.logging

import android.util.Log
import io.ktor.client.plugins.logging.Logger

private const val TAG = "SallakNetwork"

internal actual object SallakHttpLogger : Logger {
    actual override fun log(message: String) {
        Log.d(TAG, message)
    }
}
