package com.sallak.app.ui.screens.auth.login

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sallak.app.AuthEntryDestination
import com.sallak.app.HomeDestination
import com.sallak.app.data.local.preferences.AppPreferencesDataSource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AppViewModel(
    private val preferences: AppPreferencesDataSource
) : ViewModel() {

    // Language settings
    private val _languageCode = MutableStateFlow<String?>(null)

    val languageCode = preferences.observeLanguageCode()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    fun switchLanguage(languageCode: String) {
        viewModelScope.launch {
            preferences.switchLanguage(languageCode)
            _languageCode.value = languageCode
        }
    }

    // User login settings
    var startDestination by mutableStateOf<Any?>(null)
        private set

    init {
        viewModelScope.launch {
            val loggedIn = preferences.isLoggedIn()
            startDestination = if (loggedIn) {
                HomeDestination
            } else {
                AuthEntryDestination
            }
        }
    }
}
