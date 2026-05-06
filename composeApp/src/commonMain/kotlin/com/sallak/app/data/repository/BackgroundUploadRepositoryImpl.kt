package com.sallak.app.data.repository

import com.sallak.app.data.local.preferences.AppPreferencesDataSource
import com.sallak.app.data.network.config.NetworkConfig
import com.sallak.app.domain.background.BackgroundUpload
import com.sallak.app.domain.background.BackgroundUploader
import com.sallak.app.domain.background.UploadMeta
import com.sallak.app.domain.repository.BackgroundUploadRepository
import io.github.vinceglb.filekit.PlatformFile

internal class BackgroundUploadRepositoryImpl(
    private val backgroundUploader: BackgroundUploader,
    private val preferences: AppPreferencesDataSource
) : BackgroundUploadRepository {

    override suspend fun enqueueUpload(
        albumId: String, files: List<PlatformFile>
    ): Result<List<BackgroundUpload>> = runCatching {
        backgroundUploader.enqueueUpload(
            files = files, metadata = UploadMeta(
                albumId = albumId,
                baseUrl = NetworkConfig.BASE_URL,
                uploadPath = NetworkConfig.UPLOAD_PATH,
                accessToken = preferences.getAccessToken()
            )
        )
    }
}
