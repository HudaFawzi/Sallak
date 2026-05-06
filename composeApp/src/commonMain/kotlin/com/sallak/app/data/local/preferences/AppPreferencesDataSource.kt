package com.sallak.app.data.local.preferences

import com.sallak.app.domain.model.auth.UserDomain
import kotlinx.coroutines.flow.Flow

/**
 * Single source of truth for all locally persisted app preferences.
 *
 * Responsibilities are split into three groups that will grow over time:
 *   - Auth tokens  (access token, refresh token)
 *   - User data    (cached profile fields)
 *   - Settings     (feature flags, user-chosen preferences)
 */
interface AppPreferencesDataSource {

    // ── Auth tokens ───────────────────────────────────────────────────────────

    suspend fun saveTokens(accessToken: String, refreshToken: String)
    suspend fun getAccessToken(): String?
    suspend fun getRefreshToken(): String?
    fun getAccessTokenSync(): String?
    fun getRefreshTokenSync(): String?
    /** Overwrites only the access token — used during token refresh. */
    suspend fun updateAccessToken(newAccessToken: String)
    suspend fun clearTokens()

    // ── User data ─────────────────────────────────────────────────────────────
    // Will be populated when the user profile API is integrated.
    suspend fun saveUser(user: UserDomain)

    // ── Settings / flags ──────────────────────────────────────────────────────
    // Will be populated when onboarding / settings APIs are integrated.
    fun observeLanguageCode(): Flow<String?>
    suspend fun switchLanguage(languageCode: String)
    suspend fun isLoggedIn(): Boolean

    /** Clears every persisted preference (used on logout). */
    suspend fun clearAll()
}
