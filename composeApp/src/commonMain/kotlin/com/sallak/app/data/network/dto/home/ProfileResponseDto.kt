package com.sallak.app.data.network.dto.home

import com.sallak.app.domain.model.home.ProfileModel
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ProfileResponseDto(
    val user: UserModel?
)

@Serializable
data class UserModel(
    val id: Int,
    @SerialName("national_id")
    val nationalId: String,
    val mobile: String,
    val email: String?,
    @SerialName("preferred_language")
    val preferredLanguage: String?,
    val provider: String?,
    val profile: ProfileDomain?
)

@Serializable
data class ProfileDomain(
    @SerialName("full_name")
    val fullName: String?,
    @SerialName("biometric_enabled")
    val biometricEnabled: Boolean,
    @SerialName("created_at")
    val createdAt: String?,
    @SerialName("updated_at")
    val updatedAt: String?,
)

fun ProfileResponseDto.toDomain(): ProfileModel {
    return ProfileModel(
        userName = user?.profile?.fullName.orEmpty(),
        phone = user?.mobile.orEmpty()
    )
}