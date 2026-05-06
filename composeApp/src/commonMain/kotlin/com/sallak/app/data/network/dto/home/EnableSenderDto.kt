package com.sallak.app.data.network.dto.home

import com.sallak.app.domain.model.drawer.AllowedSenderModel
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class EnableSenderRequestDto(
    @SerialName("is_enabled") val isEnabled: Boolean
)

@Serializable

data class EnableSenderResponseDto(
    @SerialName("allowed_sender")
    val allowedSender: AllowedSenderDto
)

fun AllowedSenderDto.toDomain(): AllowedSenderModel {
    return AllowedSenderModel(
        id = id,
        userId = allowedUserId ?: 0,
        mobile = user.fullMobile ?: "",
        status = status,
        requestedByOther = requestedByOther ?: false,
        isEnabled = isEnabled ?: false,
        countryCode = user.countryCode ?: "",
        fullMobile = user.fullMobile ?: "",
        contactName = contactName ?: ""
    )
}