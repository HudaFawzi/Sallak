package com.sallak.app.ui.screens.auth.login

import com.sallak.app.data.model.Country
import org.jetbrains.compose.resources.StringResource

data class LoginUiState(
    // Form fields
    val nationalId: String = "",
    val mobileNo: String = "",
    val password: String = "",
    val passwordVisible: Boolean = false,

    // Field-level validation errors — StringResource resolved to the user's locale by the UI
    val nationalIdError: StringResource? = null,
    val mobileError: StringResource? = null,
    val passwordError: StringResource? = null,

    // Async state — server error messages stay as plain strings (locale handled server-side)
    val isLoading: Boolean = false,
    val error: String? = null,

    // Navigation signal — consumed once by the UI then reset
    val isLoginSuccess: Boolean = false,

    // Country picker
    val countries: List<Country> = emptyList(),
    val selectedCountry: Country? = null,
    val showCountryPicker: Boolean = false,
) {
    val hasValidationErrors: Boolean
        get() = nationalIdError != null || mobileError != null || passwordError != null

    val dialCode: String get() = selectedCountry?.dialCode ?: "+968"
    val flag: String get() = selectedCountry?.flag ?: "🇴🇲"
}
