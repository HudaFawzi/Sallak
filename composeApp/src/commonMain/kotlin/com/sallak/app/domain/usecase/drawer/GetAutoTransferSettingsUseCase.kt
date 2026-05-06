package com.sallak.app.domain.usecase.drawer

import com.sallak.app.domain.model.drawer.AutoTransferSettingsModel
import com.sallak.app.domain.repository.HomeRepository

class GetAutoTransferSettingsUseCase(
    private val repository: HomeRepository
) {
    suspend operator fun invoke() = repository.getSettings()
}

class UpdateAutoTransferSettingsUseCase(
    private val repository: HomeRepository
) {
    suspend operator fun invoke(settings: AutoTransferSettingsModel) =
        repository.updateSettings(settings)
}