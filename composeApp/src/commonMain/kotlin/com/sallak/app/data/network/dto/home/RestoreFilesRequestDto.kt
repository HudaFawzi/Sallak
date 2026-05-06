package com.sallak.app.data.network.dto.home

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RestoreFilesRequestDto(
    @SerialName("file_ids")
    val fileIds: List<String>
)