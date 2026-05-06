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
import com.sallak.app.ui.components.OtpTextField
import com.sallak.app.ui.theme.SallakTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import sallak.composeapp.generated.resources.Res
import sallak.composeapp.generated.resources.enter_otp_received_s
import sallak.composeapp.generated.resources.ic_arrow_back_24dp
import sallak.composeapp.generated.resources.img_logo
import sallak.composeapp.generated.resources.next

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OtpScreen(
    onBackArrowClicked: () -> Unit,
    onProceedClicked: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RegisterViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.isOtpVerified) {
        if (state.isOtpVerified) {
            viewModel.onOtpVerifiedConsumed()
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
        OtpScreenContent(
            state = state,
            onOtpChanged = { otp, _ -> viewModel.onOtpChanged(otp) },
            onProceedClicked = viewModel::onSubmitOtp,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).weight(1f),
        )
    }
}

@Composable
private fun OtpScreenContent(
    state: RegisterUiState,
    onOtpChanged: (otp: String, isFilled: Boolean) -> Unit,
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
            modifier = Modifier.padding(top = 16.dp).align(Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(64.dp))

        Text(
            text = stringResource(Res.string.enter_otp_received_s, state.fullPhoneNumber),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        OtpTextField(
            otpText = state.otp,
            onOtpTextChange = onOtpChanged,
            otpCount = RegisterViewModel.OTP_COUNT,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 32.dp)
        )

        Spacer(modifier = Modifier.weight(1f))

        OutlinedButton(
            onClick = onProceedClicked,
            enabled = state.isStep3Valid && !state.isLoading,
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .padding(bottom = 32.dp)
                .imePadding()
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
            } else {
                Text(text = stringResource(Res.string.next))
            }
        }
    }
}


@Preview
@Composable
fun OtpScreenPreview() {
    SallakTheme {
        Surface {
            OtpScreenContent(
                state = RegisterUiState(mobileNo = "98833471", selectedCountry = null),
                onOtpChanged = { _, _ -> },
                onProceedClicked = {},
                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)
            )
        }
    }
}