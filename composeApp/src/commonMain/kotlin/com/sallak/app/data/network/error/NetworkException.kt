package com.sallak.app.data.network.error

sealed class NetworkException(message: String, cause: Throwable? = null) : Exception(message, cause) {

    data class HttpException(
        val statusCode: Int,
        override val message: String,
    ) : NetworkException(message)

    data class SerializationException(
        override val message: String,
        override val cause: Throwable? = null,
    ) : NetworkException(message, cause)

    data class TimeoutException(
        override val message: String = "Request timed out",
        override val cause: Throwable? = null,
    ) : NetworkException(message, cause)

    data class NoInternetException(
        override val message: String = "No internet connection",
        override val cause: Throwable? = null,
    ) : NetworkException(message, cause)

    data class UnknownException(
        override val message: String = "An unknown error occurred",
        override val cause: Throwable? = null,
    ) : NetworkException(message, cause)

    /**
     * The HTTP request succeeded (2xx) but the server envelope contained
     * `"success": false`. Carries the API-defined [errorCode] and human-readable [message].
     */
    data class ApiException(
        val errorCode: Int,
        override val message: String,
    ) : NetworkException(message)
}
