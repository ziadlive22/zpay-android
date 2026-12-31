package com.zpay.wallet.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.MoveToInbox
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.RequestQuote
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.zpay.wallet.data.model.NotificationType
import com.zpay.wallet.ui.components.ZPayEmptyState
import com.zpay.wallet.ui.components.ZPayTopBar
import com.zpay.wallet.ui.components.formatRelativeTimestamp
import com.zpay.wallet.ui.theme.LiquidGlassSurface
import com.zpay.wallet.ui.theme.LiquidGlassVariant
import com.zpay.wallet.ui.theme.LocalZPayTokens
import com.zpay.wallet.ui.theme.ZPayAmbientCanvas
import com.zpay.wallet.ui.theme.ZPayRadius
import com.zpay.wallet.ui.theme.ZPaySpacing
import com.zpay.wallet.ui.viewmodel.ZPayUiState

@Composable
fun NotificationsScreen(
    uiState: ZPayUiState,
    onBack: () -> Unit,
    onMarkRead: (String) -> Unit,
    onMarkAllRead: () -> Unit
) {
    val tokens = LocalZPayTokens.current

    ZPayAmbientCanvas(glowCenterYFraction = 0.05f) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            ZPayTopBar(
                title = "Notifications",
                onBack = onBack,
                trailing = {
                    if (uiState.unreadNotificationCount > 0) {
                        LiquidGlassSurface(
                            variant = LiquidGlassVariant.REGULAR,
                            cornerRadius = ZPayRadius.pill,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
                            onClick = onMarkAllRead
                        ) {
                            Text(
                                "Mark all read",
                                style = MaterialTheme.typography.labelSmall,
                                color = tokens.accentInteractive,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            )

            if (uiState.notifications.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    ZPayEmptyState(
                        icon = Icons.Rounded.NotificationsNone,
                        title = "All caught up",
                        subtitle = "Payment alerts, requests, and account updates appear here."
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = ZPaySpacing.lg, end = ZPaySpacing.lg, top = ZPaySpacing.xs, bottom = 56.dp)
                ) {
                    item {
                        Column {
                            uiState.notifications.forEachIndexed { idx, notif ->
                                val (icon, tint) = when (notif.notifType) {
                                    NotificationType.PAYMENT_SUCCESS -> Icons.Rounded.CheckCircle to tokens.success
                                    NotificationType.PAYMENT_FAILED -> Icons.Rounded.ErrorOutline to tokens.error
                                    NotificationType.INCOMING_TRANSFER -> Icons.Rounded.MoveToInbox to tokens.accentInteractive
                                    NotificationType.PAYMENT_REQUEST -> Icons.Rounded.RequestQuote to tokens.warning
                                    NotificationType.ACCOUNT_ACTIVITY -> Icons.Rounded.AccountCircle to tokens.textSecondary
                                }

                                Row(
                                    verticalAlignment = Alignment.Top,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(ZPayRadius.md))
                                        .clickable { if (!notif.isRead) onMarkRead(notif.id) }
                                        .padding(vertical = 14.dp, horizontal = 4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(tint.copy(alpha = 0.13f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(icon, null, tint = tint, modifier = Modifier.size(20.dp))
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                notif.title,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = tokens.textPrimary,
                                                fontWeight = if (notif.isRead) FontWeight.Medium else FontWeight.SemiBold
                                            )
                                            if (!notif.isRead) {
                                                Box(Modifier.size(8.dp).clip(CircleShape).background(tokens.accentInteractive))
                                            }
                                        }
                                        Text(notif.message, style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
                                        Text(
                                            formatRelativeTimestamp(notif.timestampMillis),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = tokens.textTertiary
                                        )
                                    }
                                }
                                if (idx < uiState.notifications.lastIndex) {
                                    HorizontalDivider(modifier = Modifier.padding(start = 60.dp), color = tokens.separator)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
