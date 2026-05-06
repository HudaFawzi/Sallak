package com.sallak.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sallak.app.ui.theme.SallakTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import sallak.composeapp.generated.resources.Res
import sallak.composeapp.generated.resources.ic_arrow_drop_down_8dp
import sallak.composeapp.generated.resources.ic_library
import sallak.composeapp.generated.resources.library

@Composable
fun TextWithIcon(
    modifier: Modifier = Modifier,
    text: @Composable () -> Unit,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    iconPadding: Dp = 4.dp,
    expandableText: Boolean = false,
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        if (leadingIcon != null) {
            leadingIcon()
            Spacer(modifier = Modifier.width(iconPadding))
        }
        Box(modifier = if (expandableText) Modifier.weight(1f) else Modifier) {
            text()
        }
        if (trailingIcon != null) {
            Spacer(modifier = Modifier.width(iconPadding))
            trailingIcon()
        }
    }
}

@Composable
fun TextWithIcon(
    modifier: Modifier = Modifier,
    text: @Composable () -> Unit,
    topIcon: @Composable (() -> Unit)? = null,
    iconPadding: Dp = 4.dp,
    expandableText: Boolean = false,
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        if (topIcon != null) {
            topIcon()
            Spacer(modifier = Modifier.height(iconPadding))
        }
        Box(
            modifier = if (expandableText) Modifier.weight(1f) else Modifier,
            contentAlignment = Alignment.BottomCenter
        ) {
            text()
        }
    }
}

@Preview
@Composable
fun TextWithLeadingIconPreview() {
    SallakTheme {
        Surface {
            TextWithIcon(text = {
                Text(
                    text = "+970",
                    style = MaterialTheme.typography.bodyLarge,
                )
            }, trailingIcon = {
                Image(
                    painter = painterResource(Res.drawable.ic_arrow_drop_down_8dp),
                    contentDescription = null
                )
            })
        }
    }
}

@Preview
@Composable
fun TextWithTopIconPreview() {
    SallakTheme {
        Surface {
            TextWithIcon(text = {
                Text(
                    text = stringResource(Res.string.library),
                    style = MaterialTheme.typography.titleSmall.copy(fontSize = 10.sp),
                )
            }, topIcon = {
                Image(
                    painter = painterResource(Res.drawable.ic_library),
                    contentDescription = null
                )
            }, iconPadding = 0.dp)
        }
    }
}