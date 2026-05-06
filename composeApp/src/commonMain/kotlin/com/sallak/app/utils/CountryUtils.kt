package com.sallak.app.utils

import com.sallak.app.data.model.Country
import sallak.composeapp.generated.resources.Res
import kotlinx.serialization.json.Json


object CountryUtils {
    private var cachedCountries: List<Country>? = null

    private val json = Json { ignoreUnknownKeys = true }

    suspend fun getCountries(): List<Country> {
        return cachedCountries ?: run {
            val bytes = Res.readBytes("files/country_dial_info.json")
            val jsonString = bytes.decodeToString()
            json.decodeFromString<List<Country>>(jsonString)
                .also { cachedCountries = it }
        }
    }
}