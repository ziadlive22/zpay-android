package com.zpay.wallet.ui.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Contactless
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.zpay.wallet.ui.components.TransactionReceiptDialog
import com.zpay.wallet.ui.screens.AccountConfirmationScreen
import com.zpay.wallet.ui.screens.AnalyticsScreen
import com.zpay.wallet.ui.screens.BiometricSimulationScreen
import com.zpay.wallet.ui.screens.CardsScreen
import com.zpay.wallet.ui.screens.CreateAccountScreen
import com.zpay.wallet.ui.screens.DashboardScreen
import com.zpay.wallet.ui.screens.IntroSlidesScreen
import com.zpay.wallet.ui.screens.NotificationsScreen
import com.zpay.wallet.ui.screens.PaymentCenterScreen
import com.zpay.wallet.ui.screens.PinSetupScreen
import com.zpay.wallet.ui.screens.ProfileSettingsScreen
import com.zpay.wallet.ui.screens.ReceiveMoneyScreen
import com.zpay.wallet.ui.screens.SendMoneyScreen
import com.zpay.wallet.ui.screens.SensorDiagnosticsScreen
import com.zpay.wallet.ui.screens.SignInScreen
import com.zpay.wallet.ui.screens.SplashScreen
import com.zpay.wallet.ui.screens.WalletScreen
import com.zpay.wallet.ui.screens.WelcomeScreen
import com.zpay.wallet.ui.screens.ZPayTapScreen
import com.zpay.wallet.ui.theme.LiquidGlassSurface
import com.zpay.wallet.ui.theme.LiquidGlassVariant
import com.zpay.wallet.ui.theme.LocalZPayTokens
import com.zpay.wallet.ui.theme.ZPayRadius
import com.zpay.wallet.ui.viewmodel.ZPayUiState
import com.zpay.wallet.ui.viewmodel.ZPayViewModel

object Routes {
    const val SPLASH = "splash"
    const val WELCOME = "welcome"
    const val INTRO = "intro"
    const val SIGN_IN = "sign_in"
    const val CREATE_ACCOUNT = "create_account"
    const val ACCOUNT_CONFIRMATION = "account_confirmation"
    const val PIN_SETUP = "pin_setup"
    const val BIOMETRIC = "biometric"

    // Main Bottom Bar Tabs
    const val HOME = "home"
    const val WALLET = "wallet"
    const val WALLET_TOPUP = "wallet_topup"
    const val TAP = "tap"
    const val ACTIVITY = "activity"
    const val PROFILE = "profile"

    // Sub-screens
    const val SEND = "send"
    const val RECEIVE = "receive"
    const val CARDS = "cards"
    const val PAY_CENTER = "pay_center"
    const val NOTIFICATIONS = "notifications"
    const val SENSOR_DIAGNOSTICS = "sensor_diagnostics"
}

private val bottomBarRoutes = setOf(
    Routes.HOME,
    Routes.WALLET,
    Routes.TAP,
    Routes.ACTIVITY,
    Routes.PROFILE
)

@Composable
fun ZPayAppRoot(
    viewModel: ZPayViewModel,
    uiState: ZPayUiState
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val tokens = LocalZPayTokens.current

    var draftName by remember { mutableStateOf(uiState.preferences.profile.fullName) }
    var draftUsername by remember { mutableStateOf(uiState.preferences.profile.username) }
    var draftEmail by remember { mutableStateOf(uiState.preferences.profile.email) }
    var draftPhone by remember { mutableStateOf(uiState.preferences.profile.phone) }
    var draftPin by remember { mutableStateOf(uiState.preferences.pinCode) }

    val showBottomBar = currentRoute in bottomBarRoutes

    Scaffold(
        containerColor = tokens.bgPrimary,
        bottomBar = {
            if (showBottomBar) {
                LiquidGlassBottomNavBar(
                    currentRoute = currentRoute ?: Routes.HOME,
                    onSelectTab = { route ->
                        navController.navigate(route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { _ ->
        Box(modifier = Modifier.fillMaxSize()) {
            NavHost(
                navController = navController,
                startDestination = Routes.SPLASH,
                enterTransition = {
                    if (tokens.reducedMotion) EnterTransition.None else fadeIn(tween(180))
                },
                exitTransition = {
                    if (tokens.reducedMotion) ExitTransition.None else fadeOut(tween(140))
                }
            ) {
                composable(Routes.SPLASH) {
                    SplashScreen(
                        isReady = uiState.isReady,
                        isLoggedIn = uiState.preferences.isLoggedIn,
                        onNavigateToWelcome = {
                            navController.navigate(Routes.WELCOME) {
                                popUpTo(Routes.SPLASH) { inclusive = true }
                            }
                        },
                        onNavigateToMain = {
                            navController.navigate(Routes.HOME) {
                                popUpTo(Routes.SPLASH) { inclusive = true }
                            }
                        }
                    )
                }

                composable(Routes.WELCOME) {
                    WelcomeScreen(
                        onGetStarted = { navController.navigate(Routes.INTRO) },
                        onSignIn = { navController.navigate(Routes.SIGN_IN) },
                        onQuickDemoLogin = {
                            viewModel.signInDemo()
                            navController.navigate(Routes.HOME) {
                                popUpTo(Routes.WELCOME) { inclusive = true }
                            }
                        }
                    )
                }

                composable(Routes.INTRO) {
                    IntroSlidesScreen(
                        onCreateAccount = { navController.navigate(Routes.CREATE_ACCOUNT) },
                        onSignIn = { navController.navigate(Routes.SIGN_IN) }
                    )
                }

                composable(Routes.SIGN_IN) {
                    SignInScreen(
                        rememberedEmail = uiState.preferences.profile.email,
                        onBack = { navController.popBackStack() },
                        onSignInSuccess = {
                            viewModel.signInDemo()
                            navController.navigate(Routes.HOME) {
                                popUpTo(0) { inclusive = true }
                            }
                        },
                        onGoToCreateAccount = { navController.navigate(Routes.CREATE_ACCOUNT) }
                    )
                }

                composable(Routes.CREATE_ACCOUNT) {
                    CreateAccountScreen(
                        onBack = { navController.popBackStack() },
                        onAccountCreated = { fullName, username, email, phone ->
                            draftName = fullName
                            draftUsername = username
                            draftEmail = email
                            draftPhone = phone
                            navController.navigate(Routes.ACCOUNT_CONFIRMATION)
                        }
                    )
                }

                composable(Routes.ACCOUNT_CONFIRMATION) {
                    AccountConfirmationScreen(
                        fullName = draftName,
                        username = draftUsername,
                        onContinueToPin = { navController.navigate(Routes.PIN_SETUP) }
                    )
                }

                composable(Routes.PIN_SETUP) {
                    PinSetupScreen(
                        onBack = { navController.popBackStack() },
                        onPinConfirmed = { pin ->
                            draftPin = pin
                            navController.navigate(Routes.BIOMETRIC)
                        }
                    )
                }

                composable(Routes.BIOMETRIC) {
                    BiometricSimulationScreen(
                        onComplete = { biometricEnabled ->
                            viewModel.completeOnboardingAndLogin(
                                fullName = draftName,
                                username = draftUsername,
                                email = draftEmail,
                                phone = draftPhone,
                                pinCode = draftPin,
                                biometricEnabled = biometricEnabled
                            )
                            navController.navigate(Routes.HOME) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    )
                }

                composable(Routes.HOME) {
                    DashboardScreen(
                        uiState = uiState,
                        onToggleBalanceHidden = viewModel::toggleBalanceHidden,
                        onCycleCurrency = viewModel::setCurrency,
                        onNavigateSend = { navController.navigate(Routes.SEND) },
                        onNavigateReceive = { navController.navigate(Routes.RECEIVE) },
                        onNavigateTopUp = { navController.navigate(Routes.WALLET_TOPUP) },
                        onNavigatePayCenter = { navController.navigate(Routes.PAY_CENTER) },
                        onNavigateTap = { navController.navigate(Routes.TAP) },
                        onNavigateCards = { navController.navigate(Routes.CARDS) },
                        onNavigateWallet = { navController.navigate(Routes.WALLET) },
                        onNavigateAnalytics = { navController.navigate(Routes.ACTIVITY) },
                        onNavigateNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                        onNavigateProfile = { navController.navigate(Routes.PROFILE) },
                        onOpenReceipt = viewModel::openReceipt
                    )
                }

                composable(Routes.WALLET) {
                    WalletScreen(
                        uiState = uiState,
                        openTopUpInitially = false,
                        onSelectCurrency = viewModel::setCurrency,
                        onTopUp = viewModel::topUpWallet,
                        onNavigateCards = { navController.navigate(Routes.CARDS) },
                        onNavigateReceive = { navController.navigate(Routes.RECEIVE) },
                        onOpenReceipt = viewModel::openReceipt
                    )
                }

                composable(Routes.WALLET_TOPUP) {
                    WalletScreen(
                        uiState = uiState,
                        openTopUpInitially = true,
                        onSelectCurrency = viewModel::setCurrency,
                        onTopUp = viewModel::topUpWallet,
                        onNavigateCards = { navController.navigate(Routes.CARDS) },
                        onNavigateReceive = { navController.navigate(Routes.RECEIVE) },
                        onOpenReceipt = viewModel::openReceipt
                    )
                }

                composable(Routes.TAP) {
                    ZPayTapScreen(
                        uiState = uiState,
                        onSelectSensitivity = viewModel::setTapSensitivity,
                        onOpenDiagnostics = { navController.navigate(Routes.SENSOR_DIAGNOSTICS) },
                        onExecuteTapPayment = viewModel::executeSimulatedTapPayment,
                        onOpenReceipt = viewModel::openReceipt
                    )
                }

                composable(Routes.ACTIVITY) {
                    AnalyticsScreen(
                        uiState = uiState,
                        onNavigatePayCenter = { navController.navigate(Routes.PAY_CENTER) }
                    )
                }

                composable(Routes.PROFILE) {
                    ProfileSettingsScreen(
                        uiState = uiState,
                        onUpdateProfile = viewModel::updateProfile,
                        onUpdatePin = viewModel::updatePin,
                        onToggleBiometric = viewModel::setBiometricEnabled,
                        onSelectTheme = viewModel::setThemeMode,
                        onSelectLanguage = viewModel::setLanguage,
                        onSelectCurrency = viewModel::setCurrency,
                        onToggleNotifications = viewModel::setNotificationsEnabled,
                        onSelectTapSensitivity = viewModel::setTapSensitivity,
                        onSelectTapSmoothing = viewModel::setTapSmoothing,
                        onToggleInvertAxis = viewModel::setInvertTapAxis,
                        onToggleHaptics = viewModel::setHapticFeedback,
                        onToggleReducedTransparency = viewModel::setReducedTransparency,
                        onToggleReducedMotion = viewModel::setReducedMotion,
                        onOpenNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                        onOpenSensorDiagnostics = { navController.navigate(Routes.SENSOR_DIAGNOSTICS) },
                        onSignOut = {
                            viewModel.signOut()
                            navController.navigate(Routes.WELCOME) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    )
                }

                composable(Routes.SEND) {
                    SendMoneyScreen(
                        uiState = uiState,
                        onBack = { navController.popBackStack() },
                        onExecuteSend = viewModel::sendMoney,
                        onOpenReceipt = viewModel::openReceipt
                    )
                }

                composable(Routes.RECEIVE) {
                    ReceiveMoneyScreen(
                        uiState = uiState,
                        onBack = { navController.popBackStack() },
                        onCreateRequest = viewModel::createPaymentRequest,
                        onSimulateFulfill = viewModel::fulfillPaymentRequest
                    )
                }

                composable(Routes.CARDS) {
                    CardsScreen(
                        uiState = uiState,
                        onBack = { navController.popBackStack() },
                        onSelectCard = viewModel::selectCard,
                        onToggleFreeze = viewModel::toggleCardFreeze,
                        onOpenReceipt = viewModel::openReceipt
                    )
                }

                composable(Routes.PAY_CENTER) {
                    PaymentCenterScreen(
                        uiState = uiState,
                        onBack = { navController.popBackStack() },
                        onPayService = viewModel::payService,
                        onOpenReceipt = viewModel::openReceipt
                    )
                }

                composable(Routes.NOTIFICATIONS) {
                    NotificationsScreen(
                        uiState = uiState,
                        onBack = { navController.popBackStack() },
                        onMarkRead = viewModel::markNotificationRead,
                        onMarkAllRead = viewModel::markAllNotificationsRead
                    )
                }

                composable(Routes.SENSOR_DIAGNOSTICS) {
                    SensorDiagnosticsScreen(
                        uiState = uiState,
                        onBack = { navController.popBackStack() },
                        onSelectSensitivity = viewModel::setTapSensitivity,
                        onSelectSmoothing = viewModel::setTapSmoothing,
                        onToggleInvertAxis = viewModel::setInvertTapAxis
                    )
                }
            }

            uiState.selectedReceipt?.let { receipt ->
                TransactionReceiptDialog(
                    transaction = receipt,
                    currency = uiState.preferences.selectedCurrency,
                    onDismiss = { viewModel.openReceipt(null) }
                )
            }
        }
    }
}

/**
 * Floating Liquid Glass Capsule Tab Bar.
 * Follows Apple HIG Liquid Glass guidance: floats cleanly above scrollable content
 * with specular rim lighting and an internal tinted selection lens.
 */
@Composable
private fun LiquidGlassBottomNavBar(
    currentRoute: String,
    onSelectTab: (String) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        LiquidGlassSurface(
            modifier = Modifier.fillMaxWidth(),
            variant = LiquidGlassVariant.REGULAR,
            cornerRadius = ZPayRadius.pill,
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassNavTab("Home", Icons.Rounded.Home, currentRoute == Routes.HOME, false, Modifier.weight(1f)) {
                    onSelectTab(Routes.HOME)
                }
                GlassNavTab("Wallet", Icons.Rounded.AccountBalanceWallet, currentRoute == Routes.WALLET, false, Modifier.weight(1f)) {
                    onSelectTab(Routes.WALLET)
                }
                GlassNavTab("Tap", Icons.Rounded.Contactless, currentRoute == Routes.TAP, true, Modifier.weight(1f)) {
                    onSelectTab(Routes.TAP)
                }
                GlassNavTab("Activity", Icons.Rounded.Insights, currentRoute == Routes.ACTIVITY, false, Modifier.weight(1f)) {
                    onSelectTab(Routes.ACTIVITY)
                }
                GlassNavTab("Profile", Icons.Rounded.Person, currentRoute == Routes.PROFILE, false, Modifier.weight(1f)) {
                    onSelectTab(Routes.PROFILE)
                }
            }
        }
    }
}

@Composable
private fun GlassNavTab(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    isAccentTab: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val tokens = LocalZPayTokens.current
    val activeBg = when {
        selected && isAccentTab -> tokens.accentInteractive.copy(alpha = 0.18f)
        selected -> tokens.textPrimary.copy(alpha = if (tokens.isDark) 0.12f else 0.08f)
        else -> Color.Transparent
    }
    val tint = when {
        selected && isAccentTab -> tokens.accentInteractive
        selected -> tokens.textPrimary
        isAccentTab -> tokens.accentInteractive.copy(alpha = 0.85f)
        else -> tokens.textTertiary
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .height(52.dp)
            .clip(RoundedCornerShape(ZPayRadius.pill))
            .background(activeBg)
            .clickable(role = Role.Tab, onClick = onClick)
            .padding(horizontal = 4.dp)
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(21.dp))
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = tint,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1
        )
    }
}
