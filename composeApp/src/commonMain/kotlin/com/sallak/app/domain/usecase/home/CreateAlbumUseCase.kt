package com.sallak.app.domain.usecase.home

import com.sallak.app.domain.repository.HomeRepository

class CreateAlbumUseCase(private val homeRepository: HomeRepository) {

    suspend operator fun invoke(
        name: String,
        description: String,
        parentId: String,
    ): Result<Unit> = homeRepository.createAlbum(name, description, parentId)
}
