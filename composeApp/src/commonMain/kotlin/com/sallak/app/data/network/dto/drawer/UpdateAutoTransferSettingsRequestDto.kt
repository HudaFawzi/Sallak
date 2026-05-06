package com.sallak.app.data.network.dto.drawer

import com.sallak.app.domain.model.drawer.AutoTransferSettingsModel
import com.sallak.app.utils.UploadOption
import kotlinx.serialization.Serializable

@Serializable
data class UpdateAutoTransferSettingsRequestDto(
    val photos: String,
    val video: String,
    val audio: String,
    val files: String
)

fun String.toUploadOption(): UploadOption = when (this) {
    "off" -> UploadOption.OFF
    "wifi" -> UploadOption.WIFI
    "wifi_cellular" -> UploadOption.WIFI_CELLULAR
    else -> UploadOption.OFF
}

fun UploadOption.toApi(): String = when (this) {
    UploadOption.OFF -> "off"
    UploadOption.WIFI -> "wifi"
    UploadOption.WIFI_CELLULAR -> "wifi_cellular"
}

fun AutoTransferSettingsDto.toDomain(): AutoTransferSettingsModel {
    return AutoTransferSettingsModel(
        photos = photos.toUploadOption(),
        video = video.toUploadOption(),
        audio = audio.toUploadOption(),
        files = files.toUploadOption()
    )
}