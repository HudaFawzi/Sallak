package com.sallak.app.data.network.dto.auth

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class RequestOtpRequestDto(
    @SerialName("country_code") val countryCode: String,
    @SerialName("mobile") val mobile: String,
)
