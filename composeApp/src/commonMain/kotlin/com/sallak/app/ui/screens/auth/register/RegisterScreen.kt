package com.sallak.app.ui.screens.auth.register

import androidx.compose.foundation.Image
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
import com.sallak.app.ui.components.LabeledTextField
import com.sallak.app.ui.screens.auth.login.AppViewModel
import com.sallak.app.ui.theme.SallakTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import sallak.composeapp.generated.resources.Res
import sallak.composeapp.generated.resources.all_rights_reserved
import sallak.composeapp.generated.resources.confirm_password
import sallak.composeapp.generated.resources.error_confirm_password_required
import sallak.composeapp.generated.resources.error_national_id_invalid
import sallak.composeapp.generated.resources.error_password_weak
import sallak.composeapp.generated.resources.ic_arrow_back_24dp
import sallak.composeapp.generated.resources.ic_user
import sallak.composeapp.generated.resources.ic_visibility
import sallak.composeapp.generated.resources.ic_visibility_off
import sallak.composeapp.generated.resources.img_logo
import sallak.composeapp.generated.resources.img_logo_ar
import sallak.composeapp.generated.resources.national_id
import sallak.composeapp.generated.resources.new_account
import sallak.composeapp.generated.resources.password
import sallak.composeapp.generated.resources.register

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    onBackArrowClicked: () -> Unit,
    onRegisterSuccess: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RegisterViewModel = koinViewModel(),
    langViewModel: AppViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val languageCode by langViewModel.languageCode.collectAsStateWithLifecycle()

    LaunchedEffect(state.isRegisterSuccess) {
        if (state.isRegisterSuccess) {
            viewModel.onRegisterSuccessConsumed()
            onRegisterSuccess()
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
        RegisterScreenContent(
            state = state,
            languageCode = languageCode ?: "en",
            onNationalIdChanged = viewModel::onNationalIdChanged,
            onPasswordChanged = viewModel::onPasswordChanged,
            onConfirmPasswordChanged = viewModel::onConfirmPasswordChanged,
            onTogglePasswordVisibility = viewModel::onTogglePasswordVisibility,
            onToggleConfirmPasswordVisibility = viewModel::onToggleConfirmPasswordVisibility,
            onSubmitClicked = viewModel::onSubmitAccount,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .weight(1f),
        )
    }
}

@Composable
private fun RegisterScreenContent(
    languageCode: String = "en",
    state: RegisterUiState,
    onNationalIdChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onConfirmPasswordChanged: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onToggleConfirmPasswordVisibility: () -> Unit,
    onSubmitClicked: () -> Unit,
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
                .padding(top = 10.dp)
                .align(Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(vertical = 16.dp)
        ) {
            Image(
                painter = painterResource(Res.drawable.ic_user),
                contentDescription = null,
                modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = state.name,
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = state.fullPhoneNumber,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Text(
            text = stringResource(Res.string.new_account),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(vertical = 16.dp)
        )

        LabeledTextField(
            modifier = Modifier.fillMaxWidth(0.9f),
            label = stringResource(Res.string.national_id),
            value = state.nationalId,
            onValueChange = onNationalIdChanged,
            keyboardType = KeyboardType.Number,
            errorMessage = state.nationalIdError,
        )

        LabeledTextField(
            modifier = Modifier.fillMaxWidth(0.9f),
            label = stringResource(Res.string.password),
            value = state.password,
            onValueChange = onPasswordChanged,
            keyboardType = KeyboardType.Password,
            errorMessage = state.passwordError,
            visualTransformation = if (state.passwordVisible)
                VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = onTogglePasswordVisibility) {
                    Image(
                        painter = painterResource(
                            if (state.passwordVisible) Res.drawable.ic_visibility_off
                            else Res.drawable.ic_visibility
                        ),
                        contentDescription = null,
                    )
                }
            },
        )

        LabeledTextField(
            modifier = Modifier.fillMaxWidth(0.9f),
            label = stringResource(Res.string.confirm_password),
            value = state.confirmPassword,
            onValueChange = onConfirmPasswordChanged,
            keyboardType = KeyboardType.Password,
            errorMessage = state.confirmPasswordError,
            visualTransformation = if (state.confirmPasswordVisible)
                VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = onToggleConfirmPasswordVisibility) {
                    Image(
                        painter = painterResource(
                            if (state.confirmPasswordVisible) Res.drawable.ic_visibility_off
                            else Res.drawable.ic_visibility
                        ),
                        contentDescription = null,
                    )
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
                Text(text = stringResource(Res.string.register))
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
fun RegisterScreenPreview() {
    SallakTheme {
        Surface {
            RegisterScreenContent(
                state = RegisterUiState(name = "Hashim Naji", mobileNo = "98833471"),
                onNationalIdChanged = {},
                onPasswordChanged = {},
                onConfirmPasswordChanged = {},
                onTogglePasswordVisibility = {},
                onToggleConfirmPasswordVisibility = {},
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
fun RegisterScreenValidationPreview() {
    SallakTheme {
        Surface {
            RegisterScreenContent(
                state = RegisterUiState(
                    name = "Hashim Naji",
                    mobileNo = "98833471",
                    nationalIdError = Res.string.error_national_id_invalid,
                    passwordError = Res.string.error_password_weak,
                    confirmPasswordError = Res.string.error_confirm_password_required,
                ),
                onNationalIdChanged = {},
                onPasswordChanged = {},
                onConfirmPasswordChanged = {},
                onTogglePasswordVisibility = {},
                onToggleConfirmPasswordVisibility = {},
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
fun RegisterScreenErrorPreview() {
    SallakTheme {
        Surface {
            RegisterScreenContent(
                state = RegisterUiState(
                    name = "Hashim Naji",
                    mobileNo = "98833471",
                    error = "Registration failed. Please try again.",
                ),
                onNationalIdChanged = {},
                onPasswordChanged = {},
                onConfirmPasswordChanged = {},
                onTogglePasswordVisibility = {},
                onToggleConfirmPasswordVisibility = {},
                onSubmitClicked = {},
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
            )
        }
    }
}
