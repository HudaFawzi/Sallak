package com.sallak.app.domain.usecase.home

import com.sallak.app.domain.repository.HomeRepository

class CreateSectionUseCase(private val homeRepository: HomeRepository) {

    suspend operator fun invoke(
        name: String,
        description: String
    ): Result<Unit> = homeRepository.createSection(name, description)
}
