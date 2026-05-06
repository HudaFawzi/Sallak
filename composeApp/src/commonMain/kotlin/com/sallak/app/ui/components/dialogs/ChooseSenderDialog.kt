package com.sallak.app.ui.components.dialogs

import androidx.compose.runtime.Composable
import com.sallak.app.domain.model.drawer.AllowedSenderModel
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.sallak.app.ui.theme.dialog_background
import com.sallak.app.ui.theme.green
import com.sallak.app.ui.theme.md_theme_primary

@Composable
fun ChooseSenderDialog(
    senders: List<AllowedSenderModel>,
    onDismiss: () -> Unit,
    onSenderClick: (AllowedSenderModel) -> Unit,
    onAddSenderClick: () -> Unit
) {

    Dialog(onDismissRequest = onDismiss) {

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(dialog_background)
                .padding(20.dp)
        ) {

            Column {

                // 🔹 Title
                Text(
                    text = "Choose sender",
                    color = Color.White,
                    fontSize = 18.sp,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .padding(bottom = 16.dp)
                        .align(Alignment.CenterHorizontally)
                )

                HorizontalDivider(
                    color = Color.LightGray.copy(alpha = 0.2f),
                    thickness = 0.5.dp,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                // 🔥 EMPTY STATE
                if (senders.isEmpty()) {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 30.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        Button(
                            onClick = {
                                onDismiss()
                                onAddSenderClick()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = md_theme_primary
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "Add Allowed Sender",
                                color = Color.Black,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                } else {

                    // 🔹 Sender List
                    LazyColumn {

                        itemsIndexed(senders) { index, sender ->

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        onSenderClick(sender)
                                        onDismiss()
                                    }
                                    .padding(vertical = 12.dp, horizontal = 8.dp)
                            ) {

                                // 🔹 Name
                                Text(
                                    text = sender.contactName,
                                    color = md_theme_primary,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    lineHeight = 18.sp
                                )

                                // 🔹 Mobile
                                Text(
                                    text = sender.fullMobile,
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    modifier = Modifier,
                                    lineHeight = 14.sp
                                )
                            }

                            // 🔹 Divider
                            if (index != senders.lastIndex) {
                                HorizontalDivider(
                                    color = Color.LightGray.copy(alpha = 0.2f),
                                    thickness = 0.5.dp,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}