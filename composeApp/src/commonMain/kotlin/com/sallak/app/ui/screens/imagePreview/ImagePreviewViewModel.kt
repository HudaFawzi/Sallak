package com.sallak.app.ui.screens.imagePreview

import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sallak.app.data.local.preferences.AppPreferencesDataSource
import com.sallak.app.data.network.error.NetworkException
import com.sallak.app.domain.model.drawer.AllowedSenderModel
import com.sallak.app.domain.model.home.AlbumMetaModel
import com.sallak.app.domain.model.home.FileModel
import com.sallak.app.domain.model.imagePreview.ImagePreviewEvent
import com.sallak.app.domain.usecase.drawer.GetAllowedSendersUseCase
import com.sallak.app.domain.usecase.home.DeleteFileUseCase
import com.sallak.app.domain.usecase.home.DownloadFileUseCase
import com.sallak.app.domain.usecase.home.DuplicateFileUseCase
import com.sallak.app.domain.usecase.home.GetAlbumOptionsUseCase
import com.sallak.app.domain.usecase.home.MoveFileUseCase
import com.sallak.app.domain.usecase.home.RenameFileUseCase
import com.sallak.app.domain.usecase.home.ShareFileUseCase
import com.sallak.app.utils.Logger
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ImagePreviewViewModel(
    private val downloadFileUseCase: DownloadFileUseCase,
    private val deleteFileUseCase: DeleteFileUseCase,
    private val renameFileUseCase: RenameFileUseCase,
    private val duplicateFileUseCase: DuplicateFileUseCase,
    private val moveFileUseCase: MoveFileUseCase,
    private val getAlbumOptionsUseCase: GetAlbumOptionsUseCase,
    private val shareFileUseCase: ShareFileUseCase,
    private val getAllowedSendersUseCase: GetAllowedSendersUseCase,
    private val preferences: AppPreferencesDataSource
) : ViewModel() {

    private val _uiState = MutableStateFlow(ImagePreviewUiState())
    val uiState = _uiState.asStateFlow()

    private val _event = MutableSharedFlow<ImagePreviewEvent>()
    val event = _event.asSharedFlow()

    fun getToken(): String {
        return preferences.getAccessTokenSync() ?: ""
    }

    fun initData(
        imageId: String,
        fileName: String,
        albumId: String,
        albumName: String,
        albumDate: String
    ) {
        _uiState.update {
            it.copy(
                imageId = imageId,
                fileName = fileName,
                newName = fileName,
                albumId = albumId,
                albumName = albumName,
                albumDate = albumDate
            )
        }
    }

    fun hideToast() {
        _uiState.update { it.copy(showToast = false) }
    }

    fun setMenuState(value: Boolean) {
        _uiState.update { it.copy(showMenu = value) }
    }

    fun showDeleteDialog() {
        _uiState.update { it.copy(showDeleteDialog = true) }
    }

    fun hideDeleteDialog() {
        _uiState.update { it.copy(showDeleteDialog = false) }
    }

    fun showRenameDialog(initialName: String = "") {
        _uiState.update {
            it.copy(
                showRenameDialog = true,
                fileName = initialName
            )
        }
    }

    fun hideRenameDialog() {
        _uiState.update { it.copy(showRenameDialog = false) }
    }

    fun setAlbumListDialog(value: Boolean) {
        _uiState.update { it.copy(showAlbumListDialog = value) }
    }

    fun onRenameTextChange(text: String) {
        _uiState.update { it.copy(newName = text) }
    }

    fun toggleUi() {
        _uiState.update { it.copy(isUiVisible = !_uiState.value.isUiVisible) }
    }

    fun resetDialogs() {
        _uiState.update {
            it.copy(
                showAlbumListDialog = false,
                showRenameDialog = false,
                showDeleteDialog = false,
                showMenu = false
            )
        }
    }

    // API calls
    fun onImageSelected(file: FileModel) {
        Logger.d(
            "", "IMAGE_DEBUG:: onImageSelected -> imageId: ${file.id}"
        )
        _uiState.update {
            it.copy(
                imageId = file.id,
                fileName = file.name,
                albumId = file.albumId,
                albumName = file.albumName,
                newName = file.name,
            )
        }
    }

    fun addToAlbum(fileId: String, album: AlbumMetaModel) {
        viewModelScope.launch {
            _uiState.update { it.copy(isMoving = true) }

            runCatching {
                moveFileUseCase(fileId, album.id)
            }.onSuccess { fileResponse ->
                fileResponse.getOrNull()?.file?.let { file ->
                    _uiState.update {
                        it.copy(
                            isMoving = false,
                            isMoveSuccess = true,
                            albumId = album.id,
                            albumName = album.name
                            //albumDate = album.date
                        )
                    }
                    _event.emit(
                        ImagePreviewEvent.DuplicateSuccess(
                            file = file
                        )
                    )
                }
            }.onFailure {
                _uiState.update {
                    it.copy(isMoving = false, error = it.error)
                }
            }
        }
    }

    fun deleteFile(fileId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isDeleting = true) }

            runCatching {
                deleteFileUseCase(fileId)
            }.onSuccess {
                _uiState.update {
                    it.copy(isDeleting = false, isDeleteSuccess = true)
                }
                _event.emit(
                    ImagePreviewEvent.DeleteSuccess(
                        deletedId = _uiState.value.imageId
                    )
                )
            }.onFailure {
                _uiState.update {
                    it.copy(isDeleting = false, error = it.error)
                }
            }
        }
    }

    fun renameFile() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRenaming = true) }

            runCatching {
                renameFileUseCase(_uiState.value.imageId, _uiState.value.newName)
            }.onSuccess { fileResponse ->
                fileResponse.getOrNull()?.file?.let { file ->
                    _uiState.update {
                        it.copy(
                            isRenaming = false,
                            isRenameSuccess = true,
                            fileName = _uiState.value.newName
                        )
                    }
                    _event.emit(
                        ImagePreviewEvent.RenameSuccess(
                            id = file.id,
                            name = file.name
                        )
                    )
                }
            }.onFailure {
                _uiState.update {
                    it.copy(isRenaming = false, error = it.error, newName = _uiState.value.fileName)
                }
            }
        }
    }

    fun duplicateFile() {
        viewModelScope.launch {
            _uiState.update { it.copy(isDuplicating = true) }

            runCatching {
                duplicateFileUseCase(
                    fileId = _uiState.value.imageId,
                    albumId = _uiState.value.albumId
                )
            }.onSuccess { fileResponse ->
                fileResponse.getOrNull()?.file?.let { file ->
                    _uiState.update {
                        it.copy(
                            isDuplicating = false,
                            isDuplicateSuccess = true
                        )
                    }
                    _event.emit(
                        ImagePreviewEvent.DuplicateSuccess(
                            file = file
                        )
                    )
                }
            }.onFailure {
                _uiState.update {
                    it.copy(
                        isDuplicating = false,
                        error = it.error
                    )
                }
            }
        }
    }

    fun downloadFile(fileId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isDownloading = true) }

            runCatching {
                downloadFileUseCase(fileId)
            }.onSuccess {
                _uiState.update { it.copy(isDownloading = false) }
            }.onFailure {
                _uiState.update {
                    it.copy(isDownloading = false, error = it.error)
                }
            }
        }
    }

    fun getAlbumsList() {
        viewModelScope.launch {

            _uiState.update { it.copy(isLoading = true, error = null) }

            getAlbumOptionsUseCase().onSuccess { albums ->

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        albums = albums
                    )
                }
                if (_uiState.value.albums.isNotEmpty()) {
                    setAlbumListDialog(true)
                }

            }.onFailure { error ->

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = error.message ?: "Something went wrong"
                    )
                }
            }
        }
    }

    fun openShareDialog() {
        viewModelScope.launch {

            val result = getAllowedSendersUseCase()

            result.onSuccess { list ->

                _uiState.update {
                    it.copy(
                        showShareDialog = true,
                        allowedSenders = list.filter { sender -> sender.isEnabled }
                    )
                }
            }
        }
    }

    fun dismissShareDialog() {
        _uiState.update { it.copy(showShareDialog = false) }
    }

    fun shareFile(fileId: String, sender: AllowedSenderModel) {

        viewModelScope.launch {

            val result = shareFileUseCase(
                fileId,
                sender.countryCode.removePrefix("+"),
                sender.mobile.takeLast(8)
            )

            result.onSuccess {
                dismissShareDialog()
                _uiState.update {
                    it.copy(
                        message = "File shared successfully",
                        isError = false,
                        showToast = true
                    )
                }
            }.onFailure { error ->
                dismissShareDialog()
                val errorMessage = when (error) {
                    is NetworkException.ApiException -> error.message
                    else -> error.message ?: "File sharing failed"
                }
                _uiState.update {
                    it.copy(
                        message = errorMessage,
                        isError = true,
                        showToast = true
                    )
                }
            }
        }
    }
}