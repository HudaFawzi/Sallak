package com.sallak.app.data.network.dto.home

import com.sallak.app.domain.model.home.FileModel
import kotlinx.serialization.Serializable

@Serializable
data class RestoreFilesResponseDto(
    val items: List<FileDto>
)

fun RestoreFilesResponseDto.toDomain(): ResponseRestoreFilesModel {
    return ResponseRestoreFilesModel(
        items = items.map {
            FileModel(
                id = it.id ?: "",
                mimeType = it.mimeType ?: "",
                name = it.name ?: "",
                originalName = it.originalName ?: "",
                extension = it.extension ?: "",
                uploadedAt = it.uploadedAt ?: "",
                displayLink = it.displayLink ?: "",
                albumId = it.albumId ?: "",
                sectionId = it.sectionId ?: "",
                albumName = it.albumName ?: "",
                blurHash = it.blurHash ?: "",
            )
        }
    )
}