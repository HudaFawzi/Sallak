package com.sallak.app.domain.usecase.home

import com.sallak.app.domain.repository.HomeRepository

class GetTrashFilesUseCase(
    private val repository: HomeRepository
) {
    suspend operator fun invoke(page: Int, limit: Int) =
        repository.getTrashFiles(page, limit)
}

class DeleteFilesUseCase(
    private val repository: HomeRepository
) {
    suspend operator fun invoke(ids: List<String>) =
        repository.deleteFiles(ids)
}

class RestoreFilesUseCase(
    private val repository: HomeRepository
) {
    suspend operator fun invoke(ids: List<String>) =
        repository.restoreFiles(ids)
}