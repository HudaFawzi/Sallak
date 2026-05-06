package com.sallak.app.di

import com.sallak.app.data.local.preferences.AppPreferencesDataSource
import com.sallak.app.data.local.preferences.AppPreferencesDataSourceImpl
import com.sallak.app.data.repository.AuthRepositoryImpl
import com.sallak.app.data.repository.BackgroundUploadRepositoryImpl
import com.sallak.app.data.repository.HomeRepositoryImpl
import com.sallak.app.domain.repository.AuthRepository
import com.sallak.app.domain.repository.BackgroundUploadRepository
import com.sallak.app.domain.repository.HomeRepository
import org.koin.dsl.module

val dataModule = module {

    // App preferences (tokens, user data, settings) — DataStore<Preferences> provided by the platform module
    single<AppPreferencesDataSource> { AppPreferencesDataSourceImpl(get()) }

    // Repository implementations
    single<AuthRepository> { AuthRepositoryImpl(get(), get()) }
    single<HomeRepository> { HomeRepositoryImpl(get(), get()) }
    single<BackgroundUploadRepository> { BackgroundUploadRepositoryImpl(get(), get()) }
}
