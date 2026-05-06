package com.sallak.app.ui.screens.auth.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sallak.app.data.local.preferences.AppPreferencesDataSource
import com.sallak.app.data.model.Country
import com.sallak.app.domain.usecase.auth.LoginUseCase
import com.sallak.app.ui.screens.auth.validation.AuthValidator
import com.sallak.app.utils.CountryUtils
import com.sallak.app.utils.LANGUAGE
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel(
    private val loginUseCase: LoginUseCase,
    private val preferences: AppPreferencesDataSource
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    init {
        loadCountries()
    }

    fun languageCode() = LANGUAGE.ENGLISH.lang

    // ── Field updates ────────────────────────────────────────────────────────

    fun onNationalIdChanged(value: String) {
        val digits = AuthValidator.digitsOnly(value)
        _uiState.update {
            it.copy(
                nationalId = digits,
                nationalIdError = if (it.nationalIdError != null) AuthValidator.validateNationalId(digits) else null,
            )
        }
    }

    fun onMobileNoChanged(value: String) {
        val digits = AuthValidator.digitsOnly(value)
        _uiState.update {
            it.copy(
                mobileNo = digits,
                mobileError = if (it.mobileError != null) AuthValidator.validateMobile(digits) else null,
            )
        }
    }

    fun onPasswordChanged(value: String) {
        _uiState.update {
            it.copy(
                password = value,
                passwordError = if (it.passwordError != null) AuthValidator.validatePassword(value) else null,
            )
        }
    }

    fun onTogglePasswordVisibility() {
        _uiState.update { it.copy(passwordVisible = !it.passwordVisible) }
    }

    fun onCountrySelected(country: Country) {
        _uiState.update { it.copy(selectedCountry = country, showCountryPicker = false) }
    }

    fun onToggleCountryPicker() {
        _uiState.update { it.copy(showCountryPicker = !it.showCountryPicker) }
    }

    fun onDismissCountryPicker() {
        _uiState.update { it.copy(showCountryPicker = false) }
    }

    /** Clears the success flag after the UI has consumed the navigation event. */
    fun onLoginSuccessConsumed() {
        _uiState.update { it.copy(isLoginSuccess = false) }
    }

    // ── Login action ─────────────────────────────────────────────────────────

    fun onLoginClicked() {
        val state = _uiState.value

        val nationalIdError = AuthValidator.validateNationalId(state.nationalId)
        val mobileError     = AuthValidator.validateMobile(state.mobileNo)
        val passwordError   = AuthValidator.validatePassword(state.password)

        _uiState.update {
            it.copy(
                nationalIdError = nationalIdError,
                mobileError     = mobileError,
                passwordError   = passwordError,
            )
        }

        if (nationalIdError != null || mobileError != null || passwordError != null) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            loginUseCase(
                nationalId = state.nationalId,
                mobile     = state.mobileNo,
                countryCode = state.dialCode.removePrefix("+"),
                password   = state.password,
            ).onSuccess { data ->

                //save user
                preferences.saveUser(data.user)

                _uiState.update { it.copy(isLoading = false, isLoginSuccess = true) }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(isLoading = false, error = error.message ?: "Login failed")
                }
            }
        }
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    private fun loadCountries() {
        viewModelScope.launch {
            runCatching { CountryUtils.getCountries() }
                .onSuccess { countries ->
                    val defaultCountry = countries.find { it.code == "OM" }
                    _uiState.update { it.copy(countries = countries, selectedCountry = defaultCountry) }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(error = error.message) }
                }
        }
    }
}
