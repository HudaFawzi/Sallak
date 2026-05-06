package com.sallak.app.data.network.dto.home

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ShareRequestDto(
    @SerialName("file_ids") val fileIds: List<String>,
    val recipients: List<RecipientDto>,
    val message: String
)

