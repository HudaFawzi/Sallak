package com.sallak.app.utils

import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSSelectorFromString
import platform.UIKit.UIApplication

@OptIn(ExperimentalForeignApi::class)
actual fun closeApp() {
    UIApplication.sharedApplication.performSelector(
        NSSelectorFromString("suspend")
    )
}