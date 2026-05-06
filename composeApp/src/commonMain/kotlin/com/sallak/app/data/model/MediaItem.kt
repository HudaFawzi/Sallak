package com.sallak.app.data.model

data class MediaItem(
    val id: String,
    val url: String,
    val type: MediaType,
)

enum class MediaType { IMAGE, VIDEO, FILE }