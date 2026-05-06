package com.sallak.app.domain.usecase.auth

import com.sallak.app.domain.repository.AuthRepository

class VerifyRegistrationOtpUseCase(private val authRepository: AuthRepository) {

    suspend operator fun invoke(countryCode: String, mobile: String, otp: String): Result<String> =
        authRepository.verifyRegistrationOtp(countryCode, mobile, otp)
}
