package com.sallak.app.data.network.dto.auth

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RefreshTokenMetaDto(
    val access: AccessMetaDto
)

@Serializable
data class AccessMetaDto(
    @SerialName("issued_at") val issuedAt: String?,
    @SerialName("expires_at") val expiresAt: String?,
    @SerialName("expires_in") val expiresIn: Int?,
    @SerialName("token_type") val tokenType: String?
)