package com.sallak.app.data.network.error

import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ResponseException

/**
 * Maps any thrown exception to a typed [NetworkException].
 * [NetworkException.ApiException] (success=false envelope) passes through unchanged.
 */
internal fun Throwable.toNetworkException(): NetworkException = when (this) {
    is NetworkException -> this                        // already typed — pass through
    is ResponseException -> NetworkException.HttpException(
        statusCode = response.status.value,
        message = message ?: "HTTP ${response.status.value} error",
    )
    is HttpRequestTimeoutException -> NetworkException.TimeoutException(
        message = message ?: "Request timed out",
        cause = this,
    )
    else -> NetworkException.UnknownException(
        message = message ?: "An unknown error occurred",
        cause = this,
    )
}

/**
 * Wraps a suspending [block] in a [Result], converting any thrown exception into a
 * typed [NetworkException]. An [NetworkException.ApiException] thrown by [unwrapOrThrow]
 * is caught here and preserved as-is.
 *
 * Usage inside a repository:
 * ```kotlin
 * safeApiCall { apiService.login(request).toDomain() }
 * ```
 */
internal suspend fun <T> safeApiCall(block: suspend () -> T): Result<T> {
    return try {
        Result.success(block())
    } catch (e: Throwable) {
        Result.failure(e.toNetworkException())
    }
}
