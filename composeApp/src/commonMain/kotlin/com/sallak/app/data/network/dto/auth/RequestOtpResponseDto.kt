package com.sallak.app.data.network.dto.auth

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class RequestOtpResponseDto(
    @SerialName("otp_expires_at") val otpExpiresAt: String,
)
