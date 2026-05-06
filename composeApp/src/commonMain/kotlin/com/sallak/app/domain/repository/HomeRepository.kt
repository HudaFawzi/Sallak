package com.sallak.app.domain.repository

import com.sallak.app.data.network.dto.home.RenameRequestDto
import com.sallak.app.data.network.dto.home.ResponseRestoreFilesModel
import com.sallak.app.domain.model.home.AlbumMetaModel
import com.sallak.app.domain.model.drawer.AllowedSenderModel
import com.sallak.app.domain.model.drawer.AutoTransferSettingsModel
import com.sallak.app.domain.model.home.ResponseFilesListModel
import com.sallak.app.domain.model.home.ProfileModel
import com.sallak.app.domain.model.home.ResponseBatchFileModel
import com.sallak.app.domain.model.home.ResponseFileModel
import com.sallak.app.domain.model.home.ResponseDeletedFilesModel
import com.sallak.app.domain.model.home.SectionsAlbumsListModel
import io.github.vinceglb.filekit.PlatformFile

interface HomeRepository {
    suspend fun userProfile(): Result<ProfileModel>

    // Album -> create section & album
    suspend fun createSection(name: String, description: String): Result<Unit>
    suspend fun createAlbum(name: String, description: String, parentId: String): Result<Unit>

    // Album -> get all sections & their albums list
    suspend fun allSectionsAlbumsUseCase(): Result<SectionsAlbumsListModel>

    // Album -> remove action for section & album
    suspend fun deleteAlbum(albumId: String): Result<Unit>
    suspend fun deleteSection(sectionId: String): Result<Unit>

    // Album -> rename action for section & album
    suspend fun renameAlbum(albumId: String, request: RenameRequestDto): Result<Unit>
    suspend fun renameSection(sectionId: String, request: RenameRequestDto): Result<Unit>

    // Library -> All images/videos from all albums
    suspend fun getLibrary(folderId: String, page: Int, limit: Int): Result<ResponseFilesListModel>

    // Files -> get all files
    suspend fun getFiles(page: Int, limit: Int): Result<ResponseFilesListModel>

    // Album -> upload direct image/video
    suspend fun uploadFile(
        albumId: String,
        files: List<PlatformFile>
    ): Result<ResponseBatchFileModel>

    suspend fun downloadFile(fileId: String): ByteArray

    suspend fun deleteFile(fileId: String)

    suspend fun renameFile(fileId: String, newName: String): Result<ResponseFileModel>

    suspend fun moveFile(fileId: String, folderId: String?): Result<ResponseFileModel>

    suspend fun getAlbumOptions(): Result<List<AlbumMetaModel>>

    suspend fun duplicateFile(fileId: String, albumId: String?): Result<ResponseFileModel>

    suspend fun getTrashFiles(page: Int, limit: Int): Result<ResponseFilesListModel>

    suspend fun deleteFiles(ids: List<String>): Result<ResponseDeletedFilesModel>

    suspend fun restoreFiles(ids: List<String>): Result<ResponseRestoreFilesModel>

    suspend fun getAllowedSenders(): Result<List<AllowedSenderModel>>

    suspend fun allowSender(countryCode: String, mobile: String, name: String): Result<Unit>

    suspend fun deleteAllowedSender(allowedUserId: Int): Result<Int>

    suspend fun toggleSender(allowedUserId: Int, isEnabled: Boolean): Result<AllowedSenderModel>

    suspend fun getSettings(): Result<AutoTransferSettingsModel>

    suspend fun updateSettings(
        settings: AutoTransferSettingsModel
    ): Result<AutoTransferSettingsModel>

    suspend fun shareFile(
        fileId: String,
        countryCode: String,
        mobile: String
    ): Result<Unit>
}