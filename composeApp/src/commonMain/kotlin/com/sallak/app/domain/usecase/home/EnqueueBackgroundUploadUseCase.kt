package com.sallak.app.domain.usecase.home

import com.sallak.app.domain.repository.BackgroundUploadRepository
import io.github.vinceglb.filekit.PlatformFile

class EnqueueBackgroundUploadUseCase(
    private val repository: BackgroundUploadRepository
) {
    suspend operator fun invoke(
        albumId: String, files: List<PlatformFile>
    ) = repository.enqueueUpload(albumId, files)
}
