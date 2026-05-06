package com.sallak.app.data.local.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.sallak.app.domain.model.auth.UserDomain
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

internal class AppPreferencesDataSourceImpl(
    private val dataStore: DataStore<Preferences>,
) : AppPreferencesDataSource {

    // ── Auth tokens ───────────────────────────────────────────────────────────

    override suspend fun saveTokens(accessToken: String, refreshToken: String) {
        dataStore.edit { prefs ->
            prefs[KEY_ACCESS_TOKEN] = accessToken
            prefs[KEY_REFRESH_TOKEN] = refreshToken
        }
    }

    override suspend fun getAccessToken(): String? =
        dataStore.data.first()[KEY_ACCESS_TOKEN]

    override fun getAccessTokenSync(): String? {
        return accessTokenFlow.value
    }

    override fun getRefreshTokenSync(): String? {
        return refreshTokenFlow.value
    }

    override suspend fun getRefreshToken(): String? =
        dataStore.data.first()[KEY_REFRESH_TOKEN]

    val accessTokenFlow = dataStore.data
        .map { it[KEY_ACCESS_TOKEN] }
        .stateIn(
            scope = CoroutineScope(Dispatchers.IO),
            started = SharingStarted.Eagerly,
            initialValue = null
        )

    val refreshTokenFlow = dataStore.data
        .map { it[KEY_REFRESH_TOKEN] }
        .stateIn(
            scope = CoroutineScope(Dispatchers.IO),
            started = SharingStarted.Eagerly,
            initialValue = null
        )

    override suspend fun updateAccessToken(newAccessToken: String) {
        dataStore.edit { prefs ->
            prefs[KEY_ACCESS_TOKEN] = newAccessToken
        }
    }

    override suspend fun clearTokens() {
        dataStore.edit { prefs ->
            prefs.remove(KEY_ACCESS_TOKEN)
            prefs.remove(KEY_REFRESH_TOKEN)
        }
    }

    // ── User data keys will be added here ────────────────────────────────────
    override suspend fun saveUser(user: UserDomain) {
        dataStore.edit { prefs ->
            prefs[KEY_USER_ID] = user.id
            prefs[KEY_USER_MOBILE] = user.mobile
            prefs[KEY_USER_NATIONAL_ID] = user.nationalId
        }
    }

    // ── Settings / flag keys will be added here ───────────────────────────────

    override fun observeLanguageCode(): Flow<String?> {
        return dataStore.data.map { it[KEY_LANGUAGE_CODE] }
    }

    override suspend fun switchLanguage(languageCode: String) {
        dataStore.edit { prefs ->
            prefs[KEY_LANGUAGE_CODE] = languageCode
        }
    }

    override suspend fun isLoggedIn(): Boolean {
        return getAccessToken() != null
    }

    override suspend fun clearAll() {
        dataStore.edit { it.clear() }
    }

    companion object {
        // Auth
        private val KEY_ACCESS_TOKEN  = stringPreferencesKey("auth.access_token")
        private val KEY_REFRESH_TOKEN = stringPreferencesKey("auth.refresh_token")
        private val KEY_LANGUAGE_CODE = stringPreferencesKey("languageCode")

        // User
        private val KEY_USER_ID = intPreferencesKey("user.id")
        private val KEY_USER_MOBILE = stringPreferencesKey("user.mobile")
        private val KEY_USER_NATIONAL_ID = stringPreferencesKey("user.national_id")

        // User data keys will follow the pattern: userPreferencesKey("user.*")
        // Settings keys will follow the pattern:  booleanPreferencesKey("settings.*")
    }
}
