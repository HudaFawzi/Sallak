package com.sallak.app.di

import org.koin.core.context.startKoin
import org.koin.core.module.Module

/**
 * Bootstraps Koin.
 *
 * Call once — from [SallakApp.onCreate] on Android and [MainViewController] on iOS.
 * Pass a platform-specific [platformModules] list that at minimum provides
 * a `DataStore<Preferences>` binding for token storage.
 */
fun initKoin(vararg platformModules: Module) {
    runCatching {
        startKoin {
            modules(
                networkModule,
                dataModule,
                domainModule,
                presentationModule,
                *platformModules,
            )
        }
    }
}
