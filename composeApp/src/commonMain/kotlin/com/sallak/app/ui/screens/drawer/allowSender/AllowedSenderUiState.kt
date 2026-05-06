package com.sallak.app.ui.screens.drawer.allowSender

import com.sallak.app.data.model.Country
import com.sallak.app.domain.model.drawer.AllowedSenderModel

data class AllowedSenderUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val senders: List<AllowedSenderModel> = emptyList(),
    val showDialog: Boolean = false,

    val countries: List<Country> = emptyList(),
    val selectedCountry: Country? = null,
    val showCountryPicker: Boolean = false,
)