package com.zpay.wallet.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.zpay.wallet.data.model.AppLanguage
import com.zpay.wallet.data.model.Currency
import com.zpay.wallet.data.model.TapSensitivity
import com.zpay.wallet.data.model.TapSmoothing
import com.zpay.wallet.data.model.ThemeMode
import com.zpay.wallet.ui.components.ZPayGlassDialog
import com.zpay.wallet.ui.components.ZPayPrimaryButton
import com.zpay.wallet.ui.components.ZPaySecondaryButton
import com.zpay.wallet.ui.components.ZPaySegmentedControl
import com.zpay.wallet.ui.components.ZPaySurfaceCard
import com.zpay.wallet.ui.components.ZPayTextField
import com.zpay.wallet.ui.theme.LiquidGlassSurface
import com.zpay.wallet.ui.theme.LiquidGlassVariant
import com.zpay.wallet.ui.theme.LocalZPayTokens
import com.zpay.wallet.ui.theme.ZPayAmbientCanvas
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

    ZPayAmbientCanvas(glowCenterYFraction = 0.04f) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = ZPaySpacing.lg, end = ZPaySpacing.lg, top = ZPaySpacing.md, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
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

            // Identity Hero Banner
            item {
                ZPaySurfaceCard(contentPadding = PaddingValues(ZPaySpacing.lg)) {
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
                                    .background(tokens.accentSoft)
                                    .border(1.dp, tokens.accentInteractive.copy(alpha = 0.35f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(initials, color = tokens.accentInteractive, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(prefs.profile.fullName, style = MaterialTheme.typography.titleLarge, color = tokens.textPrimary)
                                Text(prefs.profile.username, style = MaterialTheme.typography.bodySmall, color = tokens.accentInteractive, fontWeight = FontWeight.Medium)
                                Text(prefs.profile.email, style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
                                Text(prefs.profile.phone, style = MaterialTheme.typography.labelSmall, color = tokens.textTertiary)
                            }
                        }
                        LiquidGlassSurface(
                            modifier = Modifier.size(40.dp),
                            variant = LiquidGlassVariant.REGULAR,
                            cornerRadius = ZPayRadius.pill,
                            onClick = { showEditProfileDialog = true }
                        ) {
                            Icon(
                                Icons.Rounded.Edit,
                                contentDescription = "Edit Profile",
                                tint = tokens.textPrimary,
                                modifier = Modifier.align(Alignment.Center).size(18.dp)
                            )
                        }
                    }
                }
            }

            // Appearance & Accessibility
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Appearance & accessibility", style = MaterialTheme.typography.labelMedium, color = tokens.textTertiary)
                    ZPaySurfaceCard(contentPadding = PaddingValues(ZPaySpacing.lg)) {
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Theme", style = MaterialTheme.typography.titleSmall, color = tokens.textPrimary)
                                ZPaySegmentedControl(
                                    options = ThemeMode.entries,
                                    selectedOption = prefs.themeMode,
                                    labelFor = { it.label },
                                    onSelect = onSelectTheme
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Display currency", style = MaterialTheme.typography.titleSmall, color = tokens.textPrimary)
                                ZPaySegmentedControl(
                                    options = Currency.entries,
                                    selectedOption = prefs.selectedCurrency,
                                    labelFor = { it.code },
                                    onSelect = onSelectCurrency
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Language", style = MaterialTheme.typography.titleSmall, color = tokens.textPrimary)
                                ZPaySegmentedControl(
                                    options = AppLanguage.entries,
                                    selectedOption = prefs.language,
                                    labelFor = { it.label },
                                    onSelect = onSelectLanguage
                                )
                            }

                            HorizontalDivider(color = tokens.separator)

                            SettingSwitchRow(
                                title = "Reduced transparency",
                                subtitle = "Replaces Liquid Glass translucency with high-contrast opaque surfaces",
                                checked = prefs.reducedTransparency,
                                onCheckedChange = onToggleReducedTransparency
                            )
                            SettingSwitchRow(
                                title = "Reduced motion",
                                subtitle = "Minimizes spring physics, specular shifts, and pulsing waves",
                                checked = prefs.reducedMotion,
                                onCheckedChange = onToggleReducedMotion
                            )
                        }
                    }
                }
            }

            // Gyroscope & zPay Tap
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("zPay Tap & gyroscope", style = MaterialTheme.typography.labelMedium, color = tokens.textTertiary)
                    ZPaySurfaceCard(contentPadding = PaddingValues(ZPaySpacing.lg)) {
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Tap sensitivity", style = MaterialTheme.typography.titleSmall, color = tokens.textPrimary)
                                ZPaySegmentedControl(
                                    options = TapSensitivity.entries,
                                    selectedOption = prefs.tapSensitivity,
                                    labelFor = { it.shortLabel },
                                    onSelect = onSelectTapSensitivity
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Gyroscope smoothing", style = MaterialTheme.typography.titleSmall, color = tokens.textPrimary)
                                ZPaySegmentedControl(
                                    options = TapSmoothing.entries,
                                    selectedOption = prefs.tapSmoothing,
                                    labelFor = { it.shortLabel },
                                    onSelect = onSelectTapSmoothing
                                )
                            }

                            HorizontalDivider(color = tokens.separator)

                            SettingSwitchRow(
                                title = "Invert pitch axis",
                                subtitle = "Reverses forward tilt orientation if needed",
                                checked = prefs.invertTapAxis,
                                onCheckedChange = onToggleInvertAxis
                            )
                            SettingSwitchRow(
                                title = "Haptic feedback",
                                subtitle = "Vibrate when a simulated tap gesture is recognized",
                                checked = prefs.hapticFeedbackEnabled,
                                onCheckedChange = onToggleHaptics
                            )

                            HorizontalDivider(color = tokens.separator)

                            SettingsActionRow(
                                icon = Icons.Rounded.Sensors,
                                label = "Sensor Diagnostics",
                                subtitle = "Live horizon, bias calibration & telemetry",
                                onClick = onOpenSensorDiagnostics
                            )
                        }
                    }
                }
            }

            // Security & Alerts
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Security & alerts", style = MaterialTheme.typography.labelMedium, color = tokens.textTertiary)
                    ZPaySurfaceCard(contentPadding = PaddingValues(ZPaySpacing.lg)) {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            SettingSwitchRow(
                                title = "Biometric simulation",
                                subtitle = "Allow simulated biometric unlock",
                                checked = prefs.biometricEnabled,
                                onCheckedChange = onToggleBiometric
                            )
                            SettingSwitchRow(
                                title = "In-app notifications",
                                subtitle = "Show alerts for transfers, requests, and tap payments",
                                checked = prefs.notificationsEnabled,
                                onCheckedChange = onToggleNotifications
                            )
                            HorizontalDivider(color = tokens.separator)
                            SettingsActionRow(
                                icon = Icons.Rounded.Lock,
                                label = "Change Demo PIN",
                                subtitle = "Current PIN: ${prefs.pinCode}",
                                onClick = { showChangePinDialog = true }
                            )
                        }
                    }
                }
            }

            // Support, About & Sign Out
            item {
                ZPaySurfaceCard(contentPadding = PaddingValues(horizontal = ZPaySpacing.lg, vertical = 8.dp)) {
                    Column {
                        SettingsActionRow(
                            icon = Icons.AutoMirrored.Rounded.HelpOutline,
                            label = "Help & Support",
                            onClick = { showHelpDialog = true }
                        )
                        HorizontalDivider(color = tokens.separator)
                        SettingsActionRow(
                            icon = Icons.Rounded.Info,
                            label = "About zPay",
                            subtitle = "Version 3.0.0",
                            onClick = { showAboutDialog = true }
                        )
                        HorizontalDivider(color = tokens.separator)
                        SettingsActionRow(
                            icon = Icons.Rounded.Logout,
                            label = "Sign Out",
                            tint = tokens.error,
                            onClick = onSignOut
                        )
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

        ZPayGlassDialog(
            title = "Edit Profile",
            subtitle = "Updates your local simulated zPay identity.",
            onDismiss = { showEditProfileDialog = false }
        ) {
            ZPayTextField(value = name, onValueChange = { name = it }, label = "Full Name")
            ZPayTextField(value = username, onValueChange = { username = it }, label = "Username")
            ZPayTextField(value = email, onValueChange = { email = it }, label = "Email")
            ZPayTextField(value = phone, onValueChange = { phone = it }, label = "Phone")
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                ZPaySecondaryButton(text = "Cancel", onClick = { showEditProfileDialog = false }, modifier = Modifier.weight(1f))
                ZPayPrimaryButton(
                    text = "Save",
                    useAccentTint = true,
                    onClick = {
                        if (name.isNotBlank() && username.isNotBlank()) {
                            onUpdateProfile(name, username, email, phone)
                            showEditProfileDialog = false
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    if (showChangePinDialog) {
        var newPin by remember { mutableStateOf("") }
        ZPayGlassDialog(
            title = "Change Demo PIN",
            subtitle = "Enter a new 4-digit local demo PIN.",
            onDismiss = { showChangePinDialog = false }
        ) {
            ZPayTextField(
                value = newPin,
                onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) newPin = it },
                label = "New 4-Digit PIN",
                placeholder = "••••",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword)
            )
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                ZPaySecondaryButton(text = "Cancel", onClick = { showChangePinDialog = false }, modifier = Modifier.weight(1f))
                ZPayPrimaryButton(
                    text = "Update",
                    useAccentTint = true,
                    enabled = newPin.length == 4,
                    onClick = { onUpdatePin(newPin); showChangePinDialog = false },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    if (showHelpDialog) {
        ZPayGlassDialog(
            title = "Help & Support",
            onDismiss = { showHelpDialog = false }
        ) {
            Text(
                text = "zPay is a local fintech simulation.\n\n" +
                    "• Default Demo PIN: ${prefs.pinCode}\n" +
                    "• zPay Tap fuses calibrated gyroscope + linear acceleration (with manual fallback) to simulate contactless payments.\n" +
                    "• Open Sensor Diagnostics to view live pitch/roll horizon, bias calibration, and sampling rate.",
                style = MaterialTheme.typography.bodyMedium,
                color = tokens.textSecondary
            )
            ZPayPrimaryButton(text = "Done", useAccentTint = true, onClick = { showHelpDialog = false }, modifier = Modifier.fillMaxWidth())
        }
    }

    if (showAboutDialog) {
        ZPayGlassDialog(
            title = "About zPay",
            subtitle = "v3.0.0 • Money, simplified.",
            onDismiss = { showAboutDialog = false }
        ) {
            Text(
                text = "Package: com.zpay.wallet\n\n" +
                    "Built with Kotlin, Jetpack Compose, Material 3, Room, DataStore, optical Liquid Glass chrome, and calibrated Android SensorManager fusion.\n\n" +
                    "Disclaimer: Fictional accounts, cards, and local simulations only. Never connects to real banks or NFC payment networks.",
                style = MaterialTheme.typography.bodyMedium,
                color = tokens.textSecondary
            )
            ZPayPrimaryButton(text = "Close", useAccentTint = true, onClick = { showAboutDialog = false }, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    label: String,
    subtitle: String? = null,
    tint: Color = LocalZPayTokens.current.textPrimary,
    onClick: () -> Unit
) {
    val tokens = LocalZPayTokens.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(ZPayRadius.sm))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(12.dp))
            Column {
                Text(label, style = MaterialTheme.typography.titleSmall, color = tint, fontWeight = FontWeight.Medium)
                if (!subtitle.isNullOrBlank()) {
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = tokens.textTertiary)
                }
            }
        }
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = tokens.textTertiary, modifier = Modifier.size(20.dp))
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
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = tokens.accentInteractive,
                uncheckedThumbColor = tokens.textSecondary,
                uncheckedTrackColor = tokens.surfaceSubtle,
                uncheckedBorderColor = tokens.borderSubtle
            )
        )
    }
}
