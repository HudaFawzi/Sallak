package com.sallak.app.data.network.dto.auth

import com.sallak.app.domain.model.auth.LoginData
import com.sallak.app.domain.model.auth.UserDomain
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class LoginResponseDto(
    @SerialName("access_token") val accessToken: String,
    @SerialName("refresh_token") val refreshToken: String,
    @SerialName("token_meta") val tokenMeta: TokenMetaDto,
    @SerialName("user") val user: UserDto,
)

@Serializable
internal data class TokenMetaDto(
    @SerialName("access") val access: TokenInfoDto,
    @SerialName("refresh") val refresh: TokenInfoDto,
)

@Serializable
internal data class TokenInfoDto(
    @SerialName("issued_at") val issuedAt: String,
    @SerialName("expires_at") val expiresAt: String,
    @SerialName("expires_in") val expiresIn: Int,
    @SerialName("token_type") val tokenType: String,
)

@Serializable
internal data class UserDto(
    @SerialName("id") val id: Int,
    @SerialName("national_id") val nationalId: String,
    @SerialName("mobile") val mobile: String,
    @SerialName("email") val email: String? = null,
    @SerialName("provider") val provider: String,
    @SerialName("google_id") val googleId: String? = null,
    @SerialName("apple_id") val appleId: String? = null,
    @SerialName("registration_completed") val registrationCompleted: Boolean,
    @SerialName("is_active") val isActive: Boolean,
    @SerialName("is_suspended") val isSuspended: Boolean,
    @SerialName("last_login_at") val lastLoginAt: String,
    @SerialName("deleted_at") val deletedAt: String? = null,
)

// DTO → Domain mappers — internal, never leave the data layer
internal fun LoginResponseDto.toDomain(): LoginData = LoginData(
    accessToken = accessToken,
    refreshToken = refreshToken,
    user = user.toDomain(),
)

internal fun UserDto.toDomain(): UserDomain = UserDomain(
    id = id,
    nationalId = nationalId,
    mobile = mobile,
    email = email,
    isActive = isActive,
    registrationCompleted = registrationCompleted,
)
