package com.sallak.app.domain.usecase.home

import com.sallak.app.domain.repository.HomeRepository

class DeleteSectionUseCase(private val homeRepository: HomeRepository) {

    suspend operator fun invoke(
        sectionId: String
    ): Result<Unit> = homeRepository.deleteSection(
        sectionId = sectionId
    )
}