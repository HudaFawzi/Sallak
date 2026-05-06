package com.sallak.app.data.network.dto.home

import com.sallak.app.domain.model.home.AlbumMetaModel
import kotlinx.serialization.Serializable

@Serializable
data class AlbumOptionsResponseDto(
    val albums: List<AlbumMetaDto>
)

@Serializable
data class AlbumMetaDto(
    val id: String?,
    val name: String?,
    val date: String?
)

fun AlbumOptionsResponseDto.toDomain(): List<AlbumMetaModel> {
    return albums.map {
        AlbumMetaModel(
            id = it.id.orEmpty(),
            name = it.name.orEmpty(),
            date = it.date.orEmpty()
        )
    }
}