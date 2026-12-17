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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.zpay.wallet.data.model.AppLanguage
import com.zpay.wallet.data.model.Currency
import com.zpay.wallet.data.model.TapSensitivity
import com.zpay.wallet.data.model.ThemeMode
import com.zpay.wallet.ui.components.DemoBadge
import com.zpay.wallet.ui.components.GlassCard
import com.zpay.wallet.ui.theme.CyanAccent
import com.zpay.wallet.ui.theme.ElectricViolet
import com.zpay.wallet.ui.theme.ErrorRed
import com.zpay.wallet.ui.theme.LocalZPayColors
import com.zpay.wallet.ui.theme.PureWhite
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
    onToggleHaptics: (Boolean) -> Unit,
    onOpenNotifications: () -> Unit,
    onSignOut: () -> Unit
) {
    val prefs = uiState.preferences
    val zColors = LocalZPayColors.current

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
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Profile & Settings", style = MaterialTheme.typography.headlineLarge)
                IconButton(onClick = onOpenNotifications) {
                    Icon(Icons.Rounded.Notifications, contentDescription = "Notifications", tint = CyanAccent)
                }
            }
        }

        // Profile Card
        item {
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(ElectricViolet, CyanAccent))),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(initials, color = PureWhite, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text(prefs.profile.fullName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text(prefs.profile.username, style = MaterialTheme.typography.bodyMedium, color = CyanAccent)
                            Text(prefs.profile.email, style = MaterialTheme.typography.labelMedium, color = zColors.mutedText)
                            Text(prefs.profile.phone, style = MaterialTheme.typography.labelSmall, color = zColors.mutedText)
                        }
                    }
                    IconButton(onClick = { showEditProfileDialog = true }) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit Profile", tint = CyanAccent)
                    }
                }
            }
        }

        // Appearance & Preferences
        item {
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("Appearance & Display", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)

                    Text("Theme", style = MaterialTheme.typography.labelMedium, color = zColors.mutedText)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = prefs.themeMode == mode,
                                onClick = { onSelectTheme(mode) },
                                label = { Text(mode.label) }
                            )
                        }
                    }

                    Text("Display Currency", style = MaterialTheme.typography.labelMedium, color = zColors.mutedText)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Currency.entries.forEach { currency ->
                            FilterChip(
                                selected = prefs.selectedCurrency == currency,
                                onClick = { onSelectCurrency(currency) },
                                label = { Text(currency.code) }
                            )
                        }
                    }

                    Text("Language Preference", style = MaterialTheme.typography.labelMedium, color = zColors.mutedText)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppLanguage.entries.forEach { lang ->
                            FilterChip(
                                selected = prefs.language == lang,
                                onClick = { onSelectLanguage(lang) },
                                label = { Text(lang.label) }
                            )
                        }
                    }
                }
            }
        }

        // zPay Tap & Haptics Settings
        item {
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("zPay Tap Motion Settings", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        DemoBadge("SENSORS")
                    }
                    Text("Motion Sensitivity", style = MaterialTheme.typography.labelMedium, color = zColors.mutedText)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TapSensitivity.entries.forEach { sens ->
                            FilterChip(
                                selected = prefs.tapSensitivity == sens,
                                onClick = { onSelectTapSensitivity(sens) },
                                label = { Text(sens.name.lowercase().replaceFirstChar { it.uppercase() }) }
                            )
                        }
                    }
                    SettingSwitchRow(
                        title = "Haptic Feedback",
                        subtitle = "Vibrate when a simulated tap gesture is recognized",
                        checked = prefs.hapticFeedbackEnabled,
                        onCheckedChange = onToggleHaptics
                    )
                }
            }
        }

        // Security & Notifications
        item {
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Security & Alerts", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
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
                    OutlinedButton(
                        onClick = { showChangePinDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.Lock, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Change 4-Digit Demo PIN (Current: ${prefs.pinCode})")
                    }
                }
            }
        }

        // Help, About & Sign Out
        item {
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { showHelpDialog = true }, modifier = Modifier.fillMaxWidth()) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.AutoMirrored.Rounded.HelpOutline, null, tint = CyanAccent)
                            Spacer(Modifier.width(10.dp))
                            Text("Help & Support", color = MaterialTheme.colorScheme.onBackground)
                        }
                    }
                    TextButton(onClick = { showAboutDialog = true }, modifier = Modifier.fillMaxWidth()) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Info, null, tint = ElectricViolet)
                            Spacer(Modifier.width(10.dp))
                            Text("About zPay", color = MaterialTheme.colorScheme.onBackground)
                        }
                    }
                    TextButton(onClick = onSignOut, modifier = Modifier.fillMaxWidth()) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Logout, null, tint = ErrorRed)
                            Spacer(Modifier.width(10.dp))
                            Text("Sign Out of Demo Session", color = ErrorRed)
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
            title = { Text("Edit Demo Profile") },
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
                }) { Text("Save", color = CyanAccent) }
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
                TextButton(
                    enabled = newPin.length == 4,
                    onClick = {
                        onUpdatePin(newPin)
                        showChangePinDialog = false
                    }
                ) { Text("Update PIN", color = CyanAccent) }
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
                    "zPay is a simulated fintech showcase application.\n\n" +
                        "• Default Demo PIN: ${prefs.pinCode}\n" +
                        "• zPay Tap uses your Android gyroscope and accelerometer (with manual fallback if sensors are absent) to simulate contactless payments.\n" +
                        "• All balances, FX rates, cards, and receipts are stored locally on your device."
                )
            },
            confirmButton = {
                TextButton(onClick = { showHelpDialog = false }) { Text("Got it", color = CyanAccent) }
            }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = { Text("About zPay") },
            text = {
                Text(
                    "zPay v1.0.0 — Money, simplified.\n" +
                        "Package: com.zpay.wallet\n\n" +
                        "Built with Kotlin, Jetpack Compose, Material 3, Room, DataStore, and Android SensorManager.\n\n" +
                        "Disclaimer: zPay uses fictional accounts, fictional merchants, and local simulations only. It never connects to real banking infrastructure or actual NFC payment networks."
                )
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) { Text("Close", color = CyanAccent) }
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
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = LocalZPayColors.current.mutedText)
        }
        Spacer(Modifier.width(12.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
