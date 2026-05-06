package com.sallak.app.domain.usecase.drawer

import com.sallak.app.domain.repository.HomeRepository

class GetAllowedSendersUseCase(
    private val repository: HomeRepository
) {
    suspend operator fun invoke() = repository.getAllowedSenders()
}

class AllowSenderUseCase(
    private val repository: HomeRepository
) {
    suspend operator fun invoke(countryCode: String, mobile: String, name: String) =
        repository.allowSender(countryCode, mobile, name)
}

class DeleteAllowedSenderUseCase(
    private val repository: HomeRepository
) {
    suspend operator fun invoke(allowedUserId: Int) =
        repository.deleteAllowedSender(allowedUserId)
}

class ToggleSenderUseCase(
    private val repository: HomeRepository
) {
    suspend operator fun invoke(allowedUserId: Int, isEnabled: Boolean) =
        repository.toggleSender(allowedUserId, isEnabled)
}