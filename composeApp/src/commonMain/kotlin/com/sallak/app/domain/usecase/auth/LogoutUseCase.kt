package com.sallak.app.domain.usecase.auth

import com.sallak.app.domain.repository.AuthRepository

class LogoutUseCase(private val authRepository: AuthRepository) {

    suspend operator fun invoke(
        refreshToken: String
    ): Result<Unit> = authRepository.logout(
        refreshToken = refreshToken
    )
}
