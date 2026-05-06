package com.sallak.app.data.network.dto.auth

import com.sallak.app.domain.model.auth.RegisteredUserDomain
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class RegisterResponseDto(
    @SerialName("user") val user: RegisteredUserDto,
)

@Serializable
internal data class RegisteredUserDto(
    @SerialName("id") val id: Int,
    @SerialName("national_id") val nationalId: String,
    @SerialName("mobile") val mobile: String,
    @SerialName("email") val email: String? = null,
    @SerialName("provider") val provider: String,
    @SerialName("is_active") val isActive: Boolean,
    @SerialName("is_suspended") val isSuspended: Boolean,
    @SerialName("registration_completed") val registrationCompleted: Boolean,
)

internal fun RegisteredUserDto.toDomain(): RegisteredUserDomain = RegisteredUserDomain(
    id = id,
    nationalId = nationalId,
    mobile = mobile,
    isActive = isActive,
    registrationCompleted = registrationCompleted,
)
