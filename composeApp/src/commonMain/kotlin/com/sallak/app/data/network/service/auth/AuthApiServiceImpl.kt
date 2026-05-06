package com.sallak.app.data.network.service.auth

import com.sallak.app.data.network.dto.ApiResponse
import com.sallak.app.data.network.dto.auth.LoginRequestDto
import com.sallak.app.data.network.dto.auth.LoginResponseDto
import com.sallak.app.data.network.dto.auth.LogoutRequestDto
import com.sallak.app.data.network.dto.auth.LogoutResponseDto
import com.sallak.app.data.network.dto.auth.RefreshRequestDto
import com.sallak.app.data.network.dto.auth.RefreshTokenResponseDto
import com.sallak.app.data.network.dto.auth.RegisterRequestDto
import com.sallak.app.data.network.dto.auth.RegisterResponseDto
import com.sallak.app.data.network.dto.auth.RequestOtpRequestDto
import com.sallak.app.data.network.dto.auth.RequestOtpResponseDto
import com.sallak.app.data.network.dto.auth.VerifyOtpRequestDto
import com.sallak.app.data.network.dto.auth.VerifyOtpResponseDto
import com.sallak.app.data.network.dto.unwrapNullableOrThrow
import com.sallak.app.data.network.dto.unwrapOrThrow
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

internal class AuthApiServiceImpl(private val httpClient: HttpClient) : AuthApiService {

    override suspend fun login(request: LoginRequestDto): LoginResponseDto =
        httpClient.post("api/auth/login") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body<ApiResponse<LoginResponseDto>>().unwrapOrThrow()

    override suspend fun refresh(request: RefreshRequestDto): RefreshTokenResponseDto =
        httpClient.post("api/auth/refresh") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body<ApiResponse<RefreshTokenResponseDto>>().unwrapOrThrow()

    override suspend fun logout(request: LogoutRequestDto): LogoutResponseDto? =
        httpClient.post("api/auth/logout") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body<ApiResponse<LogoutResponseDto>>().unwrapNullableOrThrow()

    override suspend fun requestRegistrationOtp(request: RequestOtpRequestDto): RequestOtpResponseDto =
        httpClient.post("api/auth/request-registration-otp") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body<ApiResponse<RequestOtpResponseDto>>().unwrapOrThrow()

    override suspend fun verifyRegistrationOtp(request: VerifyOtpRequestDto): VerifyOtpResponseDto =
        httpClient.post("api/auth/verify-registration-otp") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body<ApiResponse<VerifyOtpResponseDto>>().unwrapOrThrow()

    override suspend fun register(request: RegisterRequestDto): RegisterResponseDto =
        httpClient.post("api/auth/register") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body<ApiResponse<RegisterResponseDto>>().unwrapOrThrow()
}
