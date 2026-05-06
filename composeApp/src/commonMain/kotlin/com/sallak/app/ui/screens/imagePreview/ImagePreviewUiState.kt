package com.sallak.app.ui.screens.imagePreview

import androidx.compose.ui.geometry.Offset
import com.sallak.app.domain.model.drawer.AllowedSenderModel
import com.sallak.app.domain.model.home.AlbumMetaModel
import kotlin.time.Clock

data class ImagePreviewUiState(

    //Album details
    val albums: List<AlbumMetaModel> = emptyList(),
    val albumName: String = "",
    val albumId: String = "",
    val albumDate: String = "",

    //Image details
    val imageId: String = "",
    val fileName: String = "",
    val newName: String = "",

    val showMenu: Boolean = false,
    val isLoading: Boolean = false,
    val isDownloading: Boolean = false,
    val isDeleting: Boolean = false,
    val isRenaming: Boolean = false,
    val isMoving: Boolean = false,

    val isDeleteSuccess: Boolean = false,
    val isRenameSuccess: Boolean = false,
    val isMoveSuccess: Boolean = false,

    val error: String? = null,

    val showDeleteDialog: Boolean = false,
    val showRenameDialog: Boolean = false,
    val showAlbumListDialog: Boolean = false,

    val isDuplicating: Boolean = false,
    val isDuplicateSuccess: Boolean = false,
    val isUiVisible: Boolean = true,

    val showShareDialog: Boolean = false,
    val allowedSenders: List<AllowedSenderModel> = emptyList(),

    val message: String? = null,
    val isError: Boolean = false,
    val showToast: Boolean = false
)