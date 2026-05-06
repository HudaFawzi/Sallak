package com.sallak.app.data.network.dto.auth

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class RegisterRequestDto(
    @SerialName("national_id") val nationalId: String,
    @SerialName("country_code") val countryCode: String,
    @SerialName("mobile") val mobile: String,
    @SerialName("password") val password: String,
    @SerialName("full_name") val fullName: String,
    @SerialName("verification_id") val verificationId: String,
)
