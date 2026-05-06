package com.sallak.app.di

import com.sallak.app.data.local.preferences.AppPreferencesDataSource
import com.sallak.app.data.network.client.createHttpClient
import com.sallak.app.data.network.config.NetworkConfig
import com.sallak.app.data.network.logging.SallakHttpLogger
import com.sallak.app.data.network.service.auth.AuthApiService
import com.sallak.app.data.network.service.auth.AuthApiServiceImpl
import com.sallak.app.data.network.service.home.HomeApiService
import com.sallak.app.data.network.service.home.HomeApiServiceImpl
import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.core.qualifier.named
import org.koin.dsl.module

val networkModule = module {

    // ✅ 1. Base client (NO Auth plugin)
    single(named("baseClient")) {
        HttpClient {
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                    isLenient = true
                    encodeDefaults = true
                    explicitNulls = false
                })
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

            defaultRequest {
                url(NetworkConfig.BASE_URL)
            }
        }
    }

    // ✅ 2. Auth API uses BASE client
    single<AuthApiService> {
        AuthApiServiceImpl(get(named("baseClient")))
    }

    // ✅ 3. Main client (WITH Auth plugin)
    single {
        val preferences: AppPreferencesDataSource = get()
        val authApi: AuthApiService = get()

        createHttpClient(
            preferences = preferences,
            authApi = authApi
        )
    }

    // ✅ 4. Other APIs use main client
    single<HomeApiService> { HomeApiServiceImpl(get()) }
}
