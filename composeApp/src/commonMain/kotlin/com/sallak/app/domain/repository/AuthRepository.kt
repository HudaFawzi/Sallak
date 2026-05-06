package com.sallak.app.domain.repository

import com.sallak.app.domain.model.auth.LoginData
import com.sallak.app.domain.model.auth.RegisteredUserDomain

interface AuthRepository {
    suspend fun login(nationalId: String, countryCode: String, mobile: String, password: String): Result<LoginData>
    suspend fun logout(refreshToken: String): Result<Unit>
    suspend fun requestRegistrationOtp(countryCode: String, mobile: String): Result<Unit>
    suspend fun verifyRegistrationOtp(countryCode: String, mobile: String, otp: String): Result<String>
    suspend fun register(
        nationalId: String,
        countryCode: String,
        mobile: String,
        password: String,
        fullName: String,
        verificationId: String,
    ): Result<RegisteredUserDomain>
}
