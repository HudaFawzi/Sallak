package com.sallak.app.data.network.dto.home

import com.sallak.app.domain.model.home.ResponseBatchFileModel
import kotlinx.serialization.Serializable

@Serializable
data class BatchFileResponseDto(
    val items: List<FileResponseDto>
)

fun BatchFileResponseDto.toDomain(): ResponseBatchFileModel {
    return ResponseBatchFileModel(
        items = items.map { it.toDomain() }
    )
}