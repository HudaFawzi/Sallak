package com.sallak.app.data.network.dto.home

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RenameRequestDto(
    @SerialName("name") val name: String,
    @SerialName("description") val description: String = ""
)