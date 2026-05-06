package com.sallak.app.data.network.dto.auth

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class VerifyOtpRequestDto(
    @SerialName("mobile") val mobile: String,
    @SerialName("country_code") val countryCode: String,
    @SerialName("otp") val otp: String,
)
