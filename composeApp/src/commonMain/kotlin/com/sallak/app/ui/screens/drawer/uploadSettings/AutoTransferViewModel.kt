package com.sallak.app.ui.screens.drawer.uploadSettings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sallak.app.domain.background.UploadQueueMonitor
import com.sallak.app.domain.usecase.drawer.GetAutoTransferSettingsUseCase
import com.sallak.app.domain.usecase.drawer.UpdateAutoTransferSettingsUseCase
import com.sallak.app.utils.UploadOption
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AutoTransferViewModel(
    private val getSettingsUseCase: GetAutoTransferSettingsUseCase,
    private val updateSettingsUseCase: UpdateAutoTransferSettingsUseCase,
    private val uploadQueueMonitor: UploadQueueMonitor
) : ViewModel() {

    private val _uiState = MutableStateFlow(AutoTransferUiState())
    val uiState: StateFlow<AutoTransferUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            uploadQueueMonitor.uploads.collect { uploads ->
                _uiState.update { it.copy(uploads = uploads) }
            }
        }
    }

    fun loadSettings() {
        viewModelScope.launch {
            uploadQueueMonitor.refresh()

            _uiState.update { it.copy(isLoading = true) }

            val result = getSettingsUseCase()

            result.onSuccess { data ->
                _uiState.update {
                    it.copy(isLoading = false, settings = data)
                }
            }.onFailure {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun updateSetting(type: String, option: UploadOption) {

        val current = _uiState.value.settings ?: return

        val updated = when (type) {
            "photos" -> current.copy(photos = option)
            "video" -> current.copy(video = option)
            "audio" -> current.copy(audio = option)
            "files" -> current.copy(files = option)
            else -> current
        }

        _uiState.update { it.copy(settings = updated) }

        // 🔥 call API
        viewModelScope.launch {
            updateSettingsUseCase(updated)
        }
    }

    fun cancelUpload(id: String) {
        uploadQueueMonitor.cancelUpload(id)
    }
}
