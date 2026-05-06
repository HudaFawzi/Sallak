package com.sallak.app.utils

enum class LANGUAGE(val lang: String) {
    ARABIC("AR"), ENGLISH("EN")
}

fun String.isArabic(): Boolean {
    return this.equals(LANGUAGE.ARABIC.lang, ignoreCase = true)
}

enum class AllowedSenderStatus {
    PENDING,
    ACTIVE,
    REJECTED
}

enum class UploadOption {
    OFF,
    WIFI,
    WIFI_CELLULAR
}
