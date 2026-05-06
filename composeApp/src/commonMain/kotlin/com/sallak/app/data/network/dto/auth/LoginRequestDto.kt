package com.sallak.app.data.network.dto.auth

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class LoginRequestDto(
    @SerialName("national_id") val nationalId: String,
    @SerialName("country_code") val countryCode: String,
    @SerialName("mobile") val mobile: String,
    @SerialName("password") val password: String,
)
