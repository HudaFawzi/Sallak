package com.sallak.app.ui.screens.drawer.uploadSettings

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sallak.app.domain.background.UploadQueueItem
import com.sallak.app.domain.background.UploadStatus
import com.sallak.app.ui.screens.home.SettingItem
import com.sallak.app.utils.UploadOption
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel
import sallak.composeapp.generated.resources.Res
import sallak.composeapp.generated.resources.ic_arrow_next
import sallak.composeapp.generated.resources.ic_drawer_close
import sallak.composeapp.generated.resources.ic_tick

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AutoUploadDownloadScreen(
    onBack: () -> Unit,
    viewModel: AutoTransferViewModel = koinViewModel()
) {

    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedIndex by remember { mutableStateOf<Int?>(null) }
    val sheetState = rememberModalBottomSheetState()

    LaunchedEffect(Unit) {
        viewModel.loadSettings()
    }

    val items = state.settings?.let {
        listOf(
            SettingItem("Photos", it.photos),
            SettingItem("Video", it.video),
            SettingItem("Audio", it.audio),
            SettingItem("Files", it.files)
        )
    } ?: emptyList()

    Box (
        modifier = Modifier
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF1C1C1E))
                .verticalScroll(rememberScrollState())
        ) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(top = 10.dp, start = 16.dp, end = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Auto upload/download",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )

                IconButton(
                    onClick = onBack,
                    modifier = Modifier.align(Alignment.CenterStart)
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_drawer_close),
                        contentDescription = null,
                        tint = Color.White
                    )
                }
            }

            UploadQueueSection(
                uploads = state.uploads,
                onCancel = viewModel::cancelUpload
            )

            items.forEachIndexed { index, item ->
                SettingRow(
                    title = item.title,
                    value = item.option.name,
                    onClick = { selectedIndex = index }
                )
            }
        }

        if (selectedIndex != null && items.isNotEmpty()) {

            ModalBottomSheet(
                onDismissRequest = { selectedIndex = null },
                sheetState = sheetState
            ) {

                OptionSheet(
                    selected = items[selectedIndex!!].option,
                    onSelect = { option ->

                        val type = when (selectedIndex) {
                            0 -> "photos"
                            1 -> "video"
                            2 -> "audio"
                            3 -> "files"
                            else -> ""
                        }

                        viewModel.updateSetting(type, option)

                        selectedIndex = null
                    }
                )
            }
        }
    }
}

@Composable
private fun UploadQueueSection(
    uploads: List<UploadQueueItem>,
    onCancel: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Text(
            text = "Background uploads",
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        if (uploads.isEmpty()) {
            Text(
                text = "No uploads running",
                color = Color.Gray,
                fontSize = 14.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF2C2C2E))
                    .padding(16.dp)
            )
            return
        }

        uploads.take(10).forEach { upload ->
            UploadQueueRow(
                upload = upload,
                onCancel = onCancel
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun UploadQueueRow(
    upload: UploadQueueItem,
    onCancel: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF2C2C2E))
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = upload.fileName,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = upload.status.label,
                    color = upload.status.color,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            if (upload.isActive) {
                TextButton(onClick = { onCancel(upload.id) }) {
                    Text("Cancel")
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LinearProgressIndicator(
            progress = { upload.progress / 100f },
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = "${upload.progress}%  ${formatBytes(upload.uploadedBytes)} / ${formatBytes(upload.totalBytes)}",
            color = Color.Gray,
            fontSize = 12.sp,
            modifier = Modifier.padding(top = 6.dp)
        )

        upload.error?.let { error ->
            Text(
                text = error,
                color = Color(0xFFFF6B6B),
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

private val UploadStatus.label: String
    get() = when (this) {
        UploadStatus.QUEUED -> "Queued"
        UploadStatus.UPLOADING -> "Uploading"
        UploadStatus.RETRYING -> "Retrying"
        UploadStatus.COMPLETED -> "Completed"
        UploadStatus.FAILED -> "Failed"
        UploadStatus.CANCELED -> "Canceled"
    }

private val UploadStatus.color: Color
    get() = when (this) {
        UploadStatus.QUEUED -> Color(0xFFFFC857)
        UploadStatus.UPLOADING -> Color(0xFF4DA3FF)
        UploadStatus.RETRYING -> Color(0xFFFFC857)
        UploadStatus.COMPLETED -> Color(0xFF5AD67D)
        UploadStatus.FAILED -> Color(0xFFFF6B6B)
        UploadStatus.CANCELED -> Color.Gray
    }

private fun formatBytes(bytes: Long): String {
    if (bytes <= 0L) return "0 B"
    val kb = bytes / 1024.0
    if (kb < 1024) return "${kb.toInt()} KB"
    val mb = kb / 1024.0
    if (mb < 1024) return "${(mb * 10).toInt() / 10.0} MB"
    val gb = mb / 1024.0
    return "${(gb * 10).toInt() / 10.0} GB"
}

@Composable
fun SettingRow(
    title: String,
    value: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp, horizontal = 16.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF2C2C2E))
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            color = Color.White,
            modifier = Modifier.weight(1f)
        )

        Text(
            modifier = Modifier.padding(end = 10.dp),
            text = value,
            color = Color.Gray
        )

        Image(
            painter = painterResource(Res.drawable.ic_arrow_next),
            contentDescription = "",
        )
    }
}

@Composable
fun OptionSheet(
    selected: UploadOption,
    onSelect: (UploadOption) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {

        OptionItem("Off", selected == UploadOption.OFF) {
            onSelect(UploadOption.OFF)
        }

        OptionItem("Wi-Fi", selected == UploadOption.WIFI) {
            onSelect(UploadOption.WIFI)
        }

        OptionItem("Wi-Fi and cellular", selected == UploadOption.WIFI_CELLULAR) {
            onSelect(UploadOption.WIFI_CELLULAR)
        }
    }
}

@Composable
fun OptionItem(
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            color = Color.White,
            modifier = Modifier.weight(1f)
        )

        if (isSelected) {
            Image(
                painter = painterResource(Res.drawable.ic_tick),
                contentDescription = ""
            )
        }
    }
}
