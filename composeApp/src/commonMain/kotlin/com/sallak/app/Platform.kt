package com.sallak.app

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform