package com.sallak.app.data.network.dto.home

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DeleteAllowedSenderResponseDto(
    @SerialName("allowed_user_id") val allowedUserId: Int,
    @SerialName("contact_name") val contactName: String? = null
)