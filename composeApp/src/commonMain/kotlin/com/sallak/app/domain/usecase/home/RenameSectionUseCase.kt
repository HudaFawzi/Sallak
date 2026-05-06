package com.sallak.app.domain.usecase.home

import com.sallak.app.data.network.dto.home.RenameRequestDto
import com.sallak.app.domain.repository.HomeRepository

class RenameSectionUseCase(
    private val homeRepository: HomeRepository
) {
    suspend operator fun invoke(
        sectionId: String,
        name: String
    ): Result<Unit> = homeRepository.renameSection(
        sectionId = sectionId,
        request = RenameRequestDto(name, "")
    )
}