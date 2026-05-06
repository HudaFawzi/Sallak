package com.sallak.app.domain.usecase.home

import com.sallak.app.data.network.dto.home.RenameRequestDto
import com.sallak.app.domain.repository.HomeRepository

class RenameAlbumUseCase(
    private val homeRepository: HomeRepository
) {
    suspend operator fun invoke(
        albumId: String,
        name: String
    ): Result<Unit> = homeRepository.renameAlbum(
        albumId = albumId,
        request = RenameRequestDto(name, "")
    )
}