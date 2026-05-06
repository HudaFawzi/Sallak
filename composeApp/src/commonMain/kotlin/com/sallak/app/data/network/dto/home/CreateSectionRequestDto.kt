package com.sallak.app.data.network.dto.home

import kotlinx.serialization.Serializable

@Serializable
internal data class CreateSectionRequestDto(
    val name: String,
    val description: String
)
