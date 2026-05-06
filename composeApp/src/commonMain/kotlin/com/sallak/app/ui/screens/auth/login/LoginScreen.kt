package com.sallak.app.ui.screens.auth.login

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sallak.app.ui.components.CountryPickerBottomSheet
import com.sallak.app.ui.components.LabeledTextField
import com.sallak.app.ui.components.TextWithIcon
import com.sallak.app.ui.theme.Blue
import com.sallak.app.ui.theme.SallakTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import sallak.composeapp.generated.resources.Res
import sallak.composeapp.generated.resources.all_rights_reserved
import sallak.composeapp.generated.resources.error_mobile_invalid
import sallak.composeapp.generated.resources.error_national_id_invalid
import sallak.composeapp.generated.resources.error_password_required
import sallak.composeapp.generated.resources.forgot_your_access
import sallak.composeapp.generated.resources.ic_arrow_back_24dp
import sallak.composeapp.generated.resources.ic_arrow_drop_down_8dp
import sallak.composeapp.generated.resources.ic_visibility
import sallak.composeapp.generated.resources.ic_visibility_off
import sallak.composeapp.generated.resources.img_logo
import sallak.composeapp.generated.resources.img_logo_ar
import sallak.composeapp.generated.resources.login
import sallak.composeapp.generated.resources.mobile_no
import sallak.composeapp.generated.resources.national_id
import sallak.composeapp.generated.resources.password
import sallak.composeapp.generated.resources.safe_login

// Stateful — used in real navigation
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    languageCode: String,
    onBackArrowClicked: () -> Unit,
    onLoginSuccess: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    // One-shot navigation side-effect: fires when the ViewModel signals success
    LaunchedEffect(state.isLoginSuccess) {
        if (state.isLoginSuccess) {
            viewModel.onLoginSuccessConsumed()
            onLoginSuccess()
        }
    }

    Column(modifier = modifier) {
        CenterAlignedTopAppBar(
            title = {},
            navigationIcon = {
                IconButton(onClick = onBackArrowClicked) {
                    Image(
                        painter = painterResource(Res.drawable.ic_arrow_back_24dp),
                        contentDescription = "",
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
        )

        LoginScreenContent(
            languageCode = languageCode,
            state = state,
            onBackArrowClicked = onBackArrowClicked,
            onNationalIdChanged = viewModel::onNationalIdChanged,
            onMobileNoChanged = viewModel::onMobileNoChanged,
            onToggleCountryPicker = viewModel::onToggleCountryPicker,
            onPasswordChanged = viewModel::onPasswordChanged,
            onTogglePasswordVisibility = viewModel::onTogglePasswordVisibility,
            onLoginClicked = viewModel::onLoginClicked,
            onForgotPasswordClicked = {},
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .weight(1f),
        )

        CountryPickerBottomSheet(
            showBottomSheet = state.showCountryPicker,
            countryList = state.countries,
            onConfirmClick = viewModel::onCountrySelected,
            onDismissClick = viewModel::onDismissCountryPicker,
            languageCode = viewModel.languageCode(),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

// Stateless — used in previews and easy to test
@Composable
private fun LoginScreenContent(
    languageCode: String = "en",
    state: LoginUiState,
    onBackArrowClicked: () -> Unit,
    onNationalIdChanged: (String) -> Unit,
    onMobileNoChanged: (String) -> Unit,
    onToggleCountryPicker: () -> Unit,
    onPasswordChanged: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onLoginClicked: () -> Unit,
    onForgotPasswordClicked: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(WindowInsets.safeDrawing.asPaddingValues()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(
                if (languageCode == "en")
                    Res.drawable.img_logo
                else
                    Res.drawable.img_logo_ar
            ),
            contentDescription = "App Logo",
            modifier = Modifier
                .padding(end = 16.dp, top = 10.dp)
                .align(Alignment.CenterHorizontally),
        )

        Text(
            text = stringResource(Res.string.safe_login),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier
                .padding(vertical = 32.dp)
                .align(Alignment.CenterHorizontally),
        )

        LabeledTextField(
            modifier = Modifier.fillMaxWidth(0.85f),
            label = stringResource(Res.string.national_id),
            value = state.nationalId,
            onValueChange = onNationalIdChanged,
            keyboardType = KeyboardType.Number,
            errorMessage = state.nationalIdError,
        )

        LabeledTextField(
            modifier = Modifier.fillMaxWidth(0.85f),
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
                }
            },
        )

        LabeledTextField(
            modifier = Modifier.fillMaxWidth(0.85f),
            label = stringResource(Res.string.password),
            value = state.password,
            onValueChange = onPasswordChanged,
            keyboardType = KeyboardType.Password,
            errorMessage = state.passwordError,
            visualTransformation = if (state.passwordVisible) VisualTransformation.None
            else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = onTogglePasswordVisibility) {
                    Image(
                        painter = painterResource(
                            if (state.passwordVisible) Res.drawable.ic_visibility_off
                            else Res.drawable.ic_visibility,
                        ),
                        contentDescription = if (state.passwordVisible) "Hide password" else "Show password",
                    )
                }
            },
        )

        TextButton(onClick = onForgotPasswordClicked) {
            Text(text = stringResource(Res.string.forgot_your_access), color = Blue)
        }

        // General API / network error banner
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
            onClick = onLoginClicked,
            enabled = !state.isLoading,
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .imePadding(),
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
            } else {
                Text(text = stringResource(Res.string.login))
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
fun LoginScreenPreview() {
    SallakTheme {
        Surface {
            LoginScreenContent(
                state = LoginUiState(),
                onBackArrowClicked = {},
                onNationalIdChanged = {},
                onMobileNoChanged = {},
                onToggleCountryPicker = {},
                onPasswordChanged = {},
                onTogglePasswordVisibility = {},
                onLoginClicked = {},
                onForgotPasswordClicked = {},
                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            )
        }
    }
}

@Preview
@Composable
fun LoginScreenValidationPreview() {
    SallakTheme {
        Surface {
            LoginScreenContent(
                state = LoginUiState(
                    nationalIdError = Res.string.error_national_id_invalid,
                    mobileError = Res.string.error_mobile_invalid,
                    passwordError = Res.string.error_password_required,
                ),
                onBackArrowClicked = {},
                onNationalIdChanged = {},
                onMobileNoChanged = {},
                onToggleCountryPicker = {},
                onPasswordChanged = {},
                onTogglePasswordVisibility = {},
                onLoginClicked = {},
                onForgotPasswordClicked = {},
                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            )
        }
    }
}

@Preview
@Composable
fun LoginScreenLoadingPreview() {
    SallakTheme {
        Surface {
            LoginScreenContent(
                state = LoginUiState(
                    nationalId = "12345678",
                    mobileNo = "91234567",
                    password = "Strong@Pass1",
                    isLoading = true,
                ),
                onBackArrowClicked = {},
                onNationalIdChanged = {},
                onMobileNoChanged = {},
                onToggleCountryPicker = {},
                onPasswordChanged = {},
                onTogglePasswordVisibility = {},
                onLoginClicked = {},
                onForgotPasswordClicked = {},
                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            )
        }
    }
}

@Preview
@Composable
fun LoginScreenErrorPreview() {
    SallakTheme {
        Surface {
            LoginScreenContent(
                state = LoginUiState(error = "Invalid credentials. Please check your national ID, mobile, and password."),
                onBackArrowClicked = {},
                onNationalIdChanged = {},
                onMobileNoChanged = {},
                onToggleCountryPicker = {},
                onPasswordChanged = {},
                onTogglePasswordVisibility = {},
                onLoginClicked = {},
                onForgotPasswordClicked = {},
                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            )
        }
    }
}
