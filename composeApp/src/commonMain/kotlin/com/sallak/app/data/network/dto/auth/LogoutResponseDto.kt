package com.sallak.app.data.network.dto.auth

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class LogoutResponseDto(
    @SerialName("data") val data: String?
)
