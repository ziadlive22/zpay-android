package com.zpay.wallet.ui.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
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

private data class NavTabItem(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val isAccent: Boolean = false
)

private val mainTabs = listOf(
    NavTabItem(Routes.HOME, "Home", Icons.Rounded.Home),
    NavTabItem(Routes.WALLET, "Wallet", Icons.Rounded.AccountBalanceWallet),
    NavTabItem(Routes.TAP, "Tap", Icons.Rounded.Contactless, isAccent = true),
    NavTabItem(Routes.ACTIVITY, "Activity", Icons.Rounded.Insights),
    NavTabItem(Routes.PROFILE, "Profile", Icons.Rounded.Person)
)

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
        containerColor = tokens.bgPrimary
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

            // Floating Liquid Glass Capsule Bar overlay with soft scroll fade scrim underneath
            if (showBottomBar) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    tokens.bgPrimary.copy(alpha = 0.78f),
                                    tokens.bgPrimary.copy(alpha = 0.96f)
                                )
                            )
                        )
                ) {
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
 * Floating Liquid Glass Morphing Capsule Tab Bar (v3).
 * Features a spring-driven internal glass selection lens that physically glides across tabs,
 * subtle chromatic rim highlight, and tactile haptic ticks.
 */
@Composable
private fun LiquidGlassBottomNavBar(
    currentRoute: String,
    onSelectTab: (String) -> Unit
) {
    val tokens = LocalZPayTokens.current
    val haptic = LocalHapticFeedback.current
    val activeIdx = mainTabs.indexOfFirst { it.route == currentRoute }.coerceAtLeast(0)
    val activeTabIsAccent = mainTabs[activeIdx].isAccent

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
            contentPadding = PaddingValues(6.dp)
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                val tabWidth = maxWidth / mainTabs.size
                val lensOffset by animateDpAsState(
                    targetValue = tabWidth * activeIdx,
                    animationSpec = if (tokens.reducedMotion) {
                        tween(0)
                    } else {
                        spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMedium)
                    },
                    label = "navLensOffset"
                )
                val lensFill by animateColorAsState(
                    targetValue = when {
                        activeTabIsAccent -> tokens.accentInteractive.copy(alpha = if (tokens.isDark) 0.24f else 0.16f)
                        tokens.isDark -> Color(0x22FFFFFF)
                        else -> Color(0x140D1321)
                    },
                    animationSpec = tween(180),
                    label = "navLensFill"
                )
                val lensBorder by animateColorAsState(
                    targetValue = when {
                        activeTabIsAccent -> tokens.accentInteractive.copy(alpha = 0.45f)
                        tokens.isDark -> Color(0x2EFFFFFF)
                        else -> Color(0x1A0D1321)
                    },
                    animationSpec = tween(180),
                    label = "navLensBorder"
                )

                // Gliding optical selection lens
                Box(
                    modifier = Modifier
                        .offset(x = lensOffset)
                        .width(tabWidth)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(ZPayRadius.pill))
                        .background(lensFill)
                        .border(0.75.dp, lensBorder, RoundedCornerShape(ZPayRadius.pill))
                )

                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    mainTabs.forEach { tab ->
                        val selected = tab.route == currentRoute
                        val tint by animateColorAsState(
                            targetValue = when {
                                selected && tab.isAccent -> tokens.accentInteractive
                                selected -> tokens.textPrimary
                                tab.isAccent -> tokens.accentInteractive.copy(alpha = 0.82f)
                                else -> tokens.textTertiary
                            },
                            animationSpec = tween(160),
                            label = "navTabTint"
                        )
                        val interactionSource = remember { MutableInteractionSource() }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(ZPayRadius.pill))
                                .clickable(
                                    interactionSource = interactionSource,
                                    indication = null,
                                    role = Role.Tab
                                ) {
                                    if (!selected) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                    onSelectTab(tab.route)
                                }
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label,
                                tint = tint,
                                modifier = Modifier.size(if (tab.isAccent) 23.dp else 21.dp)
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = tint,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}
