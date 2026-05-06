package com.sallak.app.domain.usecase.home

import com.sallak.app.domain.repository.HomeRepository

class DownloadFileUseCase(private val repository: HomeRepository) {
    suspend operator fun invoke(fileId: String) =
        repository.downloadFile(fileId)
}

class DeleteFileUseCase(private val repository: HomeRepository) {
    suspend operator fun invoke(fileId: String) =
        repository.deleteFile(fileId)
}

class RenameFileUseCase(private val repository: HomeRepository) {
    suspend operator fun invoke(fileId: String, newName: String) =
        repository.renameFile(fileId, newName)
}

class MoveFileUseCase(private val repository: HomeRepository) {
    suspend operator fun invoke(fileId: String, folderId: String?) =
        repository.moveFile(fileId, folderId)
}

class DuplicateFileUseCase(private val repository: HomeRepository) {
    suspend operator fun invoke(fileId: String, albumId: String?) =
        repository.duplicateFile(fileId, albumId)
}

class ShareFileUseCase(private val repository: HomeRepository) {
    suspend operator fun invoke(
        fileId: String,
        countryCode: String,
        mobile: String
    ) = repository.shareFile(fileId, countryCode, mobile)
}