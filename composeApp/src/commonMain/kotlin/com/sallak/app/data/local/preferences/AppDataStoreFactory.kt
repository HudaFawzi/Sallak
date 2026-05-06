package com.sallak.app.data.local.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import okio.Path.Companion.toPath

/** File name used on both Android and iOS. */
const val APP_DATASTORE_FILE_NAME = "sallak_preferences.preferences_pb"

/**
 * Creates the single shared [DataStore] instance.
 * [producePath] must return the full platform-specific file path.
 *
 * Android → `context.filesDir.resolve(APP_DATASTORE_FILE_NAME).absolutePath`
 * iOS     → `"$documentsDir/$APP_DATASTORE_FILE_NAME"`
 */
fun createAppDataStore(producePath: () -> String): DataStore<Preferences> =
    PreferenceDataStoreFactory.createWithPath(
        scope = CoroutineScope(Dispatchers.Default + SupervisorJob()),
        produceFile = { producePath().toPath() },
    )
