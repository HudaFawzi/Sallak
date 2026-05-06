package com.sallak.app.domain.usecase.home

import com.sallak.app.domain.model.home.SectionsAlbumsListModel
import com.sallak.app.domain.repository.HomeRepository

class AllSectionsAlbumsUseCase(private val homeRepository: HomeRepository) {

    suspend operator fun invoke(): Result<SectionsAlbumsListModel> = homeRepository.allSectionsAlbumsUseCase()
}
