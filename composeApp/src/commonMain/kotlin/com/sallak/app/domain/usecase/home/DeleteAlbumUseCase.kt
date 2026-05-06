package com.sallak.app.domain.usecase.home

import com.sallak.app.domain.repository.HomeRepository

class DeleteAlbumUseCase(private val homeRepository: HomeRepository) {

    suspend operator fun invoke(
        albumId: String
    ): Result<Unit> = homeRepository.deleteAlbum(
        albumId = albumId
    )
}