package com.sallak.app.ui.screens.bottomBarScreens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.sallak.app.domain.model.home.AlbumModel
import com.sallak.app.domain.model.home.SectionModel
import com.sallak.app.ui.components.dialogs.AddItemDialog
import com.sallak.app.ui.components.dialogs.InfoDialog
import com.sallak.app.ui.components.dialogs.MenuDialog
import com.sallak.app.ui.screens.home.DialogState
import com.sallak.app.ui.screens.home.HomeUiState
import com.sallak.app.ui.theme.badge_background
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import sallak.composeapp.generated.resources.Res
import sallak.composeapp.generated.resources.add_album
import sallak.composeapp.generated.resources.add_section
import sallak.composeapp.generated.resources.ic_add_section
import sallak.composeapp.generated.resources.ic_album

@Composable
fun AlbumsScreen(
    state: HomeUiState,
    getSectionsList: () -> Unit,
    onAlbumPress: (String) -> Unit,
    onAddSection: (String) -> Unit,
    onAddAlbum: (String, String) -> Unit,
    onDeleteItem: (String, Boolean) -> Unit,  //id, isAlbum (false = section)
    onRenameItem: (String, String, Boolean) -> Unit //id, name, isAlbum (false = section)
) {

    var name by remember { mutableStateOf("") }
    var dialogState by remember { mutableStateOf<DialogState>(DialogState.Hidden) }

    LaunchedEffect(Unit) {
        getSectionsList()
    }

    when (val state = dialogState) {

        is DialogState.AddSection,
        is DialogState.AddAlbum,
        is DialogState.Rename -> {

            val isRename = state is DialogState.Rename

            AddItemDialog(
                title = when (state) {
                    is DialogState.AddSection -> stringResource(Res.string.add_section)
                    is DialogState.AddAlbum -> stringResource(Res.string.add_album)
                    is DialogState.Rename -> "Rename"
                },
                name = name,
                onNameChange = { name = it },
                onSubmit = {

                    when (state) {

                        is DialogState.AddSection -> onAddSection(name)

                        is DialogState.AddAlbum -> onAddAlbum(name, state.sectionId)

                        is DialogState.Rename -> {
                            onRenameItem(state.id, name, state.isAlbum)
                        }

                    }

                    name = ""
                    dialogState = DialogState.Hidden
                },
                onDismiss = {
                    dialogState = DialogState.Hidden
                }
            )
        }

        is DialogState.Menu -> {

            MenuDialog(
                title = state.name,
                onAddToAlbum = { /* TODO */ },

                onRename = {
                    name = state.name // ✅ prefill
                    dialogState = DialogState.Rename(
                        id = state.id,
                        name = state.name,
                        isAlbum = state.isAlbum
                    )
                },

                onShare = { /* TODO */ },
                onDownload = { /* TODO */ },
                onSend = { /* TODO */ },

                onDelete = {
                    dialogState = DialogState.Delete(
                        id = state.id,
                        isAlbum = state.isAlbum
                    )
                },

                onDismiss = { dialogState = DialogState.Hidden }
            )
        }

        is DialogState.Delete -> {

            InfoDialog(
                title = "Are you sure you want to delete?",
                positiveBtnText = "Delete",
                negativeBtnText = "Cancel",
                onConfirm = {
                    onDeleteItem(state.id, state.isAlbum)
                    dialogState = DialogState.Hidden
                },
                onCancel = {
                    dialogState = DialogState.Hidden
                }
            )
        }

        DialogState.Hidden -> Unit
    }

    Column {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {

            items(state.sections) { section ->
                SectionItem(
                    section = section,
                    onAddAlbum = { sectionId ->
                        dialogState = DialogState.AddAlbum(sectionId)
                    },
                    onAlbumPress = onAlbumPress,
                    onAlbumLongPressed = { id, name ->
                        dialogState = DialogState.Menu(
                            id = id,
                            name = name,
                            isAlbum = false
                        )
                    }
                )
            }

            item {
                Text(
                    text = "+ Add section",
                    color = Color(0xFFD4FF3F),
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .clickable { dialogState = DialogState.AddSection }
                )
            }
        }
    }
}

@Composable
fun SectionItem(
    section: SectionModel,
    onAddAlbum: (String) -> Unit,
    onAlbumPress: (String) -> Unit,
    onAlbumLongPressed: (String, String) -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        // Header (Title + Add button)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                modifier = Modifier.combinedClickable(
                    onClick = {},
                    onLongClick = { onAlbumLongPressed(section.id, section.name)}
                ),
                text = section.name,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White
            )

            IconButton(onClick = { onAddAlbum(section.id) }) {
                Image(
                    painter = painterResource(Res.drawable.ic_add_section),
                    contentDescription = "",
                )
            }
        }

        // Albums Grid Inside section list.
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            section.albums.forEach { album ->
                AlbumItem(
                    album = album,
                    onAlbumPress = onAlbumPress,
                    itemLongPress = { onAlbumLongPressed(album.id, album.name) }
                )
            }
        }
    }
}

@Composable
fun AlbumItem(
    album: AlbumModel,
    onAlbumPress: (String) -> Unit,
    itemLongPress: () -> Unit
) {

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(badge_background)
            .combinedClickable(
                onClick = { onAlbumPress(album.id) },
                onLongClick = { itemLongPress() }
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Image(
            painter = painterResource(Res.drawable.ic_album),
            contentDescription = "",
        )

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = album.name,
            color = Color.White,
            style = MaterialTheme.typography.bodySmall
        )
    }
}