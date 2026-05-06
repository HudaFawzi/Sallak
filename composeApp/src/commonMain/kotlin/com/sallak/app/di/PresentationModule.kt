package com.sallak.app.di

import com.sallak.app.ui.screens.drawer.allowSender.AllowedSenderViewModel
import com.sallak.app.ui.screens.auth.login.AppViewModel
import com.sallak.app.ui.screens.auth.login.LoginViewModel
import com.sallak.app.ui.screens.auth.register.RegisterViewModel
import com.sallak.app.ui.screens.drawer.uploadSettings.AutoTransferViewModel
import com.sallak.app.ui.screens.home.HomeViewModel
import com.sallak.app.ui.screens.imagePreview.ImagePreviewViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val presentationModule = module {
    factoryOf(::AppViewModel)
    factoryOf(::LoginViewModel)
    factoryOf(::RegisterViewModel)
    factoryOf(::HomeViewModel)
    factoryOf(::ImagePreviewViewModel)
    factoryOf(::AllowedSenderViewModel)
    factoryOf(::AutoTransferViewModel)
}
