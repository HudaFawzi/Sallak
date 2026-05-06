package com.sallak.app.domain.model.home

data class FileModel(
    val id: String,
    val mimeType: String,
    val name: String,
    val originalName: String,
    val extension: String,
    val uploadedAt: String,
    val displayLink: String,
    val sectionId: String,
    val albumId: String,
    val albumName: String,
    val blurHash: String,
)