package com.sallak.app.ui.screens.drawer.uploadSettings

import com.sallak.app.domain.model.drawer.AutoTransferSettingsModel

data class AutoTransferUiState(
    val isLoading: Boolean = false,
    val settings: AutoTransferSettingsModel? = null
)