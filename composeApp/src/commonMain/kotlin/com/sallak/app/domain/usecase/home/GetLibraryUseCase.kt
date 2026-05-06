package com.sallak.app.domain.usecase.home

import com.sallak.app.domain.repository.HomeRepository

class GetLibraryUseCase(
    private val repository: HomeRepository
) {
    suspend operator fun invoke(folderId: String, page: Int, limit: Int) =
        repository.getLibrary(folderId, page, limit)
}