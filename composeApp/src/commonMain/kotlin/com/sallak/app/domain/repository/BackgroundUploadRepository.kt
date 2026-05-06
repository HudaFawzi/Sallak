package com.sallak.app.domain.repository

import com.sallak.app.domain.background.BackgroundUpload
import io.github.vinceglb.filekit.PlatformFile

interface BackgroundUploadRepository {
    suspend fun enqueueUpload(
        albumId: String, files: List<PlatformFile>
    ): Result<List<BackgroundUpload>>
}
