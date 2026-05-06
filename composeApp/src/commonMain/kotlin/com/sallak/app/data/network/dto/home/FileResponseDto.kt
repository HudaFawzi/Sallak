package com.sallak.app.data.network.dto.home

import com.sallak.app.domain.model.home.ResponseFileModel
import kotlinx.serialization.Serializable

@Serializable
data class FileResponseDto(
    val file: FileDto
)

fun FileResponseDto.toDomain(): ResponseFileModel {
    return ResponseFileModel(
        file = file.toDomain()
    )
}