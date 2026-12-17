package com.zpay.wallet.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.MoveToInbox
import androidx.compose.material.icons.rounded.RequestQuote
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.zpay.wallet.data.model.NotificationType
import com.zpay.wallet.ui.components.GlassCard
import com.zpay.wallet.ui.components.ZPayTopBar
import com.zpay.wallet.ui.components.formatRelativeTimestamp
import com.zpay.wallet.ui.theme.CyanAccent
import com.zpay.wallet.ui.theme.ElectricViolet
import com.zpay.wallet.ui.theme.ErrorRed
import com.zpay.wallet.ui.theme.LocalZPayColors
import com.zpay.wallet.ui.theme.SuccessGreen
import com.zpay.wallet.ui.theme.WarningAmber
import com.zpay.wallet.ui.viewmodel.ZPayUiState

@Composable
fun NotificationsScreen(
    uiState: ZPayUiState,
    onBack: () -> Unit,
    onMarkRead: (String) -> Unit,
    onMarkAllRead: () -> Unit
) {
    val zColors = LocalZPayColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        ZPayTopBar(
            title = "Notifications",
            onBack = onBack,
            trailing = {
                if (uiState.unreadNotificationCount > 0) {
                    TextButton(onClick = onMarkAllRead) {
                        Text("Mark all read", color = CyanAccent)
                    }
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(uiState.notifications, key = { it.id }) { notif ->
                val (icon, tint) = when (notif.notifType) {
                    NotificationType.PAYMENT_SUCCESS -> Icons.Rounded.CheckCircle to SuccessGreen
                    NotificationType.PAYMENT_FAILED -> Icons.Rounded.ErrorOutline to ErrorRed
                    NotificationType.INCOMING_TRANSFER -> Icons.Rounded.MoveToInbox to CyanAccent
                    NotificationType.PAYMENT_REQUEST -> Icons.Rounded.RequestQuote to WarningAmber
                    NotificationType.ACCOUNT_ACTIVITY -> Icons.Rounded.AccountCircle to ElectricViolet
                }

                GlassCard(
                    onClick = { if (!notif.isRead) onMarkRead(notif.id) },
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.Top, modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(tint.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(icon, null, tint = tint)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    notif.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = if (notif.isRead) FontWeight.Medium else FontWeight.Bold
                                )
                                if (!notif.isRead) {
                                    Box(Modifier.size(8.dp).clip(CircleShape).background(CyanAccent))
                                }
                            }
                            Text(notif.message, style = MaterialTheme.typography.bodyMedium, color = zColors.mutedText)
                            Text(
                                formatRelativeTimestamp(notif.timestampMillis),
                                style = MaterialTheme.typography.labelSmall,
                                color = zColors.mutedText
                            )
                        }
                    }
                }
            }
        }
    }
}
