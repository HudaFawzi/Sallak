package com.sallak.app.data.repository

import com.sallak.app.data.local.preferences.AppPreferencesDataSource
import com.sallak.app.data.network.dto.auth.LoginRequestDto
import com.sallak.app.data.network.dto.auth.LogoutRequestDto
import com.sallak.app.data.network.dto.auth.RegisterRequestDto
import com.sallak.app.data.network.dto.auth.RequestOtpRequestDto
import com.sallak.app.data.network.dto.auth.VerifyOtpRequestDto
import com.sallak.app.data.network.dto.auth.toDomain
import com.sallak.app.data.network.error.NetworkException
import com.sallak.app.data.network.error.safeApiCall
import com.sallak.app.data.network.service.auth.AuthApiService
import com.sallak.app.domain.error.DomainError
import com.sallak.app.domain.model.auth.LoginData
import com.sallak.app.domain.model.auth.RegisteredUserDomain
import com.sallak.app.domain.repository.AuthRepository

internal class AuthRepositoryImpl(
    private val authApiService: AuthApiService,
    private val preferences: AppPreferencesDataSource,
) : AuthRepository {

    override suspend fun login(
        nationalId: String,
        countryCode: String,
        mobile: String,
        password: String,
    ): Result<LoginData> = safeApiCall {
        val response = authApiService.login(
            LoginRequestDto(
                nationalId = nationalId,
                countryCode = countryCode,
                mobile = mobile,
                password = password,
            )
        )
        preferences.saveTokens(response.accessToken, response.refreshToken)
        response.toDomain()
    }.mapToDomainError()

    override suspend fun logout(refreshToken: String): Result<Unit> = safeApiCall {
        authApiService.logout(LogoutRequestDto(refreshToken = refreshToken))
        Unit
    }.mapToDomainError()

    override suspend fun requestRegistrationOtp(countryCode: String, mobile: String): Result<Unit> = safeApiCall {
        authApiService.requestRegistrationOtp(RequestOtpRequestDto(countryCode = countryCode, mobile = mobile))
        Unit
    }.mapToDomainError()

    override suspend fun verifyRegistrationOtp(countryCode: String, mobile: String, otp: String): Result<String> = safeApiCall {
        authApiService.verifyRegistrationOtp(
            VerifyOtpRequestDto(countryCode = countryCode, mobile = mobile, otp = otp)
        ).verificationId
    }.mapToDomainError()

    override suspend fun register(
        nationalId: String,
        countryCode: String,
        mobile: String,
        password: String,
        fullName: String,
        verificationId: String,
    ): Result<RegisteredUserDomain> = safeApiCall {
        authApiService.register(
            RegisterRequestDto(
                nationalId = nationalId,
                countryCode = countryCode,
                mobile = mobile,
                password = password,
                fullName = fullName,
                verificationId = verificationId,
            )
        ).user.toDomain()
    }.mapToDomainError()

    /**
     * Converts every [NetworkException] variant into a [DomainError] so that
     * the domain and presentation layers never import Ktor types.
     */
    private fun <T> Result<T>.mapToDomainError(): Result<T> {
        val error = exceptionOrNull() ?: return this
        val domainError: DomainError = when (error) {

            // Server returned success=false — use the server's own message directly
            is NetworkException.ApiException -> DomainError.ApiError(
                errorCode = error.errorCode,
                message = error.message,
            )

            // HTTP transport errors (non-2xx status)
            is NetworkException.HttpException -> when (error.statusCode) {
                401, 403 -> DomainError.AuthError(
                    "Invalid credentials. Please check your national ID, mobile, and password."
                )
                in 500..599 -> DomainError.NetworkError("Server error. Please try again later.")
                else -> DomainError.NetworkError(error.message)
            }

            is NetworkException.TimeoutException,
            is NetworkException.NoInternetException -> DomainError.ConnectionError()

            is DomainError -> error
            else -> DomainError.Unknown()
        }
        return Result.failure(domainError)
    }
}
