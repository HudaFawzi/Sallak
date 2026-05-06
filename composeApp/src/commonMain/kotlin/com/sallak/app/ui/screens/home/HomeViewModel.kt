package com.sallak.app.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sallak.app.data.local.preferences.AppPreferencesDataSource
import com.sallak.app.domain.model.home.FileModel
import com.sallak.app.domain.model.home.LibraryAction
import com.sallak.app.domain.usecase.auth.LogoutUseCase
import com.sallak.app.domain.usecase.home.AllSectionsAlbumsUseCase
import com.sallak.app.domain.usecase.home.CreateAlbumUseCase
import com.sallak.app.domain.usecase.home.CreateSectionUseCase
import com.sallak.app.domain.usecase.home.DeleteAlbumUseCase
import com.sallak.app.domain.usecase.home.DeleteFilesUseCase
import com.sallak.app.domain.usecase.home.DeleteSectionUseCase
import com.sallak.app.domain.usecase.home.GetFilesUseCase
import com.sallak.app.domain.usecase.home.GetLibraryUseCase
import com.sallak.app.domain.usecase.home.GetTrashFilesUseCase
import com.sallak.app.domain.usecase.home.ProfileUseCase
import com.sallak.app.domain.usecase.home.RenameAlbumUseCase
import com.sallak.app.domain.usecase.home.RenameSectionUseCase
import com.sallak.app.domain.usecase.home.RestoreFilesUseCase
import com.sallak.app.domain.usecase.home.UploadFileUseCase
import io.github.vinceglb.filekit.PlatformFile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel(
    private val profileUseCase: ProfileUseCase,
    private val createSectionUseCase: CreateSectionUseCase,
    private val createAlbumUseCase: CreateAlbumUseCase,
    private val renameAlbumUseCase: RenameAlbumUseCase,
    private val renameSectionUseCase: RenameSectionUseCase,
    private val deleteAlbumUseCase: DeleteAlbumUseCase,
    private val deleteSectionUseCase: DeleteSectionUseCase,
    private val allSectionsAlbumsUseCase: AllSectionsAlbumsUseCase,
    private val getLibraryUseCase: GetLibraryUseCase,
    private val getFilesUseCase: GetFilesUseCase,
    private val uploadFileUseCase: UploadFileUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val getTrashFilesUseCase: GetTrashFilesUseCase,
    private val deleteFilesUseCase: DeleteFilesUseCase,
    private val restoreFilesUseCase: RestoreFilesUseCase,
    private val preferences: AppPreferencesDataSource
) : ViewModel() {

    private var selectedFile: PlatformFile? = null
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        getUserProfile()
    }

    fun onTabSelected(tab: HomeTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun onOpenDrawer() {
        _uiState.update { it.copy(isDrawerOpen = true) }
    }

    fun onCloseDrawer() {
        _uiState.update { it.copy(isDrawerOpen = false) }
    }

    fun onToggleFilterSheet() {
        _uiState.update { it.copy(showFilterSheet = !it.showFilterSheet) }
    }

    fun setSelectedAlbumId(id: String) {
        _uiState.update { it.copy(selectedAlbumId = id) }
    }

    fun resetLogoutState() {
        _uiState.update { it.copy(isLogoutSuccessful = false, isDrawerOpen = false) }
    }

    fun setShowExitDialog(value: Boolean) {
        _uiState.update { it.copy(showExitDialog = value) }
    }

    fun setOnLaunchCamera(value: Boolean) {
        _uiState.update { it.copy(launchCamera = value) }
    }

    fun setOnLaunchGallery(value: Boolean) {
        _uiState.update { it.copy(launchGallery = value) }
    }

    fun setOnLaunchSetting(value: Boolean) {
        _uiState.update { it.copy(launchSetting = value) }
    }

//    fun onImageSelected(file: PlatformFile, bitmap: ImageBitmap?) {
//        selectedFile = file
//        bitmap?.let {
//            _uiState.update { state -> state.copy(imageBitmap = it) }
//        }
//    }

    fun clearSelectedImage() {
        selectedFile = null

        _uiState.update {
            it.copy(imageBitmap = null)
        }
    }

    fun setImageSourceOptionDialog(value: Boolean) {
        _uiState.update { it.copy(imageSourceOptionDialog = value) }
    }

    fun setPermissionRationalDialog(value: Boolean) {
        _uiState.update { it.copy(permissionRationalDialog = value) }
    }

    // ── library data for Images/videos ─────────────────────────────────────────────────────────

    fun getLibraryScreenData(initialLoad: Boolean) {

        if (initialLoad) resetLibraryFiles()

        val state = _uiState.value

        if (state.endReached) return

        viewModelScope.launch {

            _uiState.update {
                it.copy(isLoading = true)
            }

            val result = getLibraryUseCase(state.selectedAlbumId, state.page, state.limit)

            result.onSuccess { data ->

                _uiState.update {

                    val nextPage = it.filesPage + 1
                    val updatedList = it.libraryFilesList + data.files

                    it.copy(
                        libraryFilesList = updatedList,
                        page = it.page + 1,
                        isLoading = false,
                        filesEndReached = nextPage >= data.totalPages,
                        hasLoadedOnce = true
                    )
                }
            }.onFailure {
                _uiState.update {
                    it.copy(
                        isLoading = false, hasLoadedOnce = true
                    )
                }
            }
        }
    }

    fun resetLibraryFiles() {
        _uiState.update {
            it.copy(
                libraryFilesList = emptyList(),
                page = 1,
                isLoading = false,
                filesEndReached = false,
                hasLoadedOnce = false
            )
        }
    }

    // -- update engine --

    fun updateLibrary(action: LibraryAction) {

        _uiState.update { state ->

            val currentList = state.libraryFilesList

            val updatedList = when (action) {

                is LibraryAction.Add -> {
//                    if (currentList.any { it.id == action.file.id }) currentList
//                    else listOf(action.file) + currentList
                    action.files + currentList
                }

                is LibraryAction.Duplicate -> {
                    listOf(action.file) + currentList
                }

                is LibraryAction.Delete -> {
                    currentList.filterNot { it.id == action.id }
                }

                is LibraryAction.Rename -> {
                    currentList.map {
                        if (it.id == action.id) {
                            it.copy(name = action.newName)
                        } else it
                    }
                }

                is LibraryAction.UpdateFile -> {
                    currentList.map {
                        if (it.id == action.file.id) action.file else it
                    }
                }

                is LibraryAction.DeleteBySection -> {
                    currentList.filterNot { it.sectionId == action.sectionId }
                }

                is LibraryAction.DeleteByAlbum -> {
                    currentList.filterNot { it.albumId == action.albumId }
                }

                is LibraryAction.Restore -> {
                    action.files + currentList
                }
            }

            state.copy(
                libraryFilesList = updatedList
            )
        }
    }

    fun getLibraryListById(
        albumId: String? = null, sectionId: String? = null
    ): List<FileModel> {

        val list = _uiState.value.libraryFilesList

        return when {
            // 🔹 Case 1: filter by album
            albumId != null -> {
                list.filter { it.albumId == albumId }
            }

            // 🔹 Case 2: filter by section
            sectionId != null -> {
                list.filter { it.sectionId == sectionId }
            }

            // 🔹 Case 3: root files (no album + no section)
            else -> {
                list.filter {
                    it.albumId.isEmpty() && it.sectionId.isEmpty()
                }
            }
        }
    }

    // ── Get files data ───────────────────────────────────────────────────────

    fun loadFileScreenData(initialLoad: Boolean) {

        if (initialLoad) resetFiles()

        val state = _uiState.value

        if (state.filesLoading || state.filesEndReached) {
            return
        }

        viewModelScope.launch {

            _uiState.update {
                it.copy(filesLoading = true)
            }

            val result = getFilesUseCase(state.filesPage, state.limit)

            result.onSuccess { data ->

                _uiState.update {

                    val nextPage = it.filesPage + 1
                    val updatedList = it.filesList + data.files

                    it.copy(
                        filesList = updatedList,
                        recentFiles = if (it.filesPage == 1) data.recentFiles else it.recentFiles,
                        filesPage = nextPage,
                        filesLoading = false,
                        filesEndReached = nextPage > data.totalPages
                    )
                }
            }.onFailure {
                _uiState.update {
                    it.copy(filesLoading = false)
                }
            }
        }
    }

    fun resetFiles() {
        _uiState.update {
            it.copy(
                filesList = emptyList(),
                recentFiles = emptyList(),
                filesPage = 1,
                filesEndReached = false,
                filesLoading = false
            )
        }
    }

    // ── Get profile data ─────────────────────────────────────────────────────

    fun getUserProfile() {
        viewModelScope.launch {

            _uiState.update { it.copy(isLoading = true, error = null) }

            profileUseCase().onSuccess {

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        userName = it.userName,
                        userPhone = it.userPhone,
                        usedStorageGb = 8.5f,
                        totalStorageGb = 15.0f,
                        planName = "Medium Plan",
                    )
                }

            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isLoading = false, error = error.message ?: "Logout failed"
                    )
                }
            }
        }
    }

    // ── Create section action ─────────────────────────────────────────────────────

    fun createSection(name: String) {
        viewModelScope.launch {

            _uiState.update { it.copy(isLoading = true, error = null) }

            createSectionUseCase(name, "").onSuccess {

                _uiState.update { it.copy(isLoading = false) }
                getSectionsList()

            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isLoading = false, error = error.message ?: "Logout failed"
                    )
                }
            }
        }
    }

    // ── Create album action ─────────────────────────────────────────────────────

    fun createAlbum(name: String, id: String) {
        viewModelScope.launch {

            _uiState.update { it.copy(isLoading = true, error = null) }

            createAlbumUseCase(
                name = name, description = "", parentId = id
            ).onSuccess {

                _uiState.update { it.copy(isLoading = false) }
                getSectionsList()

            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isLoading = false, error = error.message ?: "Logout failed"
                    )
                }
            }
        }
    }

    // ── get sections list action ──────────────────────────────────────────────────

    fun getSectionsList() {
        viewModelScope.launch {

            _uiState.update { it.copy(isLoading = true, error = null) }

            allSectionsAlbumsUseCase().onSuccess { data ->

                _uiState.update {
                    it.copy(
                        isLoading = false, sections = data.sections
                    )
                }

            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isLoading = false, error = error.message ?: "Logout failed"
                    )
                }
            }
        }
    }

    // ── Rename album & section action ──────────────────────────────────────────────

    fun renameAlbum(albumId: String, name: String) {
        viewModelScope.launch {

            _uiState.update { it.copy(isLoading = true, error = null) }

            renameAlbumUseCase(name = name, albumId = albumId).onSuccess {

                _uiState.update { it.copy(isLoading = false) }
                getSectionsList()

            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isLoading = false, error = error.message ?: "deleting album failed"
                    )
                }
            }
        }
    }

    fun renameSection(sectionId: String, name: String) {
        viewModelScope.launch {

            _uiState.update { it.copy(isLoading = true, error = null) }

            renameSectionUseCase(name = name, sectionId = sectionId).onSuccess {

                _uiState.update { it.copy(isLoading = false) }
                getSectionsList()

            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isLoading = false, error = error.message ?: "deleting album failed"
                    )
                }
            }
        }
    }

    // ── Delete album & section action ──────────────────────────────────────────────

    fun deleteAlbum(albumId: String) {
        viewModelScope.launch {

            _uiState.update { it.copy(isLoading = true, error = null) }

            deleteAlbumUseCase(albumId = albumId).onSuccess {

                _uiState.update { it.copy(isLoading = false) }
                getSectionsList()
                getLibraryScreenData(true)

            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isLoading = false, error = error.message ?: "deleting album failed"
                    )
                }
            }
        }
    }

    fun deleteSection(sectionId: String) {
        viewModelScope.launch {

            _uiState.update { it.copy(isLoading = true, error = null) }

            deleteSectionUseCase(sectionId = sectionId).onSuccess {

                _uiState.update { it.copy(isLoading = false) }
                getSectionsList()
                getLibraryScreenData(true)

            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isLoading = false, error = error.message ?: "deleting section failed"
                    )
                }
            }
        }
    }

    // ── upload file action ─────────────────────────────────────────────────────────

    fun onLibraryUploadClick() {
        selectedFile ?: return

//        uploadFile(
//            platformFile = file,
//            mimeType = "image/jpeg"
//        )
    }

    fun uploadFile(files: List<PlatformFile>) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isUploading = true, uploadProgress = 0f,   // optional now
                    uploadedBytes = 0L, totalBytes = 0L
                )
            }

            val result = uploadFileUseCase(
                albumId = _uiState.value.selectedAlbumId,
                files = files,
            )

            _uiState.update {
                it.copy(isUploading = false)
            }

            result.onSuccess { batch ->
                val uploadedFiles = batch.items.map { it.file }

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = null,
                        imageBitmap = null,
                        libraryFilesList = it.libraryFilesList.prependWithoutDuplicates(
                            uploadedFiles
                        ),
                        filesList = it.filesList.prependWithoutDuplicates(uploadedFiles),
                        recentFiles = it.recentFiles.prependWithoutDuplicates(uploadedFiles)
                    )
                }

            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        error = error.message, imageBitmap = null
                    )
                }
            }
        }
    }

    private fun List<FileModel>.prependWithoutDuplicates(files: List<FileModel>): List<FileModel> {
        if (files.isEmpty()) return this
        val uploadedIds = files.mapTo(mutableSetOf()) { it.id }
        return files + filterNot { it.id in uploadedIds }
    }

    // =========================
    // 🔥 Hidden Scree API
    // =========================

    fun getTrashFiles(initialLoad: Boolean) {

        if (initialLoad) reset()

        val state = _uiState.value
        if (state.endReached) return

        viewModelScope.launch {

            _uiState.update { it.copy(isLoading = true) }

            val result = getTrashFilesUseCase(state.hiddenFilePage, state.hiddenFileLimit)

            result.onSuccess { data ->

                val nextPage = state.hiddenFilePage + 1
                val updatedList = state.hiddenFiles + data.files

                _uiState.update {
                    it.copy(
                        hiddenFiles = updatedList,
                        hiddenFilePage = nextPage,
                        isLoading = false,
                        endReached = nextPage > data.totalPages,
                        hasLoadedOnce = true
                    )
                }

            }.onFailure {
                _uiState.update {
                    it.copy(isLoading = false, hasLoadedOnce = true)
                }
            }
        }
    }

    fun reset() {
        _uiState.update {
            it.copy(
                hiddenFiles = emptyList(),
                hiddenFilePage = 1,
                hiddenFileLimit = 20,
                endReached = false,
                isLoading = false,
                hasLoadedOnce = false,
                isSelectionMode = false,
                selectedIds = emptySet()
            )
        }
    }

    // =========================
    // 🔥 Selection Logic
    // =========================

    fun onLongPress(id: String) {
        _uiState.update {
            it.copy(
                isSelectionMode = true, selectedIds = it.selectedIds + id
            )
        }
    }

    fun onItemClick(id: String) {
        val state = _uiState.value

        if (!state.isSelectionMode) return

        val updated = state.selectedIds.toMutableSet()
        if (updated.contains(id)) updated.remove(id) else updated.add(id)

        _uiState.update { it.copy(selectedIds = updated) }
    }

    fun clearSelection() {
        _uiState.update {
            it.copy(isSelectionMode = false, selectedIds = emptySet())
        }
    }

    fun selectAll() {
        _uiState.update {
            it.copy(selectedIds = it.hiddenFiles.map { f -> f.id }.toSet())
        }
    }

    // =================================
    // 🔥 Trash Restore & Delete Actions
    // =================================

    fun deleteSelected() {
        val ids = _uiState.value.selectedIds.toList()

        viewModelScope.launch {

            _uiState.update { it.copy(isLoading = true) }

            runCatching {
                deleteFilesUseCase(ids)
            }.onSuccess { data ->

                val idsList = (data.getOrNull()?.successIds ?: emptyList())

                _uiState.update {
                    val updatedList = it.hiddenFiles.filterNot { file ->
                        file.id in idsList
                    }

                    it.copy(
                        hiddenFiles = updatedList,
                        selectedIds = emptySet(),
                        isSelectionMode = false,
                        isLoading = false
                    )
                }
            }.onFailure { _ ->
                _uiState.update {
                    it.copy(isLoading = false)
                }
            }
        }
    }

    fun restoreSelected() {
        val ids = _uiState.value.selectedIds.toList()

        viewModelScope.launch {

            _uiState.update { it.copy(isLoading = true) }

            runCatching {
                restoreFilesUseCase(ids)
            }.onSuccess { data ->

                val items = (data.getOrNull()?.items ?: emptyList())

                updateLibrary(LibraryAction.Restore(items))
                _uiState.update {
                    it.copy(
                        hiddenFiles = it.hiddenFiles.filterNot { f -> ids.contains(f.id) },
                        selectedIds = emptySet(),
                        isSelectionMode = false,
                        isLoading = false
                    )
                }
            }.onFailure {
                _uiState.update {
                    it.copy(isLoading = false)
                }
            }
        }
    }

    // ── Logout action ─────────────────────────────────────────────────────────────

    fun onLogout() {
        viewModelScope.launch {

            val refreshToken = preferences.getRefreshToken() ?: return@launch

            _uiState.update {
                it.copy(refreshToken = refreshToken)
            }

            _uiState.update { it.copy(isLoading = true, error = null) }

            logoutUseCase(
                refreshToken = refreshToken
            ).onSuccess {

                preferences.clearTokens()
                preferences.clearAll()
                clearHomeState()
                _uiState.update { it.copy(isLoading = false, isLogoutSuccessful = true) }

            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isLoading = false, error = error.message ?: "Logout failed"
                    )
                }
            }
        }
    }

    fun clearHomeState() {
        selectedFile = null
        _uiState.value = HomeUiState()
    }
}
