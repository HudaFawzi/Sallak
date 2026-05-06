package com.sallak.app.data.network.service.auth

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

internal interface AuthApiService {
    suspend fun login(request: LoginRequestDto): LoginResponseDto
    suspend fun refresh(request: RefreshRequestDto): RefreshTokenResponseDto
    suspend fun logout(request: LogoutRequestDto): LogoutResponseDto?
    suspend fun requestRegistrationOtp(request: RequestOtpRequestDto): RequestOtpResponseDto
    suspend fun verifyRegistrationOtp(request: VerifyOtpRequestDto): VerifyOtpResponseDto
    suspend fun register(request: RegisterRequestDto): RegisterResponseDto
}
