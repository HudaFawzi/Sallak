package com.sallak.app.ui.components.dialogs

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.sallak.app.data.model.Country
import com.sallak.app.ui.components.LabeledTextField
import com.sallak.app.ui.components.TextWithIcon
import com.sallak.app.ui.theme.dialog_background
import org.jetbrains.compose.resources.painterResource
import sallak.composeapp.generated.resources.Res
import sallak.composeapp.generated.resources.ic_arrow_drop_down_8dp

@Composable
fun RequestNewSenderDialog(
    country: Country?,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String) -> Unit,
    onToggleCountryPicker: () -> Unit,
) {

    var mobile by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {

        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(dialog_background)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // 🔹 Title
            Text(
                text = "Request New Sender",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(10.dp))

            // 🔹 Mobile (Country Picker + Number)
            LabeledTextField(
                modifier = Modifier.fillMaxWidth(),
                label = "",
                value = mobile,
                onValueChange = { mobile = it },
                keyboardType = KeyboardType.Phone,
                errorMessage = null,
                leadingIcon = {
                    Row(verticalAlignment = Alignment.CenterVertically) {

                        TextWithIcon(
                            text = {
                                Text(
                                    text = "${country?.flag ?: ""} ${country?.dialCode ?: ""}",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = Color.White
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
                                .clickable {
                                    onToggleCountryPicker()
                                }
                                .padding(horizontal = 8.dp),
                        )

                        VerticalDivider(
                            modifier = Modifier.height(24.dp),
                            color = MaterialTheme.colorScheme.outline,
                        )
                    }
                },
            )

            Spacer(modifier = Modifier.height(8.dp))

            // 🔹 Name Field (Replacing national_id)
            LabeledTextField(
                modifier = Modifier.fillMaxWidth(),
                label = "",
                value = name,
                onValueChange = { name = it },
                keyboardType = KeyboardType.Text,
                errorMessage = null,
            )

            Spacer(modifier = Modifier.height(24.dp))

            // 🔹 Submit Button
            val isValid = mobile.isNotBlank() && name.isNotBlank()

            Button(
                enabled = isValid,
                onClick = { onSubmit(country?.dialCode.orEmpty(), mobile, name) },
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.outlineVariant
                ),
                contentPadding = PaddingValues(horizontal = 40.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "Send Request",
                    color = if (isValid)
                        MaterialTheme.colorScheme.surface
                    else
                        MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.labelLarge
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 🔹 Cancel (Text Button)
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Cancel",
                    color = MaterialTheme.colorScheme.outlineVariant
                )
            }
        }
    }
}