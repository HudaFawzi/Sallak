package com.sallak.app.domain.model.home

sealed class LibraryAction {

    data class Add(val files: List<FileModel>) : LibraryAction()

    data class Delete(val id: String) : LibraryAction()

    data class Duplicate(val file: FileModel) : LibraryAction()

    data class UpdateFile(val file: FileModel) : LibraryAction()

    data class DeleteBySection(val sectionId: String) : LibraryAction()

    data class DeleteByAlbum(val albumId: String) : LibraryAction()

    data class Restore(val files: List<FileModel>) : LibraryAction()

    data class Rename(val id: String, val newName: String) : LibraryAction()
}