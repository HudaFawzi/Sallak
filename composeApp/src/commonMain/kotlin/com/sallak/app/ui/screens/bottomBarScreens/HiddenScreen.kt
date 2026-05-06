package com.sallak.app.ui.screens.bottomBarScreens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.sallak.app.domain.model.home.FileModel
import com.sallak.app.domain.model.home.LibraryAction
import com.sallak.app.domain.model.imagePreview.ImagePreviewEvent
import com.sallak.app.ui.components.dialogs.UploadProgressDialog
import com.sallak.app.ui.screens.home.HomeUiState
import com.sallak.app.ui.screens.home.HomeViewModel
import com.sallak.app.ui.screens.home.findAlbumName
import com.sallak.app.ui.theme.off_white
import com.sallak.app.utils.Logger
import com.sallak.app.utils.detectPinchGestures
import com.sallak.app.utils.hashBlur.BlurHash
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel
import sallak.composeapp.generated.resources.Res
import sallak.composeapp.generated.resources.ic_back_btn
import sallak.composeapp.generated.resources.ic_selection_tick

@Composable
fun HiddenScreen(
    state: HomeUiState,
    getTrashFiles: (Boolean) -> Unit,
    clearSelection: () -> Unit,
    selectAll: () -> Unit,
    deleteSelected: () -> Unit,
    restoreSelected: () -> Unit,
    onItemClick: (String) -> Unit,
    onLongPress: (String) -> Unit
) {

    LaunchedEffect(Unit) {
        getTrashFiles(true)
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        when {
            state.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            else -> {
                // 🔹 Content
                Column(modifier = Modifier.fillMaxSize()) {
                    // 🔥 Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp, bottom = 16.dp)
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {

                        Text(
                            text = if (state.isSelectionMode)
                                "${state.selectedIds.size} selected"
                            else "Recently Deleted",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )

                        if (state.isSelectionMode) {
                            Text(
                                text = "Cancel",
                                modifier = Modifier.clickable {
                                    clearSelection()
                                },
                                fontWeight = FontWeight.Medium,
                                fontSize = 17.sp
                            )
                        }
                    }

                    // 🔥 Actions Row
                    if (state.isSelectionMode) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .padding(bottom = 15.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {

                            Text(
                                text = "Select All",
                                Modifier.clickable { selectAll() },
                                fontWeight = FontWeight.Medium,
                                fontSize = 15.sp
                            )

                            Text(
                                text = "Delete",
                                Modifier.clickable { deleteSelected() },
                                fontWeight = FontWeight.Medium,
                                fontSize = 15.sp
                            )

                            Text(
                                text = "Restore",
                                Modifier.clickable { restoreSelected() },
                                fontWeight = FontWeight.Medium,
                                fontSize = 15.sp
                            )
                        }
                    }

                    // 🔥 Grid (Reuse yours)
                    LibraryGridSelectable(
                        filesList = state.hiddenFiles,
                        selectedIds = state.selectedIds,
                        isSelectionMode = state.isSelectionMode,
                        onClick = { id ->
                            onItemClick(id)
                        },
                        onLongPress = { id ->
                            onLongPress(id)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun LibraryGridSelectable(
    filesList: List<FileModel>,
    selectedIds: Set<String>,
    isSelectionMode: Boolean,
    onClick: (String) -> Unit,
    onLongPress: (String) -> Unit
) {
    var level by remember { mutableStateOf(2) }

    // 🔹 Reusable animations
    val enterAnim = scaleIn(
        animationSpec = tween(150)
    ) + fadeIn(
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
            ImageGridSelectable(
                imageList = filesList,
                columns = columns,
                nextLevel = nextLevel,
                previousLevel = previousLevel,
                selectedIds = selectedIds,
                isSelectionMode = isSelectionMode,
                onClick = onClick,
                onLongPress = onLongPress,
                onLevelChange = { level = it },
            )
        }
    }
}

@Composable
private fun ImageGridSelectable(
    imageList: List<FileModel>,
    columns: Int,
    selectedIds: Set<String>,
    isSelectionMode: Boolean,
    onClick: (String) -> Unit,
    onLongPress: (String) -> Unit,
    nextLevel: Int,
    previousLevel: Int,
    onLevelChange: (Int) -> Unit,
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

        items(imageList, key = { it.id }) { item ->

            val isSelected = selectedIds.contains(item.id)

            Box(
                modifier = Modifier
                    .aspectRatio(1f)
                    .padding(2.dp)
                    .combinedClickable(
                        onClick = { onClick(item.id) },
                        onLongClick = { onLongPress(item.id) }
                    )
            ) {

                // 🔹 Your BlurHash + Image stays SAME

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
                }

                AsyncImage(
                    model = item.displayLink,
                    contentDescription = null,
                    modifier = Modifier.matchParentSize(),
                    contentScale = ContentScale.Crop
                )

                // 🔥 Selection UI
                if (isSelectionMode) {

                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                if (isSelected)
                                    Color.Black.copy(alpha = 0.5f)
                                else Color.Transparent
                            )
                    )

                    if (isSelected) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_selection_tick),
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(6.dp)
                        )
                    }
                }
            }
        }
    }
}

