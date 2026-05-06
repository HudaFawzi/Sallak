package com.sallak.app.data.network.dto.home

import com.sallak.app.domain.model.home.FileModel
import com.sallak.app.domain.model.home.ResponseFilesListModel
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.String

@Serializable
data class LibraryResponseDto(
    val files: List<FileDto>,
    val pagination: PaginationDto,
)

@Serializable
data class FileDto(
    val id: String?,
    val name: String?,
    @SerialName("original_name") val originalName: String?,
    val size: String?,
    @SerialName("mime_type") val mimeType: String?,
    val extension: String?,
    val version: Int?,
    @SerialName("folder_id") val folderId: String? = null,
    @SerialName("uploaded_at") val uploadedAt: String? = null,
    @SerialName("display_link") val displayLink: String? = null,
    @SerialName("album_id") val albumId: String? = null,
    @SerialName("section_id") val sectionId: String? = null,
    @SerialName("album_name") val albumName: String? = null,
    @SerialName("blur_hash") val blurHash: String? = null
)

@Serializable
data class PaginationDto(
    val total: Int,
    val page: Int,
    val limit: Int,
    val pages: Int
)

fun LibraryResponseDto.toDomain(): ResponseFilesListModel {
    return ResponseFilesListModel(
        files = files.map {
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
        },
        page = pagination.page,
        totalPages = pagination.pages,
        recentFiles = emptyList()
    )
}