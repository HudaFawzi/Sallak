package com.sallak.app.domain.usecase.auth

import com.sallak.app.domain.repository.AuthRepository

class RequestRegistrationOtpUseCase(private val authRepository: AuthRepository) {

    suspend operator fun invoke(countryCode: String, mobile: String): Result<Unit> =
        authRepository.requestRegistrationOtp(countryCode, mobile)
}
