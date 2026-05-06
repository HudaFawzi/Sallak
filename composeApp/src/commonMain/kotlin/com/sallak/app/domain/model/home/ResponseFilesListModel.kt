package com.sallak.app.domain.model.home

data class ResponseFilesListModel(
    val files: List<FileModel>,
    val recentFiles: List<FileModel>,
    val page: Int,
    val totalPages: Int
)