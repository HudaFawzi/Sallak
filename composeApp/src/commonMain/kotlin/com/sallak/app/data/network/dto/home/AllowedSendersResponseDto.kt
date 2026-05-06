package com.sallak.app.data.network.dto.home

import com.sallak.app.domain.model.drawer.AllowedSenderModel
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AllowedSendersResponseDto(
    @SerialName("allowed_senders") val allowedSenders: List<AllowedSenderDto>,
    val pagination: PaginationDto
)

@Serializable
data class AllowedSenderDto(
    val id: String,
    val status: String,
    @SerialName("created_at") val createdAt: String?,
    @SerialName("is_enabled") val isEnabled: Boolean?,
    @SerialName("contact_name") val contactName: String?,
    @SerialName("allowed_user_id") val allowedUserId: Int?,
    @SerialName("requested_by_other") val requestedByOther: Boolean?,
    @SerialName("can_add_back") val canAddBack: Boolean?,
    val user: SenderUserDto
)

@Serializable
data class SenderUserDto(
    val id: Int,
    val mobile: String?,
    @SerialName("country_code") val countryCode: String?,
    @SerialName("full_mobile") val fullMobile: String?
)

fun AllowedSendersResponseDto.toDomain(): List<AllowedSenderModel> {
    return allowedSenders.map {
        AllowedSenderModel(
            id = it.id,
            userId = it.allowedUserId ?: -1,
            countryCode = it.user.countryCode ?: "",
            mobile = it.user.mobile ?: "",
            fullMobile = it.user.fullMobile ?: "",
            status = it.status,
            contactName = it.contactName ?: "Sender",
            requestedByOther = it.requestedByOther ?: false,
            isEnabled = it.isEnabled ?: false,
        )
    }
}