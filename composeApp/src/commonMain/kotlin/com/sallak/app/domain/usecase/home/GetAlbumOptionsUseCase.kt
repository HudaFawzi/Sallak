package com.sallak.app.domain.usecase.home

import com.sallak.app.domain.model.home.AlbumMetaModel
import com.sallak.app.domain.repository.HomeRepository

class GetAlbumOptionsUseCase(
    private val repository: HomeRepository
) {
    suspend operator fun invoke(): Result<List<AlbumMetaModel>> {
        return repository.getAlbumOptions()
    }
}