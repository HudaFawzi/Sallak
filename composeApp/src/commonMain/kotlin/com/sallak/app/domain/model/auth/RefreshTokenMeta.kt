package com.sallak.app.domain.model.auth

data class RefreshTokenMeta (
    val expiresIn: Int,
    val expiresAt: String,
    val tokenType: String
)

data class RefreshTokenModel(
    val accessToken: String,
    val tokenMeta: RefreshTokenMeta
)