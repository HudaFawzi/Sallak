package com.sallak.app.ui.screens.drawer.allowSender

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sallak.app.data.model.Country
import com.sallak.app.domain.usecase.drawer.AllowSenderUseCase
import com.sallak.app.domain.usecase.drawer.DeleteAllowedSenderUseCase
import com.sallak.app.domain.usecase.drawer.GetAllowedSendersUseCase
import com.sallak.app.domain.usecase.drawer.ToggleSenderUseCase
import com.sallak.app.utils.CountryUtils
import com.sallak.app.utils.LANGUAGE
import com.sallak.app.utils.Logger
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AllowedSenderViewModel(
    private val getAllowedSendersUseCase: GetAllowedSendersUseCase,
    private val allowSenderUseCase: AllowSenderUseCase,
    private val deleteSenderUseCase: DeleteAllowedSenderUseCase,
    private val toggleSenderUseCase: ToggleSenderUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AllowedSenderUiState())
    val uiState: StateFlow<AllowedSenderUiState> = _uiState.asStateFlow()

    init {
        loadCountries()
    }

    fun languageCode() = LANGUAGE.ENGLISH.lang

    fun toggleDialog(toggle: Boolean) {
        _uiState.update {
            it.copy(showDialog = toggle)
        }
    }

    fun onToggleCountryPicker() {
        _uiState.update { it.copy(showCountryPicker = !it.showCountryPicker) }
    }

    fun onCountrySelected(country: Country) {
        _uiState.update { it.copy(selectedCountry = country, showCountryPicker = false) }
    }

    fun onDismissCountryPicker() {
        _uiState.update { it.copy(showCountryPicker = false) }
    }

    private fun loadCountries() {
        viewModelScope.launch {
            runCatching { CountryUtils.getCountries() }
                .onSuccess { countries ->
                    val defaultCountry = countries.find { it.code == "OM" }
                    _uiState.update { it.copy(countries = countries, selectedCountry = defaultCountry) }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(error = error.message) }
                }
        }
    }

    fun loadSenders() {
        viewModelScope.launch {

            _uiState.update { it.copy(isLoading = true) }

            runCatching {
                getAllowedSendersUseCase()
            }.onSuccess { response ->
                response.getOrNull()?.let { list ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            senders = list
                        )
                    }
                }
            }.onFailure {
                _uiState.update {
                    it.copy(isLoading = false)
                }
            }
        }
    }

    fun requestAllowSender(countryCode: String, mobile: String, name: String) {
        viewModelScope.launch {

            _uiState.update { it.copy(isLoading = true) }

            runCatching {
                Logger.d("", "API_DEBUG:: $countryCode, $mobile, $name")
                allowSenderUseCase(countryCode, mobile, name)
            }.onSuccess {
                Logger.d("", "API_DEBUG:: onSuccess")
                loadSenders()
            }.onFailure {
                Logger.d("", "API_DEBUG:: onFailure")
                _uiState.update {
                    it.copy(isLoading = false)
                }
            }
        }
    }

    fun deleteSender(allowedUserId: Int) {
        viewModelScope.launch {
            runCatching { deleteSenderUseCase(allowedUserId) }
            .onSuccess { result ->
                val deletedId = result.getOrNull() ?: 0
                _uiState.update {
                    it.copy(
                        senders = it.senders.filterNot { s ->
                            s.userId == deletedId
                        }
                    )
                }
            }
        }
    }

    fun toggleSender(allowedUserId: Int, isEnabled: Boolean) {

        // 🔥 instant UI update
        _uiState.update {
            it.copy(
                senders = it.senders.map { sender ->
                    if (sender.userId == allowedUserId) {
                        sender.copy(isEnabled = isEnabled)
                    } else sender
                }
            )
        }

        viewModelScope.launch {

            val result = toggleSenderUseCase(allowedUserId, isEnabled)

            result.onFailure {
                // ❗ rollback if API fails
                _uiState.update {
                    it.copy(
                        senders = it.senders.map { sender ->
                            if (sender.userId == allowedUserId) {
                                sender.copy(isEnabled = !isEnabled)
                            } else sender
                        }
                    )
                }
            }
        }
    }
}