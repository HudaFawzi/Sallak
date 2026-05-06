package com.sallak.app.data.network.dto.home

import com.sallak.app.domain.model.home.ResponseDeletedFilesModel
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
data class DeleteFilesDataDto(
    val items: List<DeleteFileItemDto>,
    val summary: DeleteFilesSummaryDto
)

@Serializable

data class DeleteFileItemDto(
    val id: String,
    @SerialName("original_name") val originalName: String?,
    val success: Boolean,
    val code: String?,
    val message: String?
)

@Serializable

data class DeleteFilesSummaryDto(
    val total: Int,
    val processed: Int,
    val failed: Int,
    val mode: String
)

fun DeleteFilesDataDto.toDomain(): ResponseDeletedFilesModel {

    val successIds = items
        .filter { it.success }
        .map { it.id }

    return ResponseDeletedFilesModel(
        successIds = successIds
    )
}