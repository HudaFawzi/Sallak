package com.sallak.app.data.network.dto.home

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DeleteFilesRequestDto(
    @SerialName("file_ids")
    val fileIds: List<String>
)