package com.sallak.app.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@Serializable
data class Country(
    @SerialName("name") val name: String,
    @SerialName("name_ar") val nameArabic: String,
    @SerialName("flag") val flag: String,
    @SerialName("code") val code: String,
    @SerialName("dial_code") val dialCode: String
) {
    companion object {
        val DEFAULT = Country(
            name = "Oman",
            nameArabic = "سلطنة عُمَان",
            flag = "🇴🇲",
            code = "OM",
            dialCode = "+968"
        )
    }
}
