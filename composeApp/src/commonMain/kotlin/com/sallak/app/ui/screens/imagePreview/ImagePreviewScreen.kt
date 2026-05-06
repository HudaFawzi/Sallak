package com.sallak.app.ui.screens.imagePreview

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateOffsetAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import com.sallak.app.data.network.config.NetworkConfig.BASE_URL
import com.sallak.app.domain.model.home.FileModel
import com.sallak.app.domain.model.home.LibraryAction
import com.sallak.app.domain.model.imagePreview.ImagePreviewEvent
import com.sallak.app.ui.components.dialogs.AddItemDialog
import com.sallak.app.ui.components.dialogs.BlurContextMenu
import com.sallak.app.ui.components.dialogs.ChooseAlbumDialog
import com.sallak.app.ui.components.dialogs.ChooseSenderDialog
import com.sallak.app.ui.components.dialogs.InfoDialog
import com.sallak.app.ui.screens.home.HomeViewModel
import com.sallak.app.ui.theme.md_theme_primary
import com.sallak.app.utils.Logger
import com.sallak.app.utils.hashBlur.BlurHash
import com.sallak.app.utils.hashBlur.isBlurHashLight
import com.sallak.app.utils.image.buildAuthImageLoader
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel
import sallak.composeapp.generated.resources.Res
import sallak.composeapp.generated.resources.ic_back_btn
import sallak.composeapp.generated.resources.ic_delete_btn
import sallak.composeapp.generated.resources.ic_share_file
import sallak.composeapp.generated.resources.ic_files
import sallak.composeapp.generated.resources.ic_menu_btn

@Composable
fun ImagePreviewScreen(
    imageId: String,
    imageName: String,
    albumId: String,
    albumName: String,
    albumDate: String,
    onBack: () -> Unit,
    onNavigateToAllowedSender: () -> Unit,
    viewModel: ImagePreviewViewModel = koinViewModel(),
    homeViewModel: HomeViewModel = koinViewModel()
) {

    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val homeState by homeViewModel.uiState.collectAsStateWithLifecycle()
    val isZoomed = remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val filteredList = remember(homeState.libraryFilesList, albumId) {
        homeViewModel.getLibraryListById(
            albumId = albumId.takeIf { it.isNotEmpty() }
        )
    }

    val initialPage = remember(filteredList, imageId) {
        filteredList.indexOfFirst { it.id == imageId }
            .takeIf { it >= 0 } ?: 0
    }

    val pagerState = rememberPagerState(
        initialPage = initialPage,
        pageCount = { filteredList.size }
    )

    LaunchedEffect(filteredList) {

        if (filteredList.isEmpty()) {
            onBack()
            return@LaunchedEffect
        }

        val safeIndex = pagerState.currentPage
            .coerceIn(0, filteredList.lastIndex)
        val file = filteredList.getOrNull(safeIndex)
        file?.let {
            viewModel.onImageSelected(it)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.event.collect { event ->
            when (event) {

                is ImagePreviewEvent.RenameSuccess -> {
                    homeViewModel.updateLibrary(LibraryAction.Rename(event.id, event.name))
                }

                is ImagePreviewEvent.DeleteSuccess -> {

                    homeViewModel.updateLibrary(LibraryAction.Delete(event.deletedId))
                    val newIndex = (pagerState.currentPage - 1).coerceAtLeast(0)
                    scope.launch {
                        if (filteredList.isNotEmpty()) {
                            pagerState.scrollToPage(newIndex)
                        }
                    }
                }

                is ImagePreviewEvent.DuplicateSuccess -> {
                    homeViewModel.updateLibrary(LibraryAction.Duplicate(event.file))
                }
            }
        }
    }

    LaunchedEffect(filteredList.size) {
        val currentPage = pagerState.currentPage
        val lastIndex = (filteredList.size - 1).coerceAtLeast(0)
        if (currentPage > lastIndex) {
            pagerState.scrollToPage(lastIndex)
        }
    }

    // 🔥 Sync pager → ViewModel
    LaunchedEffect(pagerState.currentPage) {
        val file = filteredList.getOrNull(pagerState.currentPage)
        file?.let { viewModel.onImageSelected(it) }
        Logger.d("", "IMAGE_DEBUG:: Pager -> ImageId: ${file?.id}")
    }

    // Init data
    LaunchedEffect(Unit) {
        viewModel.initData(imageId, imageName, albumId, albumName, albumDate)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {

        // 🔥 SWIPEABLE IMAGES
        HorizontalPager(
            state = pagerState,
            userScrollEnabled = !isZoomed.value,
        ) { page ->

            val file = filteredList.getOrNull(page)

            file?.let {

                ZoomableImage(
                    blurHash = it.blurHash,
                    imageId = it.id,
                    token = viewModel.getToken(),
                    onTap = {
                        viewModel.resetDialogs()
                        viewModel.toggleUi()
                    },
                    onZoomChanged = { zoom ->
                        isZoomed.value = zoom > 1f
                    }
                )
            }
        }

        // ==========================
        // 🔝 Hash bg color for icons
        // ==========================
        val currentFile = filteredList.getOrNull(pagerState.currentPage)

        val isLight by produceState(
            initialValue = false,
            key1 = currentFile?.id
        ) {
            value = currentFile?.blurHash?.let { isBlurHashLight(it) } ?: false
        }

        val color = if (isLight) Color(0xFF525252) else Color.White


        // =========================
        // 🔝 HEADER
        // =========================
        AnimatedVisibility(
            visible = state.isUiVisible,
            enter = fadeIn() + slideInVertically { -it },
            exit = fadeOut() + slideOutVertically { -it }
        ) {
            HeaderSection(state, color, onBack, viewModel)
        }

        // =========================
        // 🔻 FOOTER
        // =========================
        AnimatedVisibility(
            visible = state.isUiVisible,
            enter = fadeIn() + slideInVertically { it },
            exit = fadeOut() + slideOutVertically { it },
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            FooterSection(
                imageId = currentFile?.id ?: "",
                iconTint = color,
                libraryList = homeViewModel.getLibraryListById(
                    albumId = albumId
                ),
                onImageClick = { index ->
                    scope.launch {
                        pagerState.animateScrollToPage(index)
                    }
                },
                viewModel = viewModel
            )
        }

        // =========================
        // 🔻 Dialogs
        // =========================
        //Delete File Dialog
        if (state.showDeleteDialog) {
            InfoDialog(
                title = "Are you sure you want to delete this file?",
                positiveBtnText = "Delete",
                negativeBtnText = "Cancel",

                onCancel = {
                    viewModel.hideDeleteDialog()
                },

                onConfirm = {
                    viewModel.hideDeleteDialog()
                    viewModel.deleteFile(currentFile?.id ?: "")
                }
            )
        }

        // Rename Dialog
        if (state.showRenameDialog) {
            AddItemDialog(
                title = "Rename file",
                name = state.newName,
                onNameChange = {
                    viewModel.onRenameTextChange(it)
                },
                onSubmit = {
                    viewModel.hideRenameDialog()
                    viewModel.renameFile()
                },
                onDismiss = {
                    viewModel.hideRenameDialog()
                }
            )
        }

        // Albums list Dialog
        if (state.showAlbumListDialog) {
            ChooseAlbumDialog(
                albums = state.albums,
                fileId = imageId,
                onDismiss = { viewModel.setAlbumListDialog(false) },
                onAlbumClick = { fileId, album ->
                    viewModel.addToAlbum(fileId, album)
                }
            )
        }

        // Allowed Senders list Dialog
        if (state.showShareDialog) {
            ChooseSenderDialog(
                senders = state.allowedSenders,
                onDismiss = { viewModel.dismissShareDialog() },
                onSenderClick = { sender ->
                    viewModel.shareFile(imageId, sender)
                },
                onAddSenderClick = {
                    viewModel.dismissShareDialog()
                    onNavigateToAllowedSender()
                }
            )
        }

        // Show Menu Dialog
        if (state.showMenu) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 10.dp, end = 10.dp)
            ) {
                BlurContextMenu(
                    onDismiss = { viewModel.setMenuState(false) },

                    onDelete = {
                        viewModel.setMenuState(false)
                        viewModel.showDeleteDialog()
                    },

                    onEditName = {
                        viewModel.setMenuState(false)
                        viewModel.showRenameDialog(state.fileName)
                    },

                    onDuplicate = viewModel::duplicateFile,
                    onAddToAlbum = {
                        if (state.albums.isNotEmpty()) {
                            viewModel.setAlbumListDialog(true)
                        } else {
                            viewModel.getAlbumsList()
                        }
                    }
                )
            }
        }

        // Show Toast for share file
        LaunchedEffect(state.showToast) {
            if (state.showToast) {
                Logger.d("", "MSG_DEBUG:: showing toast")
                delay(2000)
                Logger.d("", "MSG_DEBUG:: hiding toast")
                viewModel.hideToast()
            }
        }

        AnimatedVisibility(
            visible = state.showToast,
            enter = fadeIn(animationSpec = tween(300)),
            exit = fadeOut(animationSpec = tween(300)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 30.dp)
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
        ) {
            state.message?.let { message ->
                Text(
                    text = message,
                    color = if (state.isError)
                        Color.White
                    else
                        Color.Black,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .background(
                            if (state.isError)
                                Color.Red.copy(alpha = 0.7f)
                            else
                                md_theme_primary.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }
        }
    }
}

@Composable
fun HeaderSection(
    state: ImagePreviewUiState,
    tintColor: Color,
    onBack: () -> Unit,
    viewModel: ImagePreviewViewModel
) {

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(top = 10.dp)
            .padding(horizontal = 10.dp)
    ) {

        IconButton(
            onClick = { onBack() },
            modifier = Modifier.align(Alignment.CenterStart)
        ) {
            Icon(
                painter = painterResource(Res.drawable.ic_back_btn),
                contentDescription = null,
                tint = tintColor
            )
        }

        Text(
            text = state.albumName,
            color = tintColor,
            modifier = Modifier.align(Alignment.Center),
            fontWeight = FontWeight.SemiBold,
            fontSize = 18.sp
        )

        IconButton(
            onClick = { viewModel.setMenuState(!state.showMenu) },
            modifier = Modifier.align(Alignment.CenterEnd)
        ) {
            Icon(
                painterResource(Res.drawable.ic_menu_btn),
                null,
                tint = tintColor
            )
        }
    }
}

@Composable
fun FooterSection(
    imageId: String,
    iconTint: Color,
    libraryList: List<FileModel>,
    onImageClick: (Int) -> Unit,
    viewModel: ImagePreviewViewModel,
) {

    Column(horizontalAlignment = Alignment.CenterHorizontally) {

        LazyRow(
            contentPadding = PaddingValues(horizontal = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            itemsIndexed(libraryList) { index, file ->

                ImageItem(
                    file = file,
                    isSelected = file.id == imageId,
                    onClick = { onImageClick(index) }
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(bottom = 10.dp)
                .padding(horizontal = 15.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            IconButton(onClick = { viewModel.openShareDialog() }) {
                Icon(
                    painter = painterResource(Res.drawable.ic_share_file),
                    contentDescription = null,
                    tint = iconTint
                )
            }

            IconButton(onClick = { viewModel.showDeleteDialog() }) {
                Icon(
                    painter = painterResource(Res.drawable.ic_delete_btn),
                    contentDescription = null,
                    tint = iconTint
                )
            }
        }
    }
}

@Composable
fun ZoomableImage(
    imageId: String?,
    blurHash: String?,
    token: String,
    onTap: () -> Unit,
    onZoomChanged: (Float) -> Unit
) {
    val context = LocalPlatformContext.current
    val imageLoader = remember(token) {
        buildAuthImageLoader(context, token)
    }

    val minScale = 1f
    val maxScale = 5f

    var scale by remember(imageId) { mutableStateOf(1f) }
    var offset by remember(imageId) { mutableStateOf(Offset.Zero) }

    val animatedScale by animateFloatAsState(scale, label = "scale")
    val animatedOffset by animateOffsetAsState(offset, label = "offset")

    val transformableState = rememberTransformableState { zoomChange, panChange, _ ->

        val newScale = (scale * zoomChange).coerceIn(minScale, maxScale)
        scale = newScale

        if (newScale > 1f) {
            offset += panChange
        } else {
            offset = Offset.Zero
        }
        onZoomChanged(newScale)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(imageId) {
                detectTapGestures(
                    onTap = { onTap() },
                    onDoubleTap = {
                        if (scale > 1f) {
                            scale = 1f
                            offset = Offset.Zero
                        } else {
                            scale = 2.5f
                        }
                        onZoomChanged(scale)
                    }
                )
            }
            .then(
                if (scale > 1f) {
                    Modifier.transformable(state = transformableState)
                } else {
                    Modifier
                }
            )
    ) {

        val blurBitmap = remember(blurHash) {
            blurHash?.let {
                try {
                    BlurHash.decodeToImageBitmap(it, 32, 32)
                } catch (_: Exception) {
                    null
                }
            }
        }

        if (blurBitmap != null) {
            Image(
                bitmap = blurBitmap,
                contentDescription = null,
                modifier = Modifier.matchParentSize(),
                contentScale = ContentScale.Crop
            )
        }

        AsyncImage(
            model = "${BASE_URL}api/files/${imageId}/download",
            contentDescription = null,
            imageLoader = imageLoader,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = animatedScale
                    scaleY = animatedScale
                    translationX = animatedOffset.x
                    translationY = animatedOffset.y
                }
        )
    }
}

@Composable
fun ImageItem(
    file: FileModel,
    isSelected: Boolean,
    onClick: (FileModel) -> Unit
) {
    Box(
        modifier = Modifier
            .width(40.dp)
            .height(60.dp)
            .clip(RoundedCornerShape(10.dp))
            .border(
                width = if (isSelected) 1.dp else 0.dp,
                color = Color.White,
                shape = RoundedCornerShape(10.dp)
            )
            .clickable { onClick(file) }
    ) {

        // 🔹 BlurHash Placeholder
        val blurBitmap = remember(file.blurHash) {
            file.blurHash.let {
                BlurHash.decodeToImageBitmap(it, 32, 32)
            }
        }

        if (blurBitmap != null) {
            Image(
                bitmap = blurBitmap,
                contentDescription = null,
                modifier = Modifier.matchParentSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            // fallback color / drawable
            Image(
                painter = painterResource(Res.drawable.ic_files),
                contentDescription = null,
                modifier = Modifier.matchParentSize()
            )
        }

        // 🔹 Real Image on top
        AsyncImage(
            model = file.displayLink,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}