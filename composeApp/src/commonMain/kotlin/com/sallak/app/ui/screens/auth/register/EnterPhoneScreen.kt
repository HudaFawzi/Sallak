package com.sallak.app.ui.screens.auth.register

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sallak.app.ui.components.CountryPickerBottomSheet
import com.sallak.app.ui.components.LabeledTextField
import com.sallak.app.ui.components.TextWithIcon
import com.sallak.app.ui.theme.SallakTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import sallak.composeapp.generated.resources.Res
import sallak.composeapp.generated.resources.all_rights_reserved
import sallak.composeapp.generated.resources.error_mobile_invalid
import sallak.composeapp.generated.resources.ic_arrow_back_24dp
import sallak.composeapp.generated.resources.ic_arrow_drop_down_8dp
import sallak.composeapp.generated.resources.img_logo
import sallak.composeapp.generated.resources.mobile_no
import sallak.composeapp.generated.resources.next

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EnterPhoneScreen(
    onBackArrowClicked: () -> Unit,
    onProceedClicked: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RegisterViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.isOtpSent) {
        if (state.isOtpSent) {
            viewModel.onOtpSentConsumed()
            onProceedClicked()
        }
    }

    Column(modifier = modifier) {
        CenterAlignedTopAppBar(
            title = {}, navigationIcon = {
                IconButton(onClick = onBackArrowClicked) {
                    Image(
                        painter = painterResource(Res.drawable.ic_arrow_back_24dp),
                        contentDescription = "",
                    )
                }
            }, modifier = Modifier.fillMaxWidth()
        )
        EnterPhoneScreenContent(
            state = state,
            onMobileNoChanged = viewModel::onMobileNoChanged,
            onToggleCountryPicker = viewModel::onToggleCountryPicker,
            onSubmitClicked = viewModel::onSubmitPhone,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .weight(1f),
        )
    }

    CountryPickerBottomSheet(
        showBottomSheet = state.showCountryPicker,
        countryList = state.countries,
        onConfirmClick = viewModel::onCountrySelected,
        onDismissClick = viewModel::onDismissCountryPicker,
        languageCode = viewModel.languageCode(),
    )
}

@Composable
private fun EnterPhoneScreenContent(
    state: RegisterUiState,
    onMobileNoChanged: (String) -> Unit,
    onToggleCountryPicker: () -> Unit,
    onSubmitClicked: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(WindowInsets.safeDrawing.asPaddingValues()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(Res.drawable.img_logo),
            contentDescription = "App Logo",
            modifier = Modifier
                .padding(top = 16.dp)
                .align(Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(64.dp))

        LabeledTextField(
            modifier = Modifier.fillMaxWidth(0.9f),
            label = stringResource(Res.string.mobile_no),
            value = state.mobileNo,
            onValueChange = onMobileNoChanged,
            keyboardType = KeyboardType.Phone,
            errorMessage = state.mobileError,
            leadingIcon = {
                Row {
                    TextWithIcon(
                        text = {
                            Text(
                                text = "${state.flag} ${state.dialCode}",
                                style = MaterialTheme.typography.bodyLarge,
                            )
                        },
                        trailingIcon = {
                            Image(
                                painter = painterResource(Res.drawable.ic_arrow_drop_down_8dp),
                                contentDescription = null,
                            )
                        },
                        iconPadding = 8.dp,
                        modifier = Modifier
                            .clickable { onToggleCountryPicker() }
                            .padding(horizontal = 8.dp),
                    )
                    VerticalDivider(
                        modifier = Modifier.height(24.dp),
                        color = MaterialTheme.colorScheme.outline,
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                }
            },
        )

        if (state.error != null) {
            Text(
                text = state.error,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 4.dp),
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        OutlinedButton(
            onClick = onSubmitClicked,
            enabled = !state.isLoading,
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .imePadding(),
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
            } else {
                Text(text = stringResource(Res.string.next))
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = stringResource(Res.string.all_rights_reserved),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
        )
    }
}

@Preview
@Composable
fun EnterPhoneScreenPreview() {
    SallakTheme {
        Surface {
            EnterPhoneScreenContent(
                state = RegisterUiState(),
                onMobileNoChanged = {},
                onToggleCountryPicker = {},
                onSubmitClicked = {},
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
            )
        }
    }
}

@Preview
@Composable
fun EnterPhoneScreenValidationPreview() {
    SallakTheme {
        Surface {
            EnterPhoneScreenContent(
                state = RegisterUiState(mobileError = Res.string.error_mobile_invalid),
                onMobileNoChanged = {},
                onToggleCountryPicker = {},
                onSubmitClicked = {},
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
            )
        }
    }
}

@Preview
@Composable
fun EnterPhoneScreenErrorPreview() {
    SallakTheme {
        Surface {
            EnterPhoneScreenContent(
                state = RegisterUiState(error = "Failed to send OTP. Please try again."),
                onMobileNoChanged = {},
                onToggleCountryPicker = {},
                onSubmitClicked = {},
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
            )
        }
    }
}
