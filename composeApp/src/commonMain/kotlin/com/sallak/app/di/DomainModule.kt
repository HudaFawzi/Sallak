package com.sallak.app.di

import com.sallak.app.domain.usecase.auth.LoginUseCase
import com.sallak.app.domain.usecase.auth.LogoutUseCase
import com.sallak.app.domain.usecase.auth.RegisterUseCase
import com.sallak.app.domain.usecase.auth.RequestRegistrationOtpUseCase
import com.sallak.app.domain.usecase.auth.VerifyRegistrationOtpUseCase
import com.sallak.app.domain.usecase.drawer.AllowSenderUseCase
import com.sallak.app.domain.usecase.drawer.DeleteAllowedSenderUseCase
import com.sallak.app.domain.usecase.drawer.GetAllowedSendersUseCase
import com.sallak.app.domain.usecase.drawer.GetAutoTransferSettingsUseCase
import com.sallak.app.domain.usecase.drawer.ToggleSenderUseCase
import com.sallak.app.domain.usecase.drawer.UpdateAutoTransferSettingsUseCase
import com.sallak.app.domain.usecase.home.AllSectionsAlbumsUseCase
import com.sallak.app.domain.usecase.home.CreateAlbumUseCase
import com.sallak.app.domain.usecase.home.CreateSectionUseCase
import com.sallak.app.domain.usecase.home.DeleteAlbumUseCase
import com.sallak.app.domain.usecase.home.DeleteFileUseCase
import com.sallak.app.domain.usecase.home.DeleteFilesUseCase
import com.sallak.app.domain.usecase.home.DeleteSectionUseCase
import com.sallak.app.domain.usecase.home.DownloadFileUseCase
import com.sallak.app.domain.usecase.home.DuplicateFileUseCase
import com.sallak.app.domain.usecase.home.EnqueueBackgroundUploadUseCase
import com.sallak.app.domain.usecase.home.GetAlbumOptionsUseCase
import com.sallak.app.domain.usecase.home.GetFilesUseCase
import com.sallak.app.domain.usecase.home.GetLibraryUseCase
import com.sallak.app.domain.usecase.home.GetTrashFilesUseCase
import com.sallak.app.domain.usecase.home.MoveFileUseCase
import com.sallak.app.domain.usecase.home.ProfileUseCase
import com.sallak.app.domain.usecase.home.RenameAlbumUseCase
import com.sallak.app.domain.usecase.home.RenameFileUseCase
import com.sallak.app.domain.usecase.home.RenameSectionUseCase
import com.sallak.app.domain.usecase.home.RestoreFilesUseCase
import com.sallak.app.domain.usecase.home.ShareFileUseCase
import com.sallak.app.domain.usecase.home.UploadFileUseCase
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val domainModule = module {
    factoryOf(::LoginUseCase)
    factoryOf(::LogoutUseCase)
    factoryOf(::RequestRegistrationOtpUseCase)
    factoryOf(::VerifyRegistrationOtpUseCase)
    factoryOf(::RegisterUseCase)
    factoryOf(::ProfileUseCase)
    factoryOf(::CreateSectionUseCase)
    factoryOf(::CreateAlbumUseCase)
    factoryOf(::AllSectionsAlbumsUseCase)
    factoryOf(::RenameAlbumUseCase)
    factoryOf(::RenameSectionUseCase)
    factoryOf(::DeleteAlbumUseCase)
    factoryOf(::DeleteSectionUseCase)
    factoryOf(::GetLibraryUseCase)
    factoryOf(::GetFilesUseCase)
    factoryOf(::EnqueueBackgroundUploadUseCase)
    factoryOf(::UploadFileUseCase)
    factoryOf(::DownloadFileUseCase)
    factoryOf(::DeleteFileUseCase)
    factoryOf(::RenameFileUseCase)
    factoryOf(::MoveFileUseCase)
    factoryOf(::GetAlbumOptionsUseCase)
    factoryOf(::DuplicateFileUseCase)
    factoryOf(::GetTrashFilesUseCase)
    factoryOf(::DeleteFilesUseCase)
    factoryOf(::RestoreFilesUseCase)
    factoryOf(::AllowSenderUseCase)
    factoryOf(::GetAllowedSendersUseCase)
    factoryOf(::DeleteAllowedSenderUseCase)
    factoryOf(::ToggleSenderUseCase)
    factoryOf(::GetAutoTransferSettingsUseCase)
    factoryOf(::UpdateAutoTransferSettingsUseCase)
    factoryOf(::ShareFileUseCase)
}
