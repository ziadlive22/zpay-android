package com.zpay.wallet.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.zpay.wallet.data.model.AppLanguage
import com.zpay.wallet.data.model.AppPreferences
import com.zpay.wallet.data.model.Currency
import com.zpay.wallet.data.model.TapSensitivity
import com.zpay.wallet.data.model.TapSmoothing
import com.zpay.wallet.data.model.ThemeMode
import com.zpay.wallet.data.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.zPayDataStore: DataStore<Preferences> by preferencesDataStore(name = "zpay_prefs")

class PreferencesManager(private val context: Context) {

    private object Keys {
        val ONBOARDING_COMPLETE = booleanPreferencesKey("onboarding_complete")
        val LOGGED_IN = booleanPreferencesKey("logged_in")
        val PIN_CODE = stringPreferencesKey("pin_code")
        val BIOMETRIC_ENABLED = booleanPreferencesKey("biometric_enabled")
        val BALANCE_HIDDEN = booleanPreferencesKey("balance_hidden")
        val BALANCE_EGP = doublePreferencesKey("balance_egp")
        val PENDING_BALANCE_EGP = doublePreferencesKey("pending_balance_egp")
        val CURRENCY = stringPreferencesKey("currency")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val LANGUAGE = stringPreferencesKey("language")
        val TAP_SENSITIVITY = stringPreferencesKey("tap_sensitivity")
        val TAP_SMOOTHING = stringPreferencesKey("tap_smoothing")
        val INVERT_TAP_AXIS = booleanPreferencesKey("invert_tap_axis")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val REDUCED_TRANSPARENCY = booleanPreferencesKey("reduced_transparency")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
        val MONTHLY_BUDGET_EGP = doublePreferencesKey("monthly_budget_egp")
        val FULL_NAME = stringPreferencesKey("full_name")
        val USERNAME = stringPreferencesKey("username")
        val EMAIL = stringPreferencesKey("email")
        val PHONE = stringPreferencesKey("phone")
    }

    val preferencesFlow: Flow<AppPreferences> = context.zPayDataStore.data.map { prefs ->
        AppPreferences(
            isOnboardingComplete = prefs[Keys.ONBOARDING_COMPLETE] ?: false,
            isLoggedIn = prefs[Keys.LOGGED_IN] ?: false,
            pinCode = prefs[Keys.PIN_CODE] ?: "1234",
            biometricEnabled = prefs[Keys.BIOMETRIC_ENABLED] ?: true,
            balanceHidden = prefs[Keys.BALANCE_HIDDEN] ?: false,
            balanceEgp = prefs[Keys.BALANCE_EGP] ?: 24850.75,
            pendingBalanceEgp = prefs[Keys.PENDING_BALANCE_EGP] ?: 1250.00,
            selectedCurrency = runCatching {
                Currency.valueOf(prefs[Keys.CURRENCY] ?: Currency.EGP.name)
            }.getOrDefault(Currency.EGP),
            themeMode = runCatching {
                ThemeMode.valueOf(prefs[Keys.THEME_MODE] ?: ThemeMode.DARK.name)
            }.getOrDefault(ThemeMode.DARK),
            language = runCatching {
                AppLanguage.valueOf(prefs[Keys.LANGUAGE] ?: AppLanguage.ENGLISH.name)
            }.getOrDefault(AppLanguage.ENGLISH),
            tapSensitivity = runCatching {
                TapSensitivity.valueOf(prefs[Keys.TAP_SENSITIVITY] ?: TapSensitivity.MEDIUM.name)
            }.getOrDefault(TapSensitivity.MEDIUM),
            tapSmoothing = runCatching {
                TapSmoothing.valueOf(prefs[Keys.TAP_SMOOTHING] ?: TapSmoothing.BALANCED.name)
            }.getOrDefault(TapSmoothing.BALANCED),
            invertTapAxis = prefs[Keys.INVERT_TAP_AXIS] ?: false,
            hapticFeedbackEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
            reducedTransparency = prefs[Keys.REDUCED_TRANSPARENCY] ?: false,
            reducedMotion = prefs[Keys.REDUCED_MOTION] ?: false,
            monthlyBudgetEgp = prefs[Keys.MONTHLY_BUDGET_EGP] ?: 15000.0,
            profile = UserProfile(
                fullName = prefs[Keys.FULL_NAME] ?: "Ziad Hassan",
                username = prefs[Keys.USERNAME] ?: "@ziad.zpay",
                email = prefs[Keys.EMAIL] ?: "ziad.demo@zpay.app",
                phone = prefs[Keys.PHONE] ?: "+20 100 555 0192"
            )
        )
    }

    suspend fun completeOnboardingAndLogin(
        fullName: String? = null,
        username: String? = null,
        email: String? = null,
        phone: String? = null,
        pinCode: String? = null,
        biometricEnabled: Boolean? = null
    ) {
        context.zPayDataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_COMPLETE] = true
            prefs[Keys.LOGGED_IN] = true
            fullName?.takeIf { it.isNotBlank() }?.let { prefs[Keys.FULL_NAME] = it }
            username?.takeIf { it.isNotBlank() }?.let {
                prefs[Keys.USERNAME] = if (it.startsWith("@")) it else "@$it"
            }
            email?.takeIf { it.isNotBlank() }?.let { prefs[Keys.EMAIL] = it }
            phone?.takeIf { it.isNotBlank() }?.let { prefs[Keys.PHONE] = it }
            pinCode?.takeIf { it.length == 4 }?.let { prefs[Keys.PIN_CODE] = it }
            biometricEnabled?.let { prefs[Keys.BIOMETRIC_ENABLED] = it }
        }
    }

    suspend fun setLoggedIn(loggedIn: Boolean) {
        context.zPayDataStore.edit { it[Keys.LOGGED_IN] = loggedIn }
    }

    suspend fun setPin(pin: String) {
        context.zPayDataStore.edit { it[Keys.PIN_CODE] = pin }
    }

    suspend fun setBiometricEnabled(enabled: Boolean) {
        context.zPayDataStore.edit { it[Keys.BIOMETRIC_ENABLED] = enabled }
    }

    suspend fun toggleBalanceHidden(hidden: Boolean) {
        context.zPayDataStore.edit { it[Keys.BALANCE_HIDDEN] = hidden }
    }

    suspend fun updateBalanceEgp(newBalance: Double) {
        context.zPayDataStore.edit { it[Keys.BALANCE_EGP] = newBalance }
    }

    suspend fun setCurrency(currency: Currency) {
        context.zPayDataStore.edit { it[Keys.CURRENCY] = currency.name }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.zPayDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.zPayDataStore.edit { it[Keys.LANGUAGE] = language.name }
    }

    suspend fun setTapSensitivity(sensitivity: TapSensitivity) {
        context.zPayDataStore.edit { it[Keys.TAP_SENSITIVITY] = sensitivity.name }
    }

    suspend fun setTapSmoothing(smoothing: TapSmoothing) {
        context.zPayDataStore.edit { it[Keys.TAP_SMOOTHING] = smoothing.name }
    }

    suspend fun setInvertTapAxis(inverted: Boolean) {
        context.zPayDataStore.edit { it[Keys.INVERT_TAP_AXIS] = inverted }
    }

    suspend fun setHapticFeedback(enabled: Boolean) {
        context.zPayDataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.zPayDataStore.edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun setReducedTransparency(enabled: Boolean) {
        context.zPayDataStore.edit { it[Keys.REDUCED_TRANSPARENCY] = enabled }
    }

    suspend fun setReducedMotion(enabled: Boolean) {
        context.zPayDataStore.edit { it[Keys.REDUCED_MOTION] = enabled }
    }

    suspend fun updateProfile(fullName: String, username: String, email: String, phone: String) {
        context.zPayDataStore.edit { prefs ->
            prefs[Keys.FULL_NAME] = fullName.trim()
            val normalizedUser = username.trim().let { if (it.startsWith("@")) it else "@$it" }
            prefs[Keys.USERNAME] = normalizedUser
            prefs[Keys.EMAIL] = email.trim()
            prefs[Keys.PHONE] = phone.trim()
        }
    }
}
