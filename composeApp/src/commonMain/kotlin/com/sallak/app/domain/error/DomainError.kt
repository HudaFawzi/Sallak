package com.sallak.app.domain.error

sealed class DomainError(override val message: String) : Exception(message) {

    /** HTTP 4xx or 5xx errors with a human-readable message. */
    data class NetworkError(override val message: String) : DomainError(message)

    /** 401 / 403 — wrong credentials or account locked. */
    data class AuthError(override val message: String) : DomainError(message)

    /** Request timeout or no internet. */
    data class ConnectionError(override val message: String = "Check your internet connection and try again") : DomainError(message)

    /**
     * The server returned `"success": false` inside the response envelope.
     * [errorCode] is the API-defined code; [message] is the server's human-readable text
     * and is safe to display directly in the UI.
     */
    data class ApiError(
        val errorCode: Int,
        override val message: String,
    ) : DomainError(message)

    /** Unexpected / unclassified. */
    data class Unknown(override val message: String = "Something went wrong. Please try again.") : DomainError(message)
}
