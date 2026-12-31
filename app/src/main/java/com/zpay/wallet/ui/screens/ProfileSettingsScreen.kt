package com.zpay.wallet.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.zpay.wallet.data.model.AppLanguage
import com.zpay.wallet.data.model.Currency
import com.zpay.wallet.data.model.TapSensitivity
import com.zpay.wallet.data.model.TapSmoothing
import com.zpay.wallet.data.model.ThemeMode
import com.zpay.wallet.ui.components.ZPaySecondaryButton
import com.zpay.wallet.ui.components.ZPaySurfaceCard
import com.zpay.wallet.ui.theme.LiquidGlassSurface
import com.zpay.wallet.ui.theme.LiquidGlassVariant
import com.zpay.wallet.ui.theme.LocalZPayTokens
import com.zpay.wallet.ui.theme.ZPayRadius
import com.zpay.wallet.ui.theme.ZPaySpacing
import com.zpay.wallet.ui.viewmodel.ZPayUiState

@Composable
fun ProfileSettingsScreen(
    uiState: ZPayUiState,
    onUpdateProfile: (fullName: String, username: String, email: String, phone: String) -> Unit,
    onUpdatePin: (String) -> Unit,
    onToggleBiometric: (Boolean) -> Unit,
    onSelectTheme: (ThemeMode) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectCurrency: (Currency) -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onSelectTapSensitivity: (TapSensitivity) -> Unit,
    onSelectTapSmoothing: (TapSmoothing) -> Unit,
    onToggleInvertAxis: (Boolean) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onToggleReducedTransparency: (Boolean) -> Unit,
    onToggleReducedMotion: (Boolean) -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenSensorDiagnostics: () -> Unit,
    onSignOut: () -> Unit
) {
    val prefs = uiState.preferences
    val tokens = LocalZPayTokens.current

    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showChangePinDialog by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }

    val initials = prefs.profile.fullName
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifBlank { "ZP" }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(tokens.bgPrimary)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = ZPaySpacing.lg, end = ZPaySpacing.lg, top = ZPaySpacing.md, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(ZPaySpacing.md)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Profile", style = MaterialTheme.typography.headlineLarge, color = tokens.textPrimary)
                LiquidGlassSurface(
                    modifier = Modifier.size(44.dp),
                    variant = LiquidGlassVariant.REGULAR,
                    cornerRadius = ZPayRadius.pill,
                    onClick = onOpenNotifications
                ) {
                    Icon(
                        Icons.Rounded.Notifications,
                        contentDescription = "Notifications",
                        tint = tokens.textPrimary,
                        modifier = Modifier.align(Alignment.Center).size(20.dp)
                    )
                }
            }
        }

        item {
            ZPaySurfaceCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(tokens.surfaceSubtle)
                                .border(1.dp, tokens.borderSubtle, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(initials, color = tokens.textPrimary, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text(prefs.profile.fullName, style = MaterialTheme.typography.titleLarge, color = tokens.textPrimary)
                            Text(prefs.profile.username, style = MaterialTheme.typography.bodySmall, color = tokens.accentInteractive)
                            Text(prefs.profile.email, style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
                            Text(prefs.profile.phone, style = MaterialTheme.typography.labelSmall, color = tokens.textTertiary)
                        }
                    }
                    IconButton(onClick = { showEditProfileDialog = true }) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit Profile", tint = tokens.textSecondary)
                    }
                }
            }
        }

        // Appearance & Accessibility
        item {
            ZPaySurfaceCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Appearance & Accessibility", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = tokens.textPrimary)

                    Text("Theme", style = MaterialTheme.typography.labelMedium, color = tokens.textSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeMode.entries.forEach { mode ->
                            FilterChip(selected = prefs.themeMode == mode, onClick = { onSelectTheme(mode) }, label = { Text(mode.label) })
                        }
                    }

                    Text("Display Currency", style = MaterialTheme.typography.labelMedium, color = tokens.textSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Currency.entries.forEach { currency ->
                            FilterChip(selected = prefs.selectedCurrency == currency, onClick = { onSelectCurrency(currency) }, label = { Text(currency.code) })
                        }
                    }

                    Text("Language", style = MaterialTheme.typography.labelMedium, color = tokens.textSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppLanguage.entries.forEach { lang ->
                            FilterChip(selected = prefs.language == lang, onClick = { onSelectLanguage(lang) }, label = { Text(lang.label) })
                        }
                    }

                    SettingSwitchRow(
                        title = "Reduced Transparency",
                        subtitle = "Replaces Liquid Glass translucency with high-contrast opaque surfaces",
                        checked = prefs.reducedTransparency,
                        onCheckedChange = onToggleReducedTransparency
                    )
                    SettingSwitchRow(
                        title = "Reduced Motion",
                        subtitle = "Minimizes transitions, specular shifts, and pulsing animations",
                        checked = prefs.reducedMotion,
                        onCheckedChange = onToggleReducedMotion
                    )
                }
            }
        }

        // Gyroscope & zPay Tap Controls
        item {
            ZPaySurfaceCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("zPay Tap & Gyroscope", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = tokens.textPrimary)

                    Text("Sensitivity", style = MaterialTheme.typography.labelMedium, color = tokens.textSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TapSensitivity.entries.forEach { sens ->
                            FilterChip(selected = prefs.tapSensitivity == sens, onClick = { onSelectTapSensitivity(sens) }, label = { Text(sens.shortLabel) })
                        }
                    }

                    Text("Gyroscope Smoothing", style = MaterialTheme.typography.labelMedium, color = tokens.textSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TapSmoothing.entries.forEach { sm ->
                            FilterChip(selected = prefs.tapSmoothing == sm, onClick = { onSelectTapSmoothing(sm) }, label = { Text(sm.shortLabel) })
                        }
                    }

                    SettingSwitchRow(
                        title = "Invert Pitch Axis",
                        subtitle = "Reverses forward tilt orientation if needed",
                        checked = prefs.invertTapAxis,
                        onCheckedChange = onToggleInvertAxis
                    )
                    SettingSwitchRow(
                        title = "Haptic Feedback",
                        subtitle = "Vibrate when a simulated tap gesture is recognized",
                        checked = prefs.hapticFeedbackEnabled,
                        onCheckedChange = onToggleHaptics
                    )
                    ZPaySecondaryButton(
                        text = "Open Sensor Diagnostics",
                        icon = Icons.Rounded.Sensors,
                        onClick = onOpenSensorDiagnostics,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Security & Notifications
        item {
            ZPaySurfaceCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Security & Alerts", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = tokens.textPrimary)
                    SettingSwitchRow(
                        title = "Biometric Simulation",
                        subtitle = "Allow simulated biometric unlock",
                        checked = prefs.biometricEnabled,
                        onCheckedChange = onToggleBiometric
                    )
                    SettingSwitchRow(
                        title = "In-App Notifications",
                        subtitle = "Show alerts for transfers, requests, and tap payments",
                        checked = prefs.notificationsEnabled,
                        onCheckedChange = onToggleNotifications
                    )
                    ZPaySecondaryButton(
                        text = "Change Demo PIN (Current: ${prefs.pinCode})",
                        icon = Icons.Rounded.Lock,
                        onClick = { showChangePinDialog = true },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Support, About & Sign Out
        item {
            ZPaySurfaceCard {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = { showHelpDialog = true }, modifier = Modifier.fillMaxWidth()) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.AutoMirrored.Rounded.HelpOutline, null, tint = tokens.textSecondary)
                            Spacer(Modifier.width(10.dp))
                            Text("Help & Support", color = tokens.textPrimary)
                        }
                    }
                    TextButton(onClick = { showAboutDialog = true }, modifier = Modifier.fillMaxWidth()) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Info, null, tint = tokens.textSecondary)
                            Spacer(Modifier.width(10.dp))
                            Text("About zPay", color = tokens.textPrimary)
                        }
                    }
                    TextButton(onClick = onSignOut, modifier = Modifier.fillMaxWidth()) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Logout, null, tint = tokens.error)
                            Spacer(Modifier.width(10.dp))
                            Text("Sign Out", color = tokens.error)
                        }
                    }
                }
            }
        }
    }

    if (showEditProfileDialog) {
        var name by remember { mutableStateOf(prefs.profile.fullName) }
        var username by remember { mutableStateOf(prefs.profile.username) }
        var email by remember { mutableStateOf(prefs.profile.email) }
        var phone by remember { mutableStateOf(prefs.profile.phone) }
        AlertDialog(
            onDismissRequest = { showEditProfileDialog = false },
            title = { Text("Edit Profile") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, singleLine = true)
                    OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Username") }, singleLine = true)
                    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, singleLine = true)
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (name.isNotBlank() && username.isNotBlank()) {
                        onUpdateProfile(name, username, email, phone)
                        showEditProfileDialog = false
                    }
                }) { Text("Save", color = tokens.accentInteractive) }
            },
            dismissButton = {
                TextButton(onClick = { showEditProfileDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showChangePinDialog) {
        var newPin by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showChangePinDialog = false },
            title = { Text("Change Demo PIN") },
            text = {
                OutlinedTextField(
                    value = newPin,
                    onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) newPin = it },
                    label = { Text("New 4-Digit PIN") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(enabled = newPin.length == 4, onClick = { onUpdatePin(newPin); showChangePinDialog = false }) {
                    Text("Update", color = tokens.accentInteractive)
                }
            },
            dismissButton = {
                TextButton(onClick = { showChangePinDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            title = { Text("Help & Support") },
            text = {
                Text(
                    "zPay is a local fintech simulation.\n\n" +
                        "• Default Demo PIN: ${prefs.pinCode}\n" +
                        "• zPay Tap fuses calibrated gyroscope + linear acceleration (with manual fallback) to simulate contactless payments.\n" +
                        "• Use Sensor Diagnostics in Profile to inspect live gyro readings, bias, and sampling rate."
                )
            },
            confirmButton = {
                TextButton(onClick = { showHelpDialog = false }) { Text("Done", color = tokens.accentInteractive) }
            }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = { Text("About zPay") },
            text = {
                Text(
                    "zPay v2.0 — Money, simplified.\n" +
                        "Package: com.zpay.wallet\n\n" +
                        "Built with Kotlin, Jetpack Compose, Material 3, Room, DataStore, and calibrated Android SensorManager fusion.\n\n" +
                        "Disclaimer: Fictional accounts, cards, and local simulations only. Never connects to real banks or NFC payment networks."
                )
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) { Text("Close", color = tokens.accentInteractive) }
            }
        )
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val tokens = LocalZPayTokens.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = tokens.textPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
        }
        Spacer(Modifier.width(12.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
