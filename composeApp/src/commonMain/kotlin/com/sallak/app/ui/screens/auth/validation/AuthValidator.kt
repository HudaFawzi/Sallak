package com.sallak.app.ui.screens.auth.validation

import org.jetbrains.compose.resources.StringResource
import sallak.composeapp.generated.resources.Res
import sallak.composeapp.generated.resources.error_confirm_password_required
import sallak.composeapp.generated.resources.error_mobile_invalid
import sallak.composeapp.generated.resources.error_mobile_required
import sallak.composeapp.generated.resources.error_name_required
import sallak.composeapp.generated.resources.error_name_too_short
import sallak.composeapp.generated.resources.error_national_id_invalid
import sallak.composeapp.generated.resources.error_national_id_required
import sallak.composeapp.generated.resources.error_password_required
import sallak.composeapp.generated.resources.error_password_weak
import sallak.composeapp.generated.resources.error_passwords_not_match

/**
 * Shared validation rules for every auth flow (Login, Register, Change Password).
 *
 * Returns a [StringResource] reference on failure (null on success).
 * The resource is resolved to the user's locale by the composable layer via stringResource(),
 * so ViewModels and UiState classes never hold raw translated strings.
 */
internal object AuthValidator {

    // National ID: 7–12 numeric characters
    private val NATIONAL_ID_REGEX = Regex("^[0-9]{7,12}$")

    // Local mobile number entered by the user (without dial code): 7–12 digits
    private val MOBILE_REGEX = Regex("^[0-9]{7,12}$")

    // Strong password: ≥8 chars with at least one uppercase, lowercase, digit, special char
    private val STRONG_PASSWORD_REGEX =
        Regex("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@\$!%*?&#+\\-_])[A-Za-z\\d@\$!%*?&#+\\-_]{8,}$")

    // ── Field filter ──────────────────────────────────────────────────────────

    /** Strips every character that is not a digit. Applied in ViewModels before updating state. */
    fun digitsOnly(value: String): String = value.filter { it.isDigit() }

    // ── Shared (Login + Register) ─────────────────────────────────────────────

    fun validateNationalId(value: String): StringResource? = when {
        value.isBlank() -> Res.string.error_national_id_required
        !NATIONAL_ID_REGEX.matches(value) -> Res.string.error_national_id_invalid
        else -> null
    }

    fun validateMobile(value: String): StringResource? = when {
        value.isBlank() -> Res.string.error_mobile_required
        !MOBILE_REGEX.matches(value) -> Res.string.error_mobile_invalid
        else -> null
    }

    // ── Login-only ────────────────────────────────────────────────────────────

    /** Login: password must not be empty — no strength requirement. */
    fun validatePassword(value: String): StringResource? = when {
        value.isBlank() -> Res.string.error_password_required
        else -> null
    }

    // ── Register / Change Password ────────────────────────────────────────────

    /** Register & Change Password: enforces the full strength policy. */
    fun validateStrongPassword(value: String): StringResource? = when {
        value.isBlank() -> Res.string.error_password_required
        !STRONG_PASSWORD_REGEX.matches(value) -> Res.string.error_password_weak
        else -> null
    }

    fun validateConfirmPassword(password: String, confirm: String): StringResource? = when {
        confirm.isBlank() -> Res.string.error_confirm_password_required
        confirm != password -> Res.string.error_passwords_not_match
        else -> null
    }

    // ── Register-only ─────────────────────────────────────────────────────────

    fun validateName(value: String): StringResource? = when {
        value.isBlank() -> Res.string.error_name_required
        value.trim().length < 2 -> Res.string.error_name_too_short
        else -> null
    }
}
