package com.sallak.app.data.network.service.home

import com.sallak.app.data.network.dto.drawer.AutoTransferSettingsResponseDto
import com.sallak.app.data.network.dto.drawer.UpdateAutoTransferSettingsRequestDto
import com.sallak.app.data.network.dto.home.AlbumOptionsResponseDto
import com.sallak.app.data.network.dto.home.CreateAlbumRequestDto
import com.sallak.app.data.network.dto.home.CreateSectionRequestDto
import com.sallak.app.data.network.dto.home.AlbumSectionResponseDto
import com.sallak.app.data.network.dto.home.AllowSenderRequestDto
import com.sallak.app.data.network.dto.home.AllowSenderResponseDto
import com.sallak.app.data.network.dto.home.AllowedSendersResponseDto
import com.sallak.app.data.network.dto.home.BatchFileResponseDto
import com.sallak.app.data.network.dto.home.DeleteAllowedSenderResponseDto
import com.sallak.app.data.network.dto.home.DeleteFilesDataDto
import com.sallak.app.data.network.dto.home.EnableSenderRequestDto
import com.sallak.app.data.network.dto.home.EnableSenderResponseDto
import com.sallak.app.data.network.dto.home.FileResponseDto
import com.sallak.app.data.network.dto.home.FilesResponseDto
import com.sallak.app.data.network.dto.home.LibraryResponseDto
import com.sallak.app.data.network.dto.home.ProfileResponseDto
import com.sallak.app.data.network.dto.home.RenameRequestDto
import com.sallak.app.data.network.dto.home.RestoreFilesResponseDto
import com.sallak.app.data.network.dto.home.SectionsAlbumsListDto
import com.sallak.app.data.network.dto.home.ShareRequestDto
import io.github.vinceglb.filekit.PlatformFile

internal interface HomeApiService {
    suspend fun userProfile(): ProfileResponseDto
    suspend fun createSection(request: CreateSectionRequestDto): AlbumSectionResponseDto?
    suspend fun createAlbum(request: CreateAlbumRequestDto): AlbumSectionResponseDto?
    suspend fun allSectionsAlbumsUseCase(): SectionsAlbumsListDto
    suspend fun deleteAlbum(albumId: String): String?
    suspend fun deleteSection(sectionId: String): String?
    suspend fun renameAlbum(albumId: String, request: RenameRequestDto): AlbumSectionResponseDto
    suspend fun renameSection(sectionId: String, request: RenameRequestDto): AlbumSectionResponseDto
    suspend fun getLibrary(folderId: String, page: Int, limit: Int): LibraryResponseDto
    suspend fun getFiles(page: Int, limit: Int): FilesResponseDto

    suspend fun uploadFile(
        albumId: String,
        files: List<PlatformFile>,
    ): BatchFileResponseDto

    suspend fun downloadFile(fileId: String): ByteArray
    suspend fun deleteFile(fileId: String)
    suspend fun renameFile(fileId: String, body: Map<String, String>): FileResponseDto
    suspend fun moveFile(fileId: String, body: Map<String, String?>): FileResponseDto
    suspend fun getAlbumOptions(): AlbumOptionsResponseDto
    suspend fun duplicateFile(fileId: String, body: Map<String, String>): FileResponseDto

    suspend fun getTrashFiles(page: Int, limit: Int): LibraryResponseDto
    suspend fun deleteFiles(ids: List<String>): DeleteFilesDataDto
    suspend fun restoreTrashFiles(ids: List<String>): RestoreFilesResponseDto

    suspend fun getAllowedSenders(): AllowedSendersResponseDto
    suspend fun allowSender(request: AllowSenderRequestDto)
    suspend fun deleteAllowedSender(allowedUserId: Int): DeleteAllowedSenderResponseDto
    suspend fun toggleSender(
        allowedUserId: Int,
        request: EnableSenderRequestDto
    ): EnableSenderResponseDto

    suspend fun getAutoTransferSettings(): AutoTransferSettingsResponseDto
    suspend fun updateAutoTransferSettings(
        request: UpdateAutoTransferSettingsRequestDto
    ): AutoTransferSettingsResponseDto

    suspend fun shareFiles(request: ShareRequestDto)
}