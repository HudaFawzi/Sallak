package com.sallak.app.data.network.dto.home

import com.sallak.app.domain.model.home.FileModel
import com.sallak.app.domain.model.home.ResponseFilesListModel
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class FilesResponseDto(
    val files: List<FileDto>,
    @SerialName("recent_files") val recentFiles: List<FileDto>,
    val pagination: PaginationDto
)

fun FilesResponseDto.toDomain(): ResponseFilesListModel {
    return ResponseFilesListModel(
        files = files.map { it.toDomain() },
        recentFiles = recentFiles.map { it.toDomain() },
        page = pagination.page,
        totalPages = pagination.pages
    )
}

fun FileDto.toDomain(): FileModel {
    return FileModel(
        id = id ?: "",
        mimeType = mimeType ?: "",
        name = name ?: "",
        originalName = originalName ?: "",
        extension = extension ?: "",
        uploadedAt = uploadedAt ?: "",
        displayLink = displayLink ?: "",
        albumId = albumId ?: "",
        sectionId = sectionId ?: "",
        albumName = albumName ?: "",
        blurHash = blurHash ?: ""
    )
}