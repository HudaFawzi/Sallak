package com.sallak.app.ui.screens.home

import androidx.compose.ui.graphics.ImageBitmap
import com.sallak.app.data.model.MediaItem
import com.sallak.app.domain.model.home.FileModel
import com.sallak.app.domain.model.home.SectionModel
import com.sallak.app.utils.UploadOption
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import sallak.composeapp.generated.resources.Res
import sallak.composeapp.generated.resources.albums
import sallak.composeapp.generated.resources.files
import sallak.composeapp.generated.resources.hidden
import sallak.composeapp.generated.resources.ic_albums
import sallak.composeapp.generated.resources.ic_files
import sallak.composeapp.generated.resources.ic_library
import sallak.composeapp.generated.resources.ic_visibility_off
import sallak.composeapp.generated.resources.library

data class HomeUiState(

    //General settings
    var selectedAlbumId: String = "",
    var showExitDialog: Boolean = false,

    // upload fields
    var launchCamera: Boolean = false,
    var launchGallery: Boolean = false,
    var launchSetting: Boolean = false,
    var imageBitmap: ImageBitmap? = null,
    var imageSourceOptionDialog: Boolean = false,
    var permissionRationalDialog: Boolean = false,

    // upload file.
    val isUploading: Boolean = false,
    val uploadProgress: Float = 0f,
    val uploadedBytes: Long = 0L,
    val totalBytes: Long = 0L,

    // library fields & grid.
    val libraryFilesList: List<FileModel> = emptyList(),
    val page: Int = 1,
    val limit: Int = 30,
    val endReached: Boolean = false,
    val hasLoadedOnce: Boolean = false,
    val isLight: Boolean? = false,

    // files screens fields
    val filesList: List<FileModel> = emptyList(),
    val recentFiles: List<FileModel> = emptyList(),
    val filesPage: Int = 1,
    val filesEndReached: Boolean = false,
    val filesLoading: Boolean = false,

    // Media
    val mediaItems: List<MediaItem> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    // Drawer
    val isDrawerOpen: Boolean = false,
    // User info
    val userName: String = "",
    val userPhone: String = "",
    val userEmail: String? = null,
    // Storage
    val usedStorageGb: Float = 0f,
    val totalStorageGb: Float = 0f,
    val planName: String = "",
    // Filter
    val showFilterSheet: Boolean = false,
    // Tabs
    val selectedTab: HomeTab = HomeTab.LIBRARY,
    // Token info
    val refreshToken: String = "",
    // on success logout
    val isLogoutSuccessful: Boolean = false,
    // sections + its albums list
    val sections: List<SectionModel> = emptyList(),

    //Hidden screen
    val hiddenFiles: List<FileModel> = emptyList(),
    val hiddenFilePage: Int = 1,
    val hiddenFileLimit: Int = 20,

    // 🔥 Selection
    val isSelectionMode: Boolean = false,
    val selectedIds: Set<String> = emptySet()
) {
    val storageProgress: Float
        get() = if (totalStorageGb > 0) usedStorageGb / totalStorageGb else 0f

    val usedStorageLabel: String
        get() {
            val rounded = (usedStorageGb * 100).toInt() / 100.0
            return "$rounded GB"
        }

    val totalStorageLabel: String
        get() = if (totalStorageGb >= 1024)
            "${(totalStorageGb / 1024).toInt()} TB"
        else
            "${totalStorageGb.toInt()} GB"
}

enum class HomeTab {
    LIBRARY, ALBUMS, FILES, HIDDEN;

    val label: StringResource
        get() = when (this) {
            LIBRARY -> Res.string.library
            ALBUMS -> Res.string.albums
            FILES -> Res.string.files
            HIDDEN -> Res.string.hidden
        }

    val icon: DrawableResource
        get() = when (this) {
            LIBRARY -> Res.drawable.ic_library
            ALBUMS -> Res.drawable.ic_albums
            FILES -> Res.drawable.ic_files
            HIDDEN -> Res.drawable.ic_visibility_off
        }
}

sealed class DialogState {
    object Hidden : DialogState()

    // Add
    object AddSection : DialogState()
    data class AddAlbum(val sectionId: String) : DialogState()

    // Menu
    data class Menu(
        val id: String,
        val name: String,
        val isAlbum: Boolean
    ) : DialogState()

    // Rename
    data class Rename(
        val id: String,
        val name: String,
        val isAlbum: Boolean
    ) : DialogState()

    // Delete
    data class Delete(
        val id: String,
        val isAlbum: Boolean
    ) : DialogState()
}

data class SettingItem(
    val title: String,
    val option: UploadOption
)

fun List<SectionModel>.findAlbumName(albumId: String): String {
    return this
        .asSequence()
        .flatMap { it.albums }
        .firstOrNull { it.id == albumId }
        ?.name
        .orEmpty()
}
