package com.sallak.app.ui.screens.bottomBarScreens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sallak.app.domain.model.home.FileModel
import com.sallak.app.ui.components.dialogs.UploadProgressDialog
import com.sallak.app.ui.screens.home.HomeUiState
import com.sallak.app.utils.formatUploadDate
import org.jetbrains.compose.resources.painterResource
import sallak.composeapp.generated.resources.Res
import sallak.composeapp.generated.resources.ic_arrow_list_down
import sallak.composeapp.generated.resources.ic_arrow_list_up
import sallak.composeapp.generated.resources.ic_files
import sallak.composeapp.generated.resources.ic_search

@Composable
fun FilesScreen(
    state: HomeUiState,
    onDocPicker: () -> Unit,
    loadFiles: (Boolean) -> Unit
) {

    LaunchedEffect(Unit) {
        loadFiles(true)
    }

    if (state.isUploading) {
        UploadProgressDialog(
            progress = state.uploadProgress,
            uploaded = state.uploadedBytes.toInt(),
            total = state.totalBytes.toInt()
        )
    }

    var searchQuery by remember { mutableStateOf("") }
    var showRecent by remember { mutableStateOf(true) }

    val listState = rememberLazyListState()

    // 🔹 Pagination trigger
    LaunchedEffect(listState) {
        snapshotFlow { listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index }
            .collect { lastIndex ->
                val totalItems = state.filesList.size
                if (lastIndex == totalItems - 1) {
                    loadFiles(false)
                }
            }
    }

    // 🔹 Local filtering
    val filteredRecent = remember(searchQuery, state.recentFiles) {
        state.recentFiles.filter {
            it.name.contains(searchQuery, ignoreCase = true)
        }
    }

    val filteredFiles = remember(searchQuery, state.filesList) {
        state.filesList.filter {
            it.name.contains(searchQuery, ignoreCase = true)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {

        Column(modifier = Modifier.fillMaxSize()) {

            // 🔍 Search Bar
            SearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it }
            )

            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize()
            ) {

                // 🔹 Recently Added Section
                item {
                    SectionHeader(
                        title = "Recently added",
                        isExpanded = showRecent,
                        onToggle = { showRecent = !showRecent }
                    )
                }

                if (showRecent) {
                    items(filteredRecent) { file ->
                        FileItem(file)
                    }
                }

                // 🔹 All Files Section
                item {
                    Text(
                        text = "All Files",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(16.dp)
                    )
                }

                items(filteredFiles) { file ->
                    FileItem(file)
                }

                // 🔹 Loader
                if (state.filesLoading) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit
) {
    Box(
        modifier = Modifier
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .fillMaxWidth()
            .height(50.dp)
            .clip(RoundedCornerShape(30.dp))
            .background(Color(0xFF1C1C1E)) // Dark background
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {

            Icon(
                painter = painterResource(Res.drawable.ic_search),
                contentDescription = null,
                tint = Color.Gray,
                modifier = Modifier.size(20.dp)
            )

            Spacer(modifier = Modifier.width(10.dp))

            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = TextStyle(
                    color = Color.White,
                    fontSize = 16.sp
                ),
                modifier = Modifier.fillMaxWidth(),
                cursorBrush = SolidColor(Color.White),
                decorationBox = { innerTextField ->
                    if (query.isEmpty()) {
                        Text(
                            text = "Search...",
                            color = Color.Gray,
                            fontSize = 16.sp
                        )
                    }
                    innerTextField()
                }
            )
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    isExpanded: Boolean,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle() }
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.weight(1f)
        )

        Image(
            painter = if (isExpanded)
                painterResource(Res.drawable.ic_arrow_list_up)
            else
                painterResource(Res.drawable.ic_arrow_list_down),
            contentDescription = null
        )
    }
}

@Composable
fun FileItem(file: FileModel) {

    Column (
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
    ) {

        Text(
            modifier = Modifier.padding(bottom = 3.dp),
            text = formatUploadDate(file.uploadedAt),
            style = MaterialTheme.typography.bodySmall,
            color = Color.Gray
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.DarkGray, RoundedCornerShape(12.dp))
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Icon(
                painter = painterResource(Res.drawable.ic_files),
                contentDescription = null,
                tint = Color.LightGray
            )

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = file.originalName,
                color = Color.White
            )
        }
    }
}