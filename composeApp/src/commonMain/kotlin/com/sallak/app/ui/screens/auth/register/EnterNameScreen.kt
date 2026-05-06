package com.sallak.app.ui.screens.auth.register

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sallak.app.ui.components.LabeledTextField
import com.sallak.app.ui.theme.SallakTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import sallak.composeapp.generated.resources.Res
import sallak.composeapp.generated.resources.all_rights_reserved
import sallak.composeapp.generated.resources.error_name_required
import sallak.composeapp.generated.resources.error_name_too_short
import sallak.composeapp.generated.resources.full_name
import sallak.composeapp.generated.resources.ic_arrow_back_24dp
import sallak.composeapp.generated.resources.img_logo
import sallak.composeapp.generated.resources.next

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EnterNameScreen(
    onBackArrowClicked: () -> Unit,
    onProceedClicked: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RegisterViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.isNameSubmitted) {
        if (state.isNameSubmitted) {
            viewModel.onNameSubmittedConsumed()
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
        EnterNameScreenContent(
            state = state,
            onNameChanged = viewModel::onNameChanged,
            onProceedClicked = viewModel::onSubmitName,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .weight(1f),
        )
    }
}

@Composable
private fun EnterNameScreenContent(
    state: RegisterUiState,
    onNameChanged: (String) -> Unit,
    onProceedClicked: () -> Unit,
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
                .padding(top = 32.dp)
                .align(Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(64.dp))

        LabeledTextField(
            modifier = Modifier.fillMaxWidth(0.9f),
            label = stringResource(Res.string.full_name),
            value = state.name,
            onValueChange = onNameChanged,
            errorMessage = state.nameError,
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
            onClick = onProceedClicked,
            enabled = !state.isLoading,
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .imePadding()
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
fun EnterNameScreenPreview() {
    SallakTheme {
        Surface {
            EnterNameScreenContent(
                state = RegisterUiState(),
                onNameChanged = {},
                onProceedClicked = {},
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            )
        }
    }
}

@Preview
@Composable
fun EnterNameScreenValidationPreview() {
    SallakTheme {
        Surface {
            EnterNameScreenContent(
                state = RegisterUiState(nameError = Res.string.error_name_required),
                onNameChanged = {},
                onProceedClicked = {},
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            )
        }
    }
}

@Preview
@Composable
fun EnterNameScreenTooShortPreview() {
    SallakTheme {
        Surface {
            EnterNameScreenContent(
                state = RegisterUiState(name = "A", nameError = Res.string.error_name_too_short),
                onNameChanged = {},
                onProceedClicked = {},
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            )
        }
    }
}
