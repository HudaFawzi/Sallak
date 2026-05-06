package com.sallak.app.data.network.dto.home

import com.sallak.app.domain.model.home.AlbumModel
import com.sallak.app.domain.model.home.SectionModel
import com.sallak.app.domain.model.home.SectionsAlbumsListModel
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class SectionsAlbumsListDto(
    val sections: List<SectionDto>,
)

@Serializable
internal data class SectionDto(
    @SerialName("id") val id: String,
    @SerialName("name") val name: String,
    @SerialName("description") val description: String? = null,
    @SerialName("type") val type: String,
    @SerialName("folder_count") val folderCount: Int,
    @SerialName("file_count") val fileCount: Int,
    @SerialName("albums") val albums: List<AlbumDto>,
)

@Serializable
internal data class AlbumDto(
    @SerialName("id") val id: String,
    @SerialName("name") val name: String,
    @SerialName("description") val description: String? = null,
    @SerialName("parent_id") val parentId: String,
    @SerialName("type") val type: String,
    @SerialName("folder_count") val folderCount: Int,
    @SerialName("file_count") val fileCount: Int,
)

internal fun SectionsAlbumsListDto.toDomain(): SectionsAlbumsListModel {
    return SectionsAlbumsListModel(
        sections = sections.map { it.toDomain() }
    )
}

internal fun SectionDto.toDomain(): SectionModel {
    return SectionModel(
        id = id,
        name = name,
        albums = albums.map { it.toDomain() }
    )
}

internal fun AlbumDto.toDomain(): AlbumModel {
    return AlbumModel(
        id = id,
        name = name,
    )
}