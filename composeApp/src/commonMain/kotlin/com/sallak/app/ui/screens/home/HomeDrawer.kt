package com.sallak.app.ui.screens.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sallak.app.ui.theme.Blue
import com.sallak.app.ui.theme.Orange_light
import com.sallak.app.ui.theme.SallakTheme
import com.sallak.app.ui.theme.Track_background
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import sallak.composeapp.generated.resources.Res
import sallak.composeapp.generated.resources.ic_allowed_senders
import sallak.composeapp.generated.resources.ic_clear
import sallak.composeapp.generated.resources.ic_security
import sallak.composeapp.generated.resources.ic_subscription
import sallak.composeapp.generated.resources.ic_upload_manager
import sallak.composeapp.generated.resources.ic_user
import sallak.composeapp.generated.resources.logo_small
import sallak.composeapp.generated.resources.logout

@Composable
fun HomeDrawer(
    state: HomeUiState,
    onClose: () -> Unit,
    onNavigateToSecurityLayers: () -> Unit,
    onNavigateToSubscription: () -> Unit,
    onNavigateToAllowedSenders: () -> Unit,
    onNavigateToUploadManager: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ModalDrawerSheet(
        modifier = modifier.fillMaxWidth(0.7f),
        drawerContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
        ) {

            // ── Header ──────────────────────────────────────────
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 20.dp, horizontal = 16.dp)
            ) {
                Image(
                    modifier = Modifier,
                    painter = painterResource(Res.drawable.logo_small),
                    contentDescription = "Sallak"
                )
                Spacer(modifier = Modifier.weight(1f))
                IconButton(onClick = onClose) {
                    Image(
                        painter = painterResource(Res.drawable.ic_clear),
                        contentDescription = "Close drawer"
                    )
                }
            }
            HorizontalDivider(
                modifier = Modifier.fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                color = MaterialTheme.colorScheme.outline,
            )
            // ── Menu items ───────────────────────────────────────
            DrawerMenuItem(
                icon = Res.drawable.ic_security,
                label = "Security layers",
                onClick = onNavigateToSecurityLayers,
            )
            DrawerMenuItem(
                icon = Res.drawable.ic_subscription,
                label = "Subscription",
                onClick = onNavigateToSubscription,
            )
            DrawerMenuItem(
                icon = Res.drawable.ic_allowed_senders,
                label = "Allowed Senders",
                onClick = onNavigateToAllowedSenders,
            )
            DrawerMenuItem(
                icon = Res.drawable.ic_upload_manager,
                label = "Manage auto upload",
                onClick = onNavigateToUploadManager,
            )

            Spacer(modifier = Modifier.weight(1f))

            // ── Storage info ─────────────────────────────────────
            Text(
                text = state.usedStorageLabel,
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.align(Alignment.CenterHorizontally),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = state.totalStorageLabel,
                style = MaterialTheme.typography.titleMedium,
                color = Orange_light,
                modifier = Modifier.align(Alignment.CenterHorizontally),
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = state.planName,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(bottom = 12.dp),
                color = Orange_light,
                fontWeight = FontWeight.SemiBold
            )

            SallakProgress(state.storageProgress)

            Spacer(modifier = Modifier.height(20.dp))

            // ── User row ─────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 15.dp)
            ) {
                Image(
                    painter = painterResource(Res.drawable.ic_user),
                    contentDescription = null,
                    modifier = Modifier
                        .padding(top = 5.dp)
                        .size(25.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = state.userName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = state.userPhone,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (state.userEmail != null) {
                        Text(
                            text = state.userEmail,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        TextButton(
                            onClick = { /* navigate to add email */ },
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text(
                                text = "Add email",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Blue,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // ── Logout ───────────────────────────────────────────
            TextButton(
                onClick = onLogout,
                modifier = Modifier.padding(bottom = 22.dp)
            ) {
                Text(
                    text = stringResource(Res.string.logout),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
fun SallakProgress(
    progress: Float,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(22.dp)
            .padding(horizontal = 18.dp)
            .clip(RoundedCornerShape(50))
            .background(Track_background) // track color
    ) {

        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(progress)
                .clip(RoundedCornerShape(50))
                .background(MaterialTheme.colorScheme.onSurfaceVariant) // lime color
                .shadow(
                    elevation = 6.dp,
                    shape = RoundedCornerShape(50),
                    clip = false
                )
        )
    }
}

// ─── DrawerMenuItem ───────────────────────────────────────────────────────────

@Composable
private fun DrawerMenuItem(
    icon: DrawableResource,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 16.dp, horizontal = 16.dp)
    ) {
        Image(
            painter = painterResource(icon),
            contentDescription = null,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
        )
    }
}

// ─── Previews ────────────────────────────────────────────────────────────────

@Preview
@Composable
fun HomeDrawerPreview() {
    SallakTheme {
        HomeDrawer(
            state = HomeUiState(
                userName = "Hashim Naji",
                userPhone = "+968 98833471",
                usedStorageGb = 134.56f,
                totalStorageGb = 2048f,
                planName = "Medium Plan",
            ),
            onClose = {},
            onNavigateToSecurityLayers = {},
            onNavigateToSubscription = {},
            onNavigateToAllowedSenders = {},
            onNavigateToUploadManager = {},
            onLogout = {},
            modifier = Modifier.fillMaxHeight()
        )
    }
}

@Preview
@Composable
fun HomeDrawerWithEmailPreview() {
    SallakTheme {
        HomeDrawer(
            state = HomeUiState(
                userName = "Hashim Naji",
                userPhone = "+968 98833471",
                userEmail = "hashim@example.com",
                usedStorageGb = 134.56f,
                totalStorageGb = 2048f,
                planName = "Medium Plan",
            ),
            onClose = {},
            onNavigateToSecurityLayers = {},
            onNavigateToSubscription = {},
            onNavigateToAllowedSenders = {},
            onNavigateToUploadManager = {},
            onLogout = {},
            modifier = Modifier.fillMaxHeight()
        )
    }
}