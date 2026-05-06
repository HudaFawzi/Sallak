package com.sallak.app.domain.model.auth

data class RegisteredUserDomain(
    val id: Int,
    val nationalId: String,
    val mobile: String,
    val isActive: Boolean,
    val registrationCompleted: Boolean,
)
