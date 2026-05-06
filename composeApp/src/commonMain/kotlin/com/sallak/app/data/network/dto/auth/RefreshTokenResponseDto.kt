package com.sallak.app.data.network.dto.auth

import com.sallak.app.domain.model.auth.RefreshTokenMeta
import com.sallak.app.domain.model.auth.RefreshTokenModel
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable

data class RefreshTokenResponseDto(
    @SerialName("access_token") val accessToken: String,
    @SerialName("token_meta") val tokenMeta: RefreshTokenMetaDto?
)

fun RefreshTokenResponseDto.toDomain(): RefreshTokenModel {
    return RefreshTokenModel(
        accessToken = accessToken,
        tokenMeta = RefreshTokenMeta(
            expiresIn = tokenMeta?.access?.expiresIn ?: 0,
            expiresAt = tokenMeta?.access?.expiresAt ?: "",
            tokenType = tokenMeta?.access?.tokenType ?: ""
        )
    )
}