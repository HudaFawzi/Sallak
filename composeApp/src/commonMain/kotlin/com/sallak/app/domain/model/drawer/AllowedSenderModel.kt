package com.sallak.app.domain.model.drawer

data class AllowedSenderModel(
    val id: String,
    val userId: Int,
    val countryCode: String,
    val mobile: String,
    val fullMobile: String,
    val status: String,
    val contactName: String,
    val requestedByOther: Boolean,
    val isEnabled: Boolean
)