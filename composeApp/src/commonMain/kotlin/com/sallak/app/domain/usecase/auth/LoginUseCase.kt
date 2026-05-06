package com.sallak.app.domain.usecase.auth

import com.sallak.app.domain.model.auth.LoginData
import com.sallak.app.domain.repository.AuthRepository

class LoginUseCase(private val authRepository: AuthRepository) {

    suspend operator fun invoke(
        nationalId: String,
        countryCode: String,
        mobile: String,
        password: String,
    ): Result<LoginData> = authRepository.login(
        nationalId = nationalId,
        countryCode = countryCode,
        mobile = mobile,
        password = password,
    )
}
