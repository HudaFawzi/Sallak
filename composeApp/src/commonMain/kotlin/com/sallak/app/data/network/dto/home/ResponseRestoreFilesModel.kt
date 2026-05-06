package com.sallak.app.data.network.dto.home

import com.sallak.app.domain.model.home.FileModel

data class ResponseRestoreFilesModel(
    val items: List<FileModel>
)