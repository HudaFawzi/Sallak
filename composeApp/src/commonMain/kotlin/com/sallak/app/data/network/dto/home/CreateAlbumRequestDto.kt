package com.sallak.app.data.network.dto.home

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class CreateAlbumRequestDto(
    val name: String,
    val description: String,
    @SerialName("parent_id") val parentId: String,
)
