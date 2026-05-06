package com.sallak.app.data.network.dto.home

import kotlinx.serialization.Serializable

@Serializable
internal data class AlbumSectionResponseDto(
    val album: Album?
)

@Serializable
internal data class Album(
    val description: String?,
    val id: String?,
    val name: String?,
    val parent_id: String?,
    val type: String?
)