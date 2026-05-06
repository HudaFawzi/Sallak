package com.sallak.app.ui.components.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import sallak.composeapp.generated.resources.Res
import sallak.composeapp.generated.resources.ic_menu_album
import sallak.composeapp.generated.resources.ic_menu_delete
import sallak.composeapp.generated.resources.ic_menu_duplicate
import sallak.composeapp.generated.resources.ic_menu_rename

@Composable
fun BlurContextMenu(
    onDismiss: () -> Unit,
    onDuplicate: () -> Unit,
    onAddToAlbum: () -> Unit,
    onEditName: () -> Unit,
    onDelete: () -> Unit
) {
    Box(
        modifier = Modifier
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center
    ) {

        Column(
            modifier = Modifier
                .width(200.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Color.White.copy(alpha = 0.30f)
                )
                .background(Color(0xFF1C1C1E).copy(alpha = 0.6f))
                .padding(vertical = 8.dp)
                .clickable(enabled = false) {}
        ) {

            BlurMenuItem("Duplicate", Res.drawable.ic_menu_duplicate) {
                onDuplicate()
                onDismiss()
            }

            DividerLine()

            BlurMenuItem("Add to Album", Res.drawable.ic_menu_album) {
                onAddToAlbum()
                onDismiss()
            }

            DividerLine()

            BlurMenuItem("Edit name", Res.drawable.ic_menu_rename) {
                onEditName()
                onDismiss()
            }

            DividerLine()

            BlurMenuItem(
                title = "Delete",
                resource = Res.drawable.ic_menu_delete,
                color = Color.Red
            ) {
                onDelete()
                onDismiss()
            }
        }
    }
}

@Composable
fun BlurMenuItem(
    title: String,
    resource: DrawableResource,
    color: Color = Color.White,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(resource),
            contentDescription = null,
            tint = color
        )

        Spacer(modifier = Modifier.width(12.dp))

        Text(
            text = title,
            color = color,
            fontSize = 16.sp
        )
    }
}

@Composable
fun DividerLine() {
    HorizontalDivider(
        color = Color.White.copy(alpha = 0.2f),
        thickness = 0.5.dp,
        modifier = Modifier.padding(horizontal = 12.dp)
    )
}