package com.sallak.app.ui.screens.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sallak.app.ui.components.LanguageSelector
import com.sallak.app.ui.components.SupportedLanguages
import com.sallak.app.ui.theme.SallakTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import sallak.composeapp.generated.resources.Res
import sallak.composeapp.generated.resources.img_logo
import sallak.composeapp.generated.resources.login
import sallak.composeapp.generated.resources.register
import sallak.composeapp.generated.resources.all_rights_reserved
import sallak.composeapp.generated.resources.img_logo_ar

@Composable
fun AuthEntryScreen(
    languageCode: String,
    navigateToLogin: () -> Unit,
    navigateToRegister: () -> Unit,
    modifier: Modifier = Modifier,
    onSwitchLanguage: (String) -> Unit
) {
    Box(
        modifier = modifier.padding(WindowInsets.safeDrawing.asPaddingValues()),
    ) {

        LanguageSelector(
            languages = SupportedLanguages,
            selectedCode = languageCode,
            onLanguageSelected = {
                onSwitchLanguage(it.code)
            },
            modifier = Modifier.align(Alignment.TopEnd)
                .padding(vertical = 16.dp, horizontal = 16.dp)
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth().align(Alignment.Center)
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
            )
            Spacer(modifier = Modifier.height(40.dp))
            OutlinedButton(
                onClick = navigateToLogin,
                modifier = Modifier.fillMaxWidth(0.6f)
            ) {
                Text(
                    text = stringResource(Res.string.login),
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = navigateToRegister,
                modifier = Modifier.fillMaxWidth(0.6f)
            ) {
                Text(
                    text = stringResource(Res.string.register),
                )
            }
        }

        Text(
            text = stringResource(Res.string.all_rights_reserved),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                .align(Alignment.BottomCenter)

        )
    }
}

@Preview
@Composable
fun AuthEntryScreenPreview() {
    SallakTheme {
        Surface {
            AuthEntryScreen(
                languageCode = "en",
                navigateToLogin = {},
                navigateToRegister = {},
                modifier = Modifier.fillMaxSize(),
                onSwitchLanguage = {},
            )
        }
    }
}
