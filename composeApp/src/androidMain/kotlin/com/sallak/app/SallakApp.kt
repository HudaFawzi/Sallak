package com.sallak.app

import android.app.Application
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.sallak.app.data.background.AndroidBackgroundUploader
import com.sallak.app.data.background.AndroidUploadQueueMonitor
import com.sallak.app.data.local.preferences.APP_DATASTORE_FILE_NAME
import com.sallak.app.data.local.preferences.createAppDataStore
import com.sallak.app.di.initKoin
import com.sallak.app.domain.background.BackgroundUploader
import com.sallak.app.domain.background.UploadQueueMonitor
import org.koin.dsl.module

class SallakApp : Application() {
    override fun onCreate() {
        super.onCreate()
        val context = this
        initKoin(
            module {
                single<DataStore<Preferences>> {
                    createAppDataStore {
                        context.filesDir.resolve(APP_DATASTORE_FILE_NAME).absolutePath
                    }
                }

                single<BackgroundUploader> {
                    AndroidBackgroundUploader(context)
                }

                single<UploadQueueMonitor> {
                    AndroidUploadQueueMonitor(context)
                }
            })
    }
}
