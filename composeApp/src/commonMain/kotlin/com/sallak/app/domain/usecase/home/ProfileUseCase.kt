package com.sallak.app.domain.usecase.home

import com.sallak.app.domain.model.home.ProfileModel
import com.sallak.app.domain.repository.HomeRepository

class ProfileUseCase(private val homeRepository: HomeRepository) {

    suspend operator fun invoke(): Result<ProfileModel> =
        homeRepository.userProfile()
}