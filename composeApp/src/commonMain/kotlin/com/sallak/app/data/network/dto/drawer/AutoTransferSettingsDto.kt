package com.sallak.app.data.network.dto.drawer

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AutoTransferSettingsDto(
    val photos: String,
    val video: String,
    val audio: String,
    val files: String,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null
)

@Serializable

data class AutoTransferSettingsResponseDto(
    val settings: AutoTransferSettingsDto
)