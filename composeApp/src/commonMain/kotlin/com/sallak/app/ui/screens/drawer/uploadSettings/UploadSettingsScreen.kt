package com.sallak.app.ui.screens.drawer.uploadSettings

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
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