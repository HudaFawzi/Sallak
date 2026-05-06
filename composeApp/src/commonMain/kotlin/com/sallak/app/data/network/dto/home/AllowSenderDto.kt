package com.sallak.app.data.network.dto.home

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AllowSenderRequestDto(
    @SerialName("country_code") val countryCode: String,
    @SerialName("sender_mobile") val senderMobile: String,
    @SerialName("contact_name") val name: String
)

@Serializable
data class AllowSenderResponseDto(
    @SerialName("sender_id") val senderId: Int,
    val status: String,
    @SerialName("contact_name") val contactName: String? = null
)