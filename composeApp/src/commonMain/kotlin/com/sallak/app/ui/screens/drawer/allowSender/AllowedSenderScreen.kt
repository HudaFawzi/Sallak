package com.sallak.app.ui.screens.drawer.allowSender

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sallak.app.domain.model.drawer.AllowedSenderModel
import com.sallak.app.ui.components.CountryPickerBottomSheet
import com.sallak.app.ui.components.dialogs.RequestNewSenderDialog
import com.sallak.app.ui.theme.Blue
import com.sallak.app.ui.theme.green
import com.sallak.app.ui.theme.md_theme_outline_variant
import com.sallak.app.ui.theme.md_theme_primary
import com.sallak.app.utils.AllowedSenderStatus
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel
import sallak.composeapp.generated.resources.Res
import sallak.composeapp.generated.resources.ic_add
import sallak.composeapp.generated.resources.ic_back_btn
import sallak.composeapp.generated.resources.ic_bin
import sallak.composeapp.generated.resources.ic_drawer_close

@Composable
fun AllowedSenderScreen(
    onBack: () -> Unit,
    viewModel: AllowedSenderViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.loadSenders()
    }

    CountryPickerBottomSheet(
        showBottomSheet = state.showCountryPicker,
        countryList = state.countries,
        onConfirmClick = viewModel::onCountrySelected,
        onDismissClick = viewModel::onDismissCountryPicker,
        languageCode = viewModel.languageCode(),
        modifier = Modifier.fillMaxWidth(),
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1C1C1E))
    ) {

        Column(
            modifier = Modifier.fillMaxSize()
        ) {

            // 🔹 Top Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(top = 10.dp, start = 16.dp, end = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Allowed Senders",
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

            Spacer(modifier = Modifier.height(16.dp))

            // 🔹 List
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.senders) { sender ->
                    SenderItem(
                        sender = sender,
                        onDelete = viewModel::deleteSender,
                        onToggle = { sender, newValue ->
                            viewModel.toggleSender(
                                allowedUserId = sender.userId,
                                isEnabled = newValue
                            )
                        },
                        onBackAllowSender = {
                            viewModel.requestAllowSender(
                                it.countryCode.removePrefix("+"),
                                it.mobile,
                                it.contactName
                            )
                        }
                    )
                }
            }
        }

        // 🔹 Bottom Button
        Button(
            onClick = { viewModel.toggleDialog(true) },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(16.dp)
                .fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFD6F04A)
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(
                painter = painterResource(Res.drawable.ic_add),
                contentDescription = null
            )
            Spacer(Modifier.width(8.dp))
            Text(
                textAlign = TextAlign.Start,
                text = "Create new contact",
                color = Color.Black,
                fontWeight = FontWeight.SemiBold
            )
        }
    }

    // Dialog
    if (state.showDialog) {
        RequestNewSenderDialog(
            country = state.selectedCountry,
            onDismiss = { viewModel.toggleDialog(false) },
            onSubmit = { code, mobile, name ->
                viewModel.requestAllowSender(code.removePrefix("+"), mobile, name)
                viewModel.toggleDialog(false)
            },
            onToggleCountryPicker = viewModel::onToggleCountryPicker
        )
    }

    // Loader
    if (state.isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = Color.White)
        }
    }
}

@Composable
fun SenderItem(
    sender: AllowedSenderModel,
    onDelete: (Int) -> Unit,
    onToggle: (AllowedSenderModel, Boolean) -> Unit,
    onBackAllowSender: (AllowedSenderModel) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = Color(0xFF2C2C2E),
                shape = RoundedCornerShape(10.dp)
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = sender.contactName,
                color = Color.White,
                fontSize = 17.sp,
                maxLines = 1,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = sender.fullMobile,
                color = md_theme_primary,
                fontSize = 12.sp,
                maxLines = 1,
                fontWeight = FontWeight.Normal
            )
        }

        // 🔹 Right Side Actions
        when (sender.status.lowercase()) {

            AllowedSenderStatus.PENDING.name.lowercase() -> {
                if (sender.requestedByOther) {
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 3.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Blue)
                            .clickable { onBackAllowSender(sender) }
                            .padding(horizontal = 6.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Accept",
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                } else {
                    Text(
                        text = "Pending",
                        color = md_theme_outline_variant,
                        modifier = Modifier.padding(end = 8.dp),
                        fontSize = 13.sp,
                        maxLines = 1,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            AllowedSenderStatus.ACTIVE.name.lowercase() -> {
                Switch(
                    checked = sender.isEnabled,
                    onCheckedChange = { newValue ->
                        onToggle(sender, newValue)
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = green
                    )
                )
            }

            AllowedSenderStatus.REJECTED.name.lowercase() -> {
                Text(
                    text = "Rejected",
                    color = md_theme_outline_variant,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        IconButton(onClick = { onDelete(sender.userId) }) {
            Icon(
                painter = painterResource(Res.drawable.ic_bin),
                contentDescription = null,
                tint = Color.Red
            )
        }
    }
}