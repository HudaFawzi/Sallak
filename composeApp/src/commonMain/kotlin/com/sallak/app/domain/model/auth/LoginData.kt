package com.sallak.app.domain.model.auth

data class LoginData(
    val accessToken: String,
    val refreshToken: String,
    val user: UserDomain,
)

data class UserDomain(
    val id: Int,
    val nationalId: String,
    val mobile: String,
    val email: String?,
    val isActive: Boolean,
    val registrationCompleted: Boolean,
)
