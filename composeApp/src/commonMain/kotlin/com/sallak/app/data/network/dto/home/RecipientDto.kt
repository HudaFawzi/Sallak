package com.sallak.app.data.network.dto.home

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RecipientDto(
    @SerialName("country_code") val countryCode: String,
    val mobile: String
)