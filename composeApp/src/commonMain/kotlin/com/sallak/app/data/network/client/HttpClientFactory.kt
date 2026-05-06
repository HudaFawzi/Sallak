package com.sallak.app.data.network.client

import com.sallak.app.data.local.preferences.AppPreferencesDataSource
import com.sallak.app.data.network.config.NetworkConfig
import com.sallak.app.data.network.dto.auth.RefreshRequestDto
import com.sallak.app.data.network.logging.SallakHttpLogger
import com.sallak.app.data.network.service.auth.AuthApiService
import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import io.ktor.client.plugins.auth.*
import io.ktor.client.plugins.auth.providers.*

internal fun createHttpClient(
    preferences: AppPreferencesDataSource,
    authApi: AuthApiService
): HttpClient = HttpClient {

    install(ContentNegotiation) {
        json(
            Json {
                ignoreUnknownKeys = true
                isLenient = true
                encodeDefaults = true
                explicitNulls = false
            }
        )
    }

    install(Logging) {
        logger = SallakHttpLogger
        level = LogLevel.ALL
    }

    install(HttpTimeout) {
        connectTimeoutMillis = NetworkConfig.CONNECT_TIMEOUT_MS
        requestTimeoutMillis = NetworkConfig.REQUEST_TIMEOUT_MS
        socketTimeoutMillis = NetworkConfig.SOCKET_TIMEOUT_MS
    }

    // ✅ IMPORTANT: Auth plugin
    install(Auth) {
        bearer {

            // ✅ Attach token to every request
            loadTokens {
                val accessToken = preferences.getAccessTokenSync()
                val refreshToken = preferences.getRefreshTokenSync()

                if (accessToken != null && refreshToken != null) {
                    BearerTokens(accessToken, refreshToken)
                } else null
            }

            // ✅ Refresh token when 401 happens
            refreshTokens {
                val refreshToken = preferences.getRefreshTokenSync()
                    ?: return@refreshTokens null

                try {
                    val response = authApi.refresh(
                        RefreshRequestDto(refreshToken)
                    )

                    val newAccessToken = response.accessToken
                    preferences.saveTokens(newAccessToken, refreshToken)

                    BearerTokens(newAccessToken, refreshToken)
                } catch (_: Exception) {
                    preferences.clearTokens()
                    null
                }
            }
        }
    }

    defaultRequest {
        url(NetworkConfig.BASE_URL)
    }
}