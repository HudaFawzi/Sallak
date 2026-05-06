package com.sallak.app.domain.background

import io.github.vinceglb.filekit.PlatformFile

interface BackgroundUploader {
    suspend fun enqueueUpload(
        files: List<PlatformFile>, metadata: UploadMeta
    ): List<BackgroundUpload>
}

data class UploadMeta(
    val albumId: String, val baseUrl: String, val uploadPath: String, val accessToken: String?
) {
    val uploadUrl: String
        get() = baseUrl.trimEnd('/') + "/" + uploadPath.trimStart('/')
}

data class BackgroundUpload(
    val id: String, val fileName: String
)
