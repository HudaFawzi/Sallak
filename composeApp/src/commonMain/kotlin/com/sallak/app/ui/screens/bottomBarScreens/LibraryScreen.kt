package com.sallak.app.ui.screens.bottomBarScreens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.sallak.app.domain.model.home.FileModel
import com.sallak.app.ui.components.dialogs.AlertMessageDialog
import com.sallak.app.ui.components.dialogs.ImageSourceOptionDialog
import com.sallak.app.ui.components.dialogs.UploadProgressDialog
import com.sallak.app.ui.screens.home.HomeUiState
import com.sallak.app.ui.screens.home.findAlbumName
import com.sallak.app.ui.theme.SallakTheme
import com.sallak.app.ui.theme.off_white
import com.sallak.app.utils.Logger
import com.sallak.app.utils.detectPinchGestures
import com.sallak.app.utils.hashBlur.BlurHash
import com.sallak.app.utils.pinchZoom.PinchZoomGridScope
import org.jetbrains.compose.resources.painterResource
import sallak.composeapp.generated.resources.Res
import sallak.composeapp.generated.resources.ic_back_btn
import sallak.composeapp.generated.resources.ic_btn_search
import sallak.composeapp.generated.resources.ic_files

@Composable
fun LibraryScreen(
    state: HomeUiState,
    loadNextPage: (Boolean) -> Unit,
    onUploadSelectedImage: () -> Unit,
    clearSelectedImage: () -> Unit,
    setOnLaunchSetting: (Boolean) -> Unit = {},
    setImageSourceOptionDialog: (Boolean) -> Unit = {},
    setPermissionRationalDialog: (Boolean) -> Unit = {},
    launchGallery: () -> Unit,
    launchCamera: () -> Unit,
    onPreviewImage: (String, String, String, String, String) -> Unit,
    onBackPressed: () -> Unit = {}
) {

    LaunchedEffect(Unit) {
        if (state.libraryFilesList.isEmpty() || state.selectedAlbumId.isNotEmpty()) {
            loadNextPage(true)
        }
    }

    if (state.imageSourceOptionDialog) {
        ImageSourceOptionDialog(
            imageBitmap = state.imageBitmap,
            onGalleryRequest = launchGallery,
            onCameraRequest = launchCamera,
            onClearImage = clearSelectedImage,
            onDismissRequest = {
                setImageSourceOptionDialog(false)
                clearSelectedImage()
            },
            onUploadClick = {
                setImageSourceOptionDialog(false)
                onUploadSelectedImage()
            },
        )
    }

    if (state.permissionRationalDialog) {
        AlertMessageDialog(
            title = "Permission Required",
            message = "To set your profile picture, please grant this permission. You can manage permissions in your device settings.",
            positiveButtonText = "Settings",
            negativeButtonText = "Cancel",
            onPositiveClick = {
                setPermissionRationalDialog(false)
                setOnLaunchSetting(true)
            },
            onNegativeClick = {
                setPermissionRationalDialog(false)
            })

    }

    if (state.isUploading) {
        UploadProgressDialog(
            progress = state.uploadProgress,
            uploaded = state.uploadedBytes.toInt(),
            total = state.totalBytes.toInt()
        )
    }

    // ✅ Pagination trigger
    val gridState = rememberLazyGridState()
    LaunchedEffect(gridState) {
        snapshotFlow { gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index }
            .collect { lastIndex ->
                val totalItems = state.filesList.size
                if (lastIndex == totalItems - 1) {
                    loadNextPage(false)
                }
            }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .then(
                if (state.selectedAlbumId.isNotEmpty()) {
                    Modifier.statusBarsPadding()
                } else {
                    Modifier
                }
            )
            .padding(horizontal = 10.dp)
    ) {

        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            when {
                state.isLoading -> {
                    if (state.libraryFilesList.isEmpty()) {
                        // 🔹 Full screen loader
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }

                state.hasLoadedOnce && state.libraryFilesList.isEmpty() -> {

                    Column {

                        if (state.selectedAlbumId.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 10.dp)
                            ) {

                                // 🔹 Left Icon
                                IconButton(
                                    onClick = { onBackPressed() },
                                    modifier = Modifier.align(Alignment.CenterStart)
                                ) {
                                    Icon(
                                        modifier = Modifier.size(38.dp),
                                        painter = painterResource(Res.drawable.ic_back_btn),
                                        contentDescription = null,
                                        tint = Color.White
                                    )
                                }

                                Text(
                                    modifier = Modifier.align(Alignment.Center),
                                    text = state.sections.findAlbumName(state.selectedAlbumId),
                                    color = Color.White,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    style = TextStyle(
                                        lineHeight = 1.em,
                                        lineHeightStyle = LineHeightStyle(
                                            alignment = LineHeightStyle.Alignment.Center,
                                            trim = LineHeightStyle.Trim.Both
                                        )
                                    )
                                )

                                Text(
                                    modifier = Modifier.align(Alignment.CenterEnd),
                                    text = "",
                                    color = Color.White,
                                    fontSize = 15.sp
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 24.dp)
                        ) {

                            // 🔹 Center Content
                            Column(
                                modifier = Modifier
                                    .align(Alignment.Center),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {

                                Text(
                                    text = "Sync your data now",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = off_white,
                                    fontWeight = FontWeight.SemiBold
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                Text(
                                    text = "Copy or Move your data here",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = off_white,
                                    fontWeight = FontWeight.Medium
                                )

                            }

                            // 🔹 Bottom Section
                            if (state.selectedAlbumId.isEmpty()) {
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(bottom = 32.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {

                                    Text(
                                        text = state.usedStorageLabel, // e.g. "5.00 GB"
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )

                                    Text(
                                        text = "Trial Plan",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold
                                    )

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Text(
                                        text = "Upgrade Now",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }

                else -> {
                    // 🔹 Content

                    Column {

                        if (state.selectedAlbumId.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 10.dp)
                            ) {

                                // 🔹 Left Icon
                                IconButton(
                                    onClick = { onBackPressed() },
                                    modifier = Modifier.align(Alignment.CenterStart)
                                ) {
                                    Icon(
                                        modifier = Modifier.size(38.dp),
                                        painter = painterResource(Res.drawable.ic_back_btn),
                                        contentDescription = null,
                                        tint = Color.White
                                    )
                                }

                                Text(
                                    modifier = Modifier.align(Alignment.Center),
                                    text = state.sections.findAlbumName(state.selectedAlbumId),
                                    color = Color.White,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    style = TextStyle(
                                        lineHeight = 1.em,
                                        lineHeightStyle = LineHeightStyle(
                                            alignment = LineHeightStyle.Alignment.Center,
                                            trim = LineHeightStyle.Trim.Both
                                        )
                                    )
                                )

                                Text(
                                    modifier = Modifier.align(Alignment.CenterEnd),
                                    text = "",
                                    color = Color.White,
                                    fontSize = 15.sp
                                )
                            }
                        }

                        LibraryGrid(
                            filesList = state.libraryFilesList,
                            onPreviewImage = { id, name, albumId, albumName, uploadedAt ->
                                onPreviewImage(id, name, albumId, albumName, uploadedAt)
                            }
                        )
                    }
                }
            }
        }

        if (state.selectedAlbumId.isNotEmpty()) {
            Image(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(end = 16.dp, bottom = 16.dp)
                    .size(42.dp)
                    .clickable { setImageSourceOptionDialog(true) },
                painter = painterResource(Res.drawable.ic_btn_search),
                contentDescription = ""
            )
        }
    }
}

@Composable
fun LibraryGrid(
    filesList: List<FileModel>,
    onPreviewImage: (String, String, String, String, String) -> Unit
) {
    var level by remember { mutableStateOf(2) }

    // 🔹 Reusable animations
    val enterAnim = /*scaleIn(
        animationSpec = tween(150)
    ) +*/ fadeIn(
        animationSpec = tween(150)
    )

    val exitAnim = scaleOut(
        targetScale = 0.85f,
        animationSpec = tween(
            durationMillis = 150,
            easing = FastOutLinearInEasing
        )
    )

    // 🔹 Levels config
    val levels = listOf(
        2 to (1 to 0), // columns to (next, previous)
        3 to (2 to 0),
        4 to (3 to 1),
        5 to (4 to 2),
        6 to (4 to 3)
    )

    levels.forEachIndexed { index, (columns, nav) ->
        val (nextLevel, previousLevel) = nav

        AnimatedVisibility(
            visible = level == index,
            enter = enterAnim,
            exit = exitAnim
        ) {
            ImageGrid(
                fileList = filesList,
                columns = columns,
                nextLevel = nextLevel,
                previousLevel = previousLevel,
                onLevelChange = { level = it },
                onPreviewImage = onPreviewImage
            )
        }
    }
}

fun LazyGridScope.galleryItems(
    pinchGridScope: PinchZoomGridScope,
    filesList: List<FileModel>,
    onPreviewImage: (String, String, String, String, String) -> Unit
) {
    with(pinchGridScope) {

        items(count = filesList.size) {
            ImageItem(
                index = it,
                modifier = Modifier,
                item = filesList[it],
                onPreviewImage = onPreviewImage
            )
        }
    }
}

@Composable
fun PinchZoomGridScope.ImageItem(
    index: Int,
    modifier: Modifier = Modifier,
    item: FileModel,
    onPreviewImage: (String, String, String, String, String) -> Unit

) {
    Box(
        modifier = modifier.clickable {
                onPreviewImage(
                    item.id,
                    item.name,
                    item.albumId,
                    item.albumName,
                    item.uploadedAt
                )
            }
    ) {

        AsyncImage(
            model = item.displayLink,
            contentDescription = null,
            modifier = Modifier
                .pinchItem(key = index)
                .fillMaxWidth()
                .aspectRatio(1f)
        )
    }
}


@Composable
private fun ImageGrid(
    fileList: List<FileModel>,
    columns: Int,
    nextLevel: Int,
    previousLevel: Int,
    onLevelChange: (Int) -> Unit,
    onPreviewImage: (String, String, String, String, String) -> Unit
) {

    var zoom by remember(columns) { mutableStateOf(1f) }
    val zoomTransition: Float by animateFloatAsState(
        zoom,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        )
    )
    LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectPinchGestures(
                    pass = PointerEventPass.Initial,
                    onGesture = { _: Offset, newZoom: Float ->
                        val newScale = (zoom * newZoom)
                        if (newScale > 1.25f) {
                            onLevelChange.invoke(previousLevel)
                        } else if (newScale < 0.75f) {
                            onLevelChange.invoke(nextLevel)
                        } else {
                            zoom = newScale
                        }
                    },
                    onGestureEnd = { zoom = 1f }
                )
            }
            .graphicsLayer {
                scaleX = zoomTransition
                scaleY = zoomTransition
            }
    ) {

        items(fileList) { item ->

            Box(
                modifier = Modifier
                    .aspectRatio(1f)
                    .padding(1.dp)
                    .animateItem()
                    .clickable {
                        onPreviewImage(
                            item.id,
                            item.name,
                            item.albumId,
                            item.albumName,
                            item.uploadedAt
                        )
                    }
            ) {

                // 🔹 BlurHash Placeholder
                val blurBitmap = remember(item.blurHash) {
                    item.blurHash.let {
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
                if (item.displayLink.isNotEmpty()) {
                    AsyncImage(
                        model = item.displayLink,
                        contentDescription = null,
                        modifier = Modifier.matchParentSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            }
        }
    }
}

@Preview
@Composable
fun LibraryScreenPreview() {
    SallakTheme {
        Surface {
            LibraryScreen(
                state = HomeUiState(),
                loadNextPage = {},
                onUploadSelectedImage = {},
                clearSelectedImage = {},
                setOnLaunchSetting = {},
                setImageSourceOptionDialog = {},
                setPermissionRationalDialog = {},
                launchGallery = {},
                launchCamera = {},
                onPreviewImage = { _, _, _, _, _ -> },
                onBackPressed = {}
            )
        }
    }
}