package com.sallak.app.utils.image

import coil3.ImageLoader
import coil3.PlatformContext
import coil3.network.ktor3.KtorNetworkFetcherFactory
import io.ktor.client.HttpClient
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.header

fun buildAuthImageLoader(context: PlatformContext, token: String): ImageLoader {
    val httpClient = HttpClient {
        defaultRequest {
            header("Authorization", "Bearer $token")
        }
    }

    return ImageLoader.Builder(context)
        .components {
            add(KtorNetworkFetcherFactory(httpClient = { httpClient }))
        }
        .build()
}