package com.sallak.app.domain.model.imagePreview

import com.sallak.app.domain.model.home.FileModel

sealed class ImagePreviewEvent {
    data class RenameSuccess(val id: String, val name: String) : ImagePreviewEvent()
    data class DeleteSuccess(val deletedId: String) : ImagePreviewEvent()
    data class DuplicateSuccess(val file: FileModel) : ImagePreviewEvent()
}