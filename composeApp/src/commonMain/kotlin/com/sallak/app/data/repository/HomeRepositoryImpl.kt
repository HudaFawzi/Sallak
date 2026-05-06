package com.sallak.app.data.repository

import com.sallak.app.data.local.preferences.AppPreferencesDataSource
import com.sallak.app.data.network.dto.drawer.UpdateAutoTransferSettingsRequestDto
import com.sallak.app.data.network.dto.drawer.toApi
import com.sallak.app.data.network.dto.drawer.toDomain
import com.sallak.app.data.network.dto.home.AllowSenderRequestDto
import com.sallak.app.data.network.dto.home.CreateAlbumRequestDto
import com.sallak.app.data.network.dto.home.CreateSectionRequestDto
import com.sallak.app.data.network.dto.home.EnableSenderRequestDto
import com.sallak.app.data.network.dto.home.RecipientDto
import com.sallak.app.data.network.dto.home.RenameRequestDto
import com.sallak.app.data.network.dto.home.ResponseRestoreFilesModel
import com.sallak.app.data.network.dto.home.ShareRequestDto
import com.sallak.app.data.network.dto.home.toDomain
import com.sallak.app.data.network.error.NetworkException
import com.sallak.app.data.network.error.safeApiCall
import com.sallak.app.data.network.service.home.HomeApiService
import com.sallak.app.domain.error.DomainError
import com.sallak.app.domain.model.home.AlbumMetaModel
import com.sallak.app.domain.model.drawer.AllowedSenderModel
import com.sallak.app.domain.model.drawer.AutoTransferSettingsModel
import com.sallak.app.domain.model.home.ResponseFilesListModel
import com.sallak.app.domain.model.home.ProfileModel
import com.sallak.app.domain.model.home.ResponseBatchFileModel
import com.sallak.app.domain.model.home.ResponseFileModel
import com.sallak.app.domain.model.home.ResponseDeletedFilesModel
import com.sallak.app.domain.model.home.SectionsAlbumsListModel
import com.sallak.app.domain.repository.HomeRepository
import io.github.vinceglb.filekit.PlatformFile

internal class HomeRepositoryImpl(
    private val homeApiService: HomeApiService,
    private val preferences: AppPreferencesDataSource,
) : HomeRepository {

    override suspend fun userProfile(): Result<ProfileModel> =
        safeApiCall {
            homeApiService.userProfile().toDomain()
        }.mapToDomainError()

    override suspend fun createSection(name: String, description: String): Result<Unit> =
        safeApiCall {
            homeApiService.createSection(CreateSectionRequestDto(name, description))
            Unit
        }.mapToDomainError()

    override suspend fun createAlbum(
        name: String,
        description: String,
        parentId: String
    ): Result<Unit> = safeApiCall {
        homeApiService.createAlbum(CreateAlbumRequestDto(name, description, parentId))
        Unit
    }.mapToDomainError()

    override suspend fun allSectionsAlbumsUseCase(): Result<SectionsAlbumsListModel> = safeApiCall {
        val response = homeApiService.allSectionsAlbumsUseCase()
        response.toDomain()
    }.mapToDomainError()

    override suspend fun deleteAlbum(albumId: String): Result<Unit> =
        safeApiCall {
            homeApiService.deleteAlbum(albumId)
            Unit
        }.mapToDomainError()

    override suspend fun deleteSection(sectionId: String): Result<Unit> =
        safeApiCall {
            homeApiService.deleteSection(sectionId)
            Unit
        }.mapToDomainError()

    override suspend fun renameAlbum(albumId: String, request: RenameRequestDto): Result<Unit> =
        safeApiCall {
            homeApiService.renameAlbum(
                albumId,
                RenameRequestDto(
                    name = request.name,
                    description = request.description
                )
            )
            Unit
        }.mapToDomainError()

    override suspend fun renameSection(sectionId: String, request: RenameRequestDto): Result<Unit> =
        safeApiCall {
            homeApiService.renameSection(
                sectionId,
                RenameRequestDto(
                    name = request.name,
                    description = request.description
                )
            )
            Unit
        }.mapToDomainError()

    override suspend fun getLibrary(
        folderId: String,
        page: Int,
        limit: Int
    ): Result<ResponseFilesListModel> =
        safeApiCall {
            homeApiService.getLibrary(folderId, page, limit).toDomain()
        }.mapToDomainError()

    override suspend fun getFiles(page: Int, limit: Int): Result<ResponseFilesListModel> =
        safeApiCall {
            homeApiService.getFiles(page, limit).toDomain()
        }.mapToDomainError()

    override suspend fun uploadFile(
        albumId: String,
        files: List<PlatformFile>,
    ): Result<ResponseBatchFileModel> =
        safeApiCall {
            homeApiService.uploadFile(albumId, files).toDomain()
        }.mapToDomainError()

    /**
     * Converts every [NetworkException] variant into a [DomainError] so that
     * the domain and presentation layers never import Ktor types.
     */
    private fun <T> Result<T>.mapToDomainError(): Result<T> {
        val error = exceptionOrNull() ?: return this
        val domainError: DomainError = when (error) {

            // Server returned success=false — use the server's own message directly
            is NetworkException.ApiException -> DomainError.ApiError(
                errorCode = error.errorCode,
                message = error.message,
            )

            // HTTP transport errors (non-2xx status)
            is NetworkException.HttpException -> when (error.statusCode) {
                401, 403 -> DomainError.AuthError(
                    "Invalid credentials. Please check your national ID, mobile, and password."
                )

                in 500..599 -> DomainError.NetworkError("Server error. Please try again later.")
                else -> DomainError.NetworkError(error.message)
            }

            is NetworkException.TimeoutException,
            is NetworkException.NoInternetException -> DomainError.ConnectionError()

            is DomainError -> error
            else -> DomainError.Unknown()
        }
        return Result.failure(domainError)
    }

    override suspend fun downloadFile(fileId: String): ByteArray {
        return homeApiService.downloadFile(fileId)
    }

    override suspend fun deleteFile(fileId: String) {
        homeApiService.deleteFile(fileId)
    }

    override suspend fun renameFile(
        fileId: String,
        newName: String
    ): Result<ResponseFileModel> =

        safeApiCall {
            homeApiService.renameFile(fileId, mapOf("name" to newName)).toDomain()
        }.mapToDomainError()

    override suspend fun moveFile(
        fileId: String,
        folderId: String?
    ): Result<ResponseFileModel> =
        safeApiCall {
            homeApiService.moveFile(fileId, mapOf("album_id" to folderId)).toDomain()
        }.mapToDomainError()

    override suspend fun getAlbumOptions(): Result<List<AlbumMetaModel>> =
        safeApiCall {
            homeApiService.getAlbumOptions().toDomain()
        }.mapToDomainError()

    override suspend fun duplicateFile(
        fileId: String,
        albumId: String?
    ): Result<ResponseFileModel> =
        safeApiCall {
            val body = albumId?.let {
                mapOf("album_id" to it)
            } ?: emptyMap()

            homeApiService.duplicateFile(fileId, body).toDomain()
        }.mapToDomainError()

    override suspend fun getTrashFiles(
        page: Int,
        limit: Int
    ): Result<ResponseFilesListModel> = runCatching {

        val response = homeApiService.getTrashFiles(page, limit)

        response.toDomain()
    }

    override suspend fun deleteFiles(ids: List<String>): Result<ResponseDeletedFilesModel> =
        safeApiCall {
            homeApiService.deleteFiles(ids).toDomain()
        }.mapToDomainError()

    override suspend fun restoreFiles(
        ids: List<String>
    ): Result<ResponseRestoreFilesModel> = safeApiCall {
        homeApiService.restoreTrashFiles(ids).toDomain()
    }.mapToDomainError()

    override suspend fun getAllowedSenders(): Result<List<AllowedSenderModel>> =
        safeApiCall {
            homeApiService.getAllowedSenders().toDomain()
        }.mapToDomainError()

    override suspend fun allowSender(
        countryCode: String,
        mobile: String,
        name: String
    ): Result<Unit> =
        safeApiCall {
            homeApiService.allowSender(
                AllowSenderRequestDto(
                    countryCode = countryCode,
                    senderMobile = mobile,
                    name = name
                )
            )
        }.mapToDomainError()

    override suspend fun deleteAllowedSender(
        allowedUserId: Int
    ): Result<Int> =
        safeApiCall {
            homeApiService.deleteAllowedSender(allowedUserId).allowedUserId
        }.mapToDomainError()

    override suspend fun toggleSender(
        allowedUserId: Int,
        isEnabled: Boolean
    ): Result<AllowedSenderModel> =
        safeApiCall {
            homeApiService.toggleSender(
                allowedUserId,
                EnableSenderRequestDto(isEnabled)
            ).allowedSender.toDomain()
        }.mapToDomainError()

    override suspend fun getSettings(): Result<AutoTransferSettingsModel> =
        safeApiCall {
            homeApiService.getAutoTransferSettings().settings.toDomain()
        }.mapToDomainError()

    override suspend fun updateSettings(
        settings: AutoTransferSettingsModel
    ): Result<AutoTransferSettingsModel> =
        safeApiCall {
            val request = UpdateAutoTransferSettingsRequestDto(
                photos = settings.photos.toApi(),
                video = settings.video.toApi(),
                audio = settings.audio.toApi(),
                files = settings.files.toApi()
            )
            homeApiService.updateAutoTransferSettings(request).settings.toDomain()
        }.mapToDomainError()

    override suspend fun shareFile(
        fileId: String,
        countryCode: String,
        mobile: String
    ): Result<Unit> =
        safeApiCall {

            homeApiService.shareFiles(
                ShareRequestDto(
                    fileIds = listOf(fileId),
                    recipients = listOf(
                        RecipientDto(
                            countryCode = countryCode,
                            mobile = mobile
                        )
                    ),
                    message = "Hello, please find the attached files."
                )
            )

        }.mapToDomainError()
}
