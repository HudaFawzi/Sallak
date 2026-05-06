package com.sallak.app.domain.usecase.home

import com.sallak.app.domain.repository.HomeRepository
import io.github.vinceglb.filekit.PlatformFile

class UploadFileUseCase(
    private val repository: HomeRepository
) {
    suspend operator fun invoke(
        albumId: String,
        files: List<PlatformFile>,
    ) = repository.uploadFile(albumId, files)
}