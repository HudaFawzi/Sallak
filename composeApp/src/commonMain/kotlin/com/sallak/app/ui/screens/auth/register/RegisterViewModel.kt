package com.sallak.app.ui.screens.auth.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sallak.app.data.model.Country
import com.sallak.app.domain.usecase.auth.RegisterUseCase
import com.sallak.app.domain.usecase.auth.RequestRegistrationOtpUseCase
import com.sallak.app.domain.usecase.auth.VerifyRegistrationOtpUseCase
import com.sallak.app.ui.screens.auth.validation.AuthValidator
import com.sallak.app.utils.CountryUtils
import com.sallak.app.utils.LANGUAGE
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RegisterViewModel(
    private val requestRegistrationOtpUseCase: RequestRegistrationOtpUseCase,
    private val verifyRegistrationOtpUseCase: VerifyRegistrationOtpUseCase,
    private val registerUseCase: RegisterUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    init {
        loadCountries()
    }

    fun languageCode() = LANGUAGE.ENGLISH.lang

    // ── Step 1 — Name ─────────────────────────────────────────────────────────

    fun onNameChanged(value: String) {
        _uiState.update {
            it.copy(
                name = value,
                nameError = if (it.nameError != null) AuthValidator.validateName(value) else null,
            )
        }
    }

    fun onSubmitName() {
        val error = AuthValidator.validateName(_uiState.value.name)
        _uiState.update { it.copy(nameError = error) }
        if (error != null) return
        _uiState.update { it.copy(isNameSubmitted = true) }
    }

    fun onNameSubmittedConsumed() {
        _uiState.update { it.copy(isNameSubmitted = false) }
    }

    // ── Step 2 — Phone ────────────────────────────────────────────────────────

    /** Digits only — non-numeric characters are silently dropped. */
    fun onMobileNoChanged(value: String) {
        val digits = AuthValidator.digitsOnly(value)
        _uiState.update {
            it.copy(
                mobileNo = digits,
                mobileError = if (it.mobileError != null) AuthValidator.validateMobile(digits) else null,
            )
        }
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

    fun onSubmitPhone() {
        val error = AuthValidator.validateMobile(_uiState.value.mobileNo)
        _uiState.update { it.copy(mobileError = error) }
        if (error != null) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            requestRegistrationOtpUseCase(
                _uiState.value.dialCode.removePrefix("+"),
                uiState.value.mobileNo
            )
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false, isOtpSent = true) }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(isLoading = false, error = error.message ?: "Failed to send OTP")
                    }
                }
        }
    }

    fun onOtpSentConsumed() {
        _uiState.update { it.copy(isOtpSent = false) }
    }

    // ── Step 3 — OTP ──────────────────────────────────────────────────────────

    fun onOtpChanged(value: String) {
        _uiState.update { it.copy(otp = value) }
    }

    fun onSubmitOtp() {
        if (!_uiState.value.isStep3Valid) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val state = _uiState.value
            verifyRegistrationOtpUseCase(
                state.dialCode.removePrefix("+"),
                state.mobileNo,
                state.otp
            )
                .onSuccess { verificationId ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isOtpVerified = true,
                            verificationId = verificationId
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = error.message ?: "OTP verification failed"
                        )
                    }
                }
        }
    }

    fun onOtpVerifiedConsumed() {
        _uiState.update { it.copy(isOtpVerified = false) }
    }

    // ── Step 4 — Account details ──────────────────────────────────────────────

    /** Digits only — non-numeric characters are silently dropped. */
    fun onNationalIdChanged(value: String) {
        val digits = AuthValidator.digitsOnly(value)
        _uiState.update {
            it.copy(
                nationalId = digits,
                nationalIdError = if (it.nationalIdError != null) AuthValidator.validateNationalId(
                    digits
                ) else null,
            )
        }
    }

    fun onPasswordChanged(value: String) {
        _uiState.update {
            it.copy(
                password = value,
                passwordError = if (it.passwordError != null) AuthValidator.validateStrongPassword(
                    value
                ) else null,
                confirmPasswordError = if (it.confirmPasswordError != null)
                    AuthValidator.validateConfirmPassword(value, it.confirmPassword) else null,
            )
        }
    }

    fun onConfirmPasswordChanged(value: String) {
        _uiState.update {
            it.copy(
                confirmPassword = value,
                confirmPasswordError = if (it.confirmPasswordError != null)
                    AuthValidator.validateConfirmPassword(it.password, value) else null,
            )
        }
    }

    fun onTogglePasswordVisibility() {
        _uiState.update { it.copy(passwordVisible = !it.passwordVisible) }
    }

    fun onToggleConfirmPasswordVisibility() {
        _uiState.update { it.copy(confirmPasswordVisible = !it.confirmPasswordVisible) }
    }

    fun onSubmitAccount() {
        val state = _uiState.value
        val nationalIdError = AuthValidator.validateNationalId(state.nationalId)
        val passwordError = AuthValidator.validateStrongPassword(state.password)
        val confirmPasswordError =
            AuthValidator.validateConfirmPassword(state.password, state.confirmPassword)

        _uiState.update {
            it.copy(
                nationalIdError = nationalIdError,
                passwordError = passwordError,
                confirmPasswordError = confirmPasswordError,
            )
        }

        if (nationalIdError != null || passwordError != null || confirmPasswordError != null) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            registerUseCase(
                nationalId = state.nationalId,
                countryCode = state.dialCode.removePrefix("+"),
                mobile = state.mobileNo,
                password = state.password,
                fullName = state.name,
                verificationId = state.verificationId,
            )
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false, isRegisterSuccess = true) }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(isLoading = false, error = error.message ?: "Registration failed")
                    }
                }
        }
    }

    fun onRegisterSuccessConsumed() {
        _uiState.update { it.copy(isRegisterSuccess = false) }
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    private fun loadCountries() {
        viewModelScope.launch {
            runCatching { CountryUtils.getCountries() }
                .onSuccess { countries ->
                    val defaultCountry = countries.find { it.code == "OM" }
                    _uiState.update {
                        it.copy(
                            countries = countries,
                            selectedCountry = defaultCountry
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(error = error.message) }
                }
        }
    }

    companion object {
        const val OTP_COUNT = 4
    }
}
