package com.sallak.app.domain.usecase.auth

import com.sallak.app.domain.model.auth.RegisteredUserDomain
import com.sallak.app.domain.repository.AuthRepository

class RegisterUseCase(private val authRepository: AuthRepository) {

    suspend operator fun invoke(
        nationalId: String,
        countryCode: String,
        mobile: String,
        password: String,
        fullName: String,
        verificationId: String,
    ): Result<RegisteredUserDomain> = authRepository.register(
        nationalId = nationalId,
        countryCode = countryCode,
        mobile = mobile,
        password = password,
        fullName = fullName,
        verificationId = verificationId,
    )
}
