package com.sallak.app.utils

expect object Logger {
    fun d(tag: String, message: String)
    fun e(tag: String, message: String)
}