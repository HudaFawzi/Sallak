package com.sallak.app.data.network.dto

import com.sallak.app.data.network.error.NetworkException
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Universal API envelope returned by every endpoint:
 * ```json
 * {
 *   "success"    : true | false,
 *   "data"       : { ... } | [ ... ] | null,
 *   "error_code" : 404,
 *   "message"    : "Human-readable message"
 * }
 * ```
 * Use [unwrapOrThrow] to extract [data] or throw a typed [NetworkException.ApiException].
 */
@Serializable
internal data class ApiResponse<T>(
    @SerialName("success") val success: Boolean,
    @SerialName("data") val data: T? = null,
    @SerialName("error_code") val errorCode: Int? = null,
    @SerialName("message") val message: String? = null,
)

/**
 * Returns [ApiResponse.data] when the call succeeded, or throws
 * [NetworkException.ApiException] populated with the server's [errorCode] and [message].
 *
 * Use this for endpoints that are guaranteed to return non-null data on success.
 * For endpoints where `data` may legitimately be `null` on success, use [unwrapNullableOrThrow].
 *
 * ```kotlin
 * httpClient.post("...") { ... }.body<ApiResponse<MyDto>>().unwrapOrThrow()
 * ```
 */
internal fun <T> ApiResponse<T>.unwrapOrThrow(): T {
    if (!success) {
        throw NetworkException.ApiException(
            errorCode = errorCode ?: -1,
            message = message ?: "Unknown server error",
        )
    }
    return data ?: throw NetworkException.ApiException(
        errorCode = errorCode ?: -1,
        message = message ?: "Server returned success but no data",
    )
}

/**
 * Like [unwrapOrThrow], but allows `data` to be `null` when `success = true`.
 *
 * Use this for endpoints that may return `{ "success": true, "data": null }` as a valid response
 * (e.g. logout, delete, or any fire-and-forget operation).
 *
 * ```kotlin
 * httpClient.post("...") { ... }.body<ApiResponse<Unit>>().unwrapNullableOrThrow()
 * ```
 */
internal fun <T> ApiResponse<T>.unwrapNullableOrThrow(): T? {
    if (!success) {
        throw NetworkException.ApiException(
            errorCode = errorCode ?: -1,
            message = message ?: "Unknown server error",
        )
    }
    return data
}
