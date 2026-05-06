package com.sallak.app.utils

import android.app.Activity

lateinit var activityProvider: () -> Activity?

actual fun closeApp() {
    activityProvider()?.finishAffinity()
}