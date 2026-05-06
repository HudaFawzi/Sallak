package com.sallak.app.domain.model.drawer

import com.sallak.app.utils.UploadOption

data class AutoTransferSettingsModel(
    val photos: UploadOption,
    val video: UploadOption,
    val audio: UploadOption,
    val files: UploadOption
)