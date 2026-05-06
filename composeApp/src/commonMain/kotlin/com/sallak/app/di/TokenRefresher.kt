package com.sallak.app.di

import com.sallak.app.data.local.preferences.AppPreferencesDataSource
import com.sallak.app.data.network.dto.auth.RefreshRequestDto
import com.sallak.app.data.network.service.auth.AuthApiService
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class TokenRefresher private constructor(
    private val preferences: AppPreferencesDataSource,
    private val authApi: AuthApiService
) {
    private val mutex = Mutex()

    suspend fun refreshTokenIfNeeded(): String? {
        return mutex.withLock {
            val refreshToken = preferences.getRefreshToken() ?: return null

            try {
                val response = authApi.refresh(RefreshRequestDto(refreshToken)) // your API
                val newAccessToken = response.accessToken

                preferences.updateAccessToken(newAccessToken)

                newAccessToken
            } catch (e: Exception) {
                preferences.clearTokens()
                null
            }
        }
    }
}