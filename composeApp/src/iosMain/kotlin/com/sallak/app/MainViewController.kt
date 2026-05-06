package com.sallak.app

import androidx.compose.ui.window.ComposeUIViewController
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.sallak.app.data.background.IosBackgroundUploader
import com.sallak.app.data.background.IosUploadQueue
import com.sallak.app.data.local.preferences.APP_DATASTORE_FILE_NAME
import com.sallak.app.data.local.preferences.createAppDataStore
import com.sallak.app.di.initKoin
import com.sallak.app.domain.background.BackgroundUploader
import com.sallak.app.domain.background.UploadQueueMonitor
import kotlinx.cinterop.ExperimentalForeignApi
import org.koin.dsl.module
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSURL
import platform.Foundation.NSUserDomainMask

fun MainViewController() = ComposeUIViewController {
    App()
}

// Called from iOSApp.swift once
fun initIOSKoin() {
    initKoin(
        module {
            single<DataStore<Preferences>> {
                createAppDataStore { getDocumentDirectoryPath() }
            }
            single<BackgroundUploader> {
                IosBackgroundUploader()
            }
            single<UploadQueueMonitor> {
                IosUploadQueue
            }
        })
}

@OptIn(ExperimentalForeignApi::class)
private fun getDocumentDirectoryPath(): String {
    val docDir =
        NSFileManager.defaultManager.URLsForDirectory(NSDocumentDirectory, NSUserDomainMask)
            .firstOrNull()?.let { it as? NSURL }?.path ?: ""
    return "$docDir/$APP_DATASTORE_FILE_NAME"
}
