package com.sallak.app.domain.usecase.home

import com.sallak.app.domain.repository.HomeRepository

class GetFilesUseCase(
    private val repository: HomeRepository
) {
    suspend operator fun invoke(page: Int, limit: Int) =
        repository.getFiles(page, limit)
}