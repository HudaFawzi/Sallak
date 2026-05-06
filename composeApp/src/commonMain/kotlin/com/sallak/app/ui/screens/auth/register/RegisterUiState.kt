package com.sallak.app.ui.screens.auth.register

import com.sallak.app.data.model.Country
import com.sallak.app.ui.screens.auth.register.RegisterViewModel.Companion.OTP_COUNT
import org.jetbrains.compose.resources.StringResource

data class RegisterUiState(
    // Step 1 — Name
    val name: String = "",
    val nameError: StringResource? = null,
    val isNameSubmitted: Boolean = false,

    // Step 2 — Phone
    val mobileNo: String = "",
    val mobileError: StringResource? = null,
    val selectedCountry: Country? = null,
    val countries: List<Country> = emptyList(),
    val showCountryPicker: Boolean = false,
    val isOtpSent: Boolean = false,

    // Step 3 — OTP
    val otp: String = "",
    val isOtpVerified: Boolean = false,
    val verificationId: String = "",

    // Step 4 — Account details
    val nationalId: String = "",
    val nationalIdError: StringResource? = null,
    val password: String = "",
    val passwordError: StringResource? = null,
    val confirmPassword: String = "",
    val confirmPasswordError: StringResource? = null,
    val passwordVisible: Boolean = false,
    val confirmPasswordVisible: Boolean = false,
    val isRegisterSuccess: Boolean = false,

    // Common — server error messages stay as plain strings (locale handled server-side)
    val isLoading: Boolean = false,
    val error: String? = null,
) {
    val dialCode: String get() = selectedCountry?.dialCode ?: "+968"
    val flag: String get() = selectedCountry?.flag ?: "🇴🇲"
    val fullMobile: String get() = "${dialCode.removePrefix("+")}$mobileNo"
    val fullPhoneNumber: String get() = "$dialCode $mobileNo"

    val isStep1Valid: Boolean get() = name.isNotBlank() && nameError == null
    val isStep2Valid: Boolean get() = mobileNo.isNotBlank() && mobileError == null
    val isStep3Valid: Boolean get() = otp.length == OTP_COUNT
    val isStep4Valid: Boolean
        get() = nationalId.isNotBlank() && nationalIdError == null &&
                password.isNotBlank() && passwordError == null &&
                confirmPassword.isNotBlank() && confirmPasswordError == null
}
