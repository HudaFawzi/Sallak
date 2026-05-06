package com.sallak.app.data.network.service.home

import com.sallak.app.data.network.config.NetworkConfig
import com.sallak.app.data.network.dto.ApiResponse
import com.sallak.app.data.network.dto.drawer.AutoTransferSettingsResponseDto
import com.sallak.app.data.network.dto.drawer.UpdateAutoTransferSettingsRequestDto
import com.sallak.app.data.network.dto.home.AlbumOptionsResponseDto
import com.sallak.app.data.network.dto.home.CreateAlbumRequestDto
import com.sallak.app.data.network.dto.home.CreateSectionRequestDto
import com.sallak.app.data.network.dto.unwrapNullableOrThrow
import com.sallak.app.data.network.dto.home.AlbumSectionResponseDto
import com.sallak.app.data.network.dto.home.AllowSenderRequestDto
import com.sallak.app.data.network.dto.home.AllowedSendersResponseDto
import com.sallak.app.data.network.dto.home.BatchFileResponseDto
import com.sallak.app.data.network.dto.home.DeleteAllowedSenderResponseDto
import com.sallak.app.data.network.dto.home.DeleteFilesDataDto
import com.sallak.app.data.network.dto.home.DeleteFilesRequestDto
import com.sallak.app.data.network.dto.home.EnableSenderRequestDto
import com.sallak.app.data.network.dto.home.EnableSenderResponseDto
import com.sallak.app.data.network.dto.home.FileResponseDto
import com.sallak.app.data.network.dto.home.FilesResponseDto
import com.sallak.app.data.network.dto.home.LibraryResponseDto
import com.sallak.app.data.network.dto.home.ProfileResponseDto
import com.sallak.app.data.network.dto.home.RenameRequestDto
import com.sallak.app.data.network.dto.home.RestoreFilesRequestDto
import com.sallak.app.data.network.dto.home.RestoreFilesResponseDto
import com.sallak.app.data.network.dto.home.SectionsAlbumsListDto
import com.sallak.app.data.network.dto.home.ShareRequestDto
import com.sallak.app.data.network.dto.unwrapOrThrow
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.mimeType
import io.github.vinceglb.filekit.name
import io.github.vinceglb.filekit.readBytes
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.timeout
import io.ktor.client.request.delete
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType

internal class HomeApiServiceImpl(private val httpClient: HttpClient) : HomeApiService {

    override suspend fun userProfile(): ProfileResponseDto = httpClient.get("api/profile") {
        contentType(ContentType.Application.Json)
    }.body<ApiResponse<ProfileResponseDto>>().unwrapOrThrow()

    override suspend fun createSection(request: CreateSectionRequestDto): AlbumSectionResponseDto? =
        httpClient.post("api/albums/") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body<ApiResponse<AlbumSectionResponseDto>>().unwrapNullableOrThrow()

    override suspend fun createAlbum(request: CreateAlbumRequestDto): AlbumSectionResponseDto? =
        httpClient.post("api/albums/") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body<ApiResponse<AlbumSectionResponseDto>>().unwrapNullableOrThrow()

    override suspend fun allSectionsAlbumsUseCase(): SectionsAlbumsListDto =
        httpClient.get("api/albums") {
            contentType(ContentType.Application.Json)
        }.body<ApiResponse<SectionsAlbumsListDto>>().unwrapOrThrow()

    override suspend fun deleteAlbum(albumId: String): String? =
        httpClient.delete("api/albums/$albumId") {
            contentType(ContentType.Application.Json)
        }.body<ApiResponse<String>>().unwrapNullableOrThrow()

    override suspend fun deleteSection(sectionId: String): String? =
        httpClient.delete("api/albums/$sectionId") {
            contentType(ContentType.Application.Json)
        }.body<ApiResponse<String>>().unwrapNullableOrThrow()

    override suspend fun renameAlbum(
        albumId: String, request: RenameRequestDto
    ): AlbumSectionResponseDto = httpClient.patch("api/albums/$albumId") {
        contentType(ContentType.Application.Json)
        setBody(request)
    }.body<ApiResponse<AlbumSectionResponseDto>>().unwrapOrThrow()

    override suspend fun renameSection(
        sectionId: String, request: RenameRequestDto
    ): AlbumSectionResponseDto = httpClient.patch("api/albums/$sectionId") {
        contentType(ContentType.Application.Json)
        setBody(request)
    }.body<ApiResponse<AlbumSectionResponseDto>>().unwrapOrThrow()

    override suspend fun getLibrary(
        folderId: String, page: Int, limit: Int
    ): LibraryResponseDto = httpClient.get("api/files/library") {

        parameter("album_id", folderId)
        parameter("search", "")
        parameter("sort_by", "created_at")
        parameter("sort_dir", "DESC")
        parameter("page", page)
        parameter("limit", limit)

    }.body<ApiResponse<LibraryResponseDto>>().unwrapOrThrow()

    override suspend fun getFiles(
        page: Int, limit: Int
    ): FilesResponseDto = httpClient.get("api/files") {

        parameter("album_id", "")
        parameter("search", "")
        parameter("sort_by", "created_at")
        parameter("sort_dir", "DESC")
        parameter("page", page)
        parameter("limit", limit)

    }.body<ApiResponse<FilesResponseDto>>().unwrapOrThrow()

    override suspend fun uploadFile(
        albumId: String, files: List<PlatformFile>
    ): BatchFileResponseDto {
        val multipart = MultiPartFormDataContent(
            formData {
                append("folder_id", albumId)
                files.forEach { file ->
                    val bytes = file.readBytes()
                    append(
                        key = "files", value = bytes, headers = Headers.build {
                            append(
                                HttpHeaders.ContentType,
                                file.mimeType()?.toString() ?: "application/octet-stream",
                            )
                            append(
                                HttpHeaders.ContentDisposition,
                                "filename=\"${file.name.toMultipartFileName()}\""
                            )
                        })
                }
            })

        return httpClient.post("api/files/upload/direct/batch") {
            timeout {
                requestTimeoutMillis = NetworkConfig.UPLOAD_REQUEST_TIMEOUT_MS
                socketTimeoutMillis = NetworkConfig.UPLOAD_SOCKET_TIMEOUT_MS
            }
            setBody(multipart)
        }.body<ApiResponse<BatchFileResponseDto>>().unwrapOrThrow()
    }

    override suspend fun downloadFile(fileId: String): ByteArray {
        return httpClient.get("api/files/$fileId/download").body()
    }

    override suspend fun deleteFile(fileId: String) {
        httpClient.delete("api/files/$fileId")
    }

    override suspend fun renameFile(
        fileId: String, body: Map<String, String>
    ): FileResponseDto {
        return httpClient.patch("api/files/$fileId") {
            contentType(ContentType.Application.Json)
            setBody(body)
        }.body<ApiResponse<FileResponseDto>>().unwrapOrThrow()
    }

    override suspend fun moveFile(
        fileId: String, body: Map<String, String?>
    ): FileResponseDto {
        return httpClient.patch("api/files/$fileId/move") {
            contentType(ContentType.Application.Json)
            setBody(body)
        }.body<ApiResponse<FileResponseDto>>().unwrapOrThrow()
    }

    override suspend fun getAlbumOptions(): AlbumOptionsResponseDto =
        httpClient.get("api/albums/options") {
            contentType(ContentType.Application.Json)
        }.body<ApiResponse<AlbumOptionsResponseDto>>().unwrapOrThrow()

    override suspend fun duplicateFile(
        fileId: String, body: Map<String, String>
    ): FileResponseDto {
        return httpClient.post("api/files/$fileId/duplicate") {
            contentType(ContentType.Application.Json)
            if (body.isNotEmpty()) {
                setBody(body)
            }
        }.body<ApiResponse<FileResponseDto>>() // ✅ ADD THIS
            .unwrapOrThrow()
    }

    override suspend fun getTrashFiles(
        page: Int, limit: Int
    ): LibraryResponseDto {

        return httpClient.get("api/files/trash") {
            parameter("file_types", "image,video")
            parameter("page", page)
            parameter("limit", limit)
        }.body<ApiResponse<LibraryResponseDto>>().unwrapOrThrow()
    }

    override suspend fun deleteFiles(ids: List<String>): DeleteFilesDataDto =
        httpClient.post("api/files/trash/delete-batch") {
            contentType(ContentType.Application.Json)
            setBody(DeleteFilesRequestDto(ids))
        }.body<ApiResponse<DeleteFilesDataDto>>().unwrapOrThrow()

    override suspend fun restoreTrashFiles(ids: List<String>): RestoreFilesResponseDto =
        httpClient.post("api/files/trash/restore-batch") {
            contentType(ContentType.Application.Json)
            setBody(RestoreFilesRequestDto(ids))
        }.body<ApiResponse<RestoreFilesResponseDto>>().unwrapOrThrow()

    override suspend fun getAllowedSenders(): AllowedSendersResponseDto =
        httpClient.get("api/shares/allowed-senders").body<ApiResponse<AllowedSendersResponseDto>>()
            .unwrapOrThrow()

    override suspend fun allowSender(request: AllowSenderRequestDto) {
        httpClient.post("api/shares/allow-sender") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body<ApiResponse<Unit>>().unwrapOrThrow()
    }

    override suspend fun deleteAllowedSender(
        allowedUserId: Int
    ): DeleteAllowedSenderResponseDto =
        httpClient.delete("api/shares/allowed-senders/$allowedUserId")
            .body<ApiResponse<DeleteAllowedSenderResponseDto>>().unwrapOrThrow()

    override suspend fun toggleSender(
        allowedUserId: Int, request: EnableSenderRequestDto
    ): EnableSenderResponseDto =
        httpClient.patch("api/shares/allowed-senders/$allowedUserId/enabled") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body<ApiResponse<EnableSenderResponseDto>>().unwrapOrThrow()

    override suspend fun getAutoTransferSettings(): AutoTransferSettingsResponseDto =
        httpClient.get("api/profile/auto-transfer-settings")
            .body<ApiResponse<AutoTransferSettingsResponseDto>>().unwrapOrThrow()

    override suspend fun updateAutoTransferSettings(
        request: UpdateAutoTransferSettingsRequestDto
    ): AutoTransferSettingsResponseDto = httpClient.patch("api/profile/auto-transfer-settings") {
        contentType(ContentType.Application.Json)
        setBody(request)
    }.body<ApiResponse<AutoTransferSettingsResponseDto>>().unwrapOrThrow()

    override suspend fun shareFiles(request: ShareRequestDto) {
        httpClient.post("api/shares") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body<ApiResponse<Unit>>().unwrapOrThrow()
    }

    private fun String.toMultipartFileName(): String =
        replace("\\", "\\\\")
            .replace("\"", "\\\"")
}
