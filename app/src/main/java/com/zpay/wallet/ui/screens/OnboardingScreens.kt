package com.zpay.wallet.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Contactless
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.zpay.wallet.ui.components.DemoBadge
import com.zpay.wallet.ui.components.GlassCard
import com.zpay.wallet.ui.components.GradientButton
import com.zpay.wallet.ui.components.PinPad
import com.zpay.wallet.ui.components.ZPayLogo
import com.zpay.wallet.ui.components.ZPayTopBar
import com.zpay.wallet.ui.theme.CyanAccent
import com.zpay.wallet.ui.theme.ElectricViolet
import com.zpay.wallet.ui.theme.ErrorRed
import com.zpay.wallet.ui.theme.LocalZPayColors
import com.zpay.wallet.ui.theme.PureWhite
import com.zpay.wallet.ui.theme.SuccessGreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(
    isReady: Boolean,
    isLoggedIn: Boolean,
    onNavigateToWelcome: () -> Unit,
    onNavigateToMain: () -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "splash")
    val pulse by infinite.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    LaunchedEffect(isReady, isLoggedIn) {
        if (isReady) {
            delay(1300)
            if (isLoggedIn) onNavigateToMain() else onNavigateToWelcome()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.background,
                        Color(0xFF141B38),
                        MaterialTheme.colorScheme.background
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            ZPayLogo(size = 92.dp, modifier = Modifier.scale(pulse))
            Spacer(Modifier.height(22.dp))
            Text(
                text = "zPay",
                style = MaterialTheme.typography.displayLarge,
                color = PureWhite,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Money, simplified.",
                style = MaterialTheme.typography.titleMedium,
                color = CyanAccent
            )
            Spacer(Modifier.height(18.dp))
            DemoBadge(label = "SIMULATED FINTECH WALLET")
        }
    }
}

@Composable
fun WelcomeScreen(
    onGetStarted: () -> Unit,
    onSignIn: () -> Unit,
    onQuickDemoLogin: () -> Unit
) {
    val zColors = LocalZPayColors.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ZPayLogo(size = 40.dp)
                Spacer(Modifier.width(10.dp))
                Text("zPay", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            }
            DemoBadge("LOCAL DEMO")
        }

        Column(horizontalAlignment = Alignment.Start) {
            Text(
                text = "Your next-gen\ndigital wallet,\nsimplified.",
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(Modifier.height(14.dp))
            Text(
                text = "Experience simulated multi-currency balances, virtual cards, instant transfers, and motion-powered zPay Tap payments — 100% locally simulated.",
                style = MaterialTheme.typography.bodyLarge,
                color = zColors.mutedText
            )
            Spacer(Modifier.height(24.dp))
            GlassCard(contentPadding = PaddingValues(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(ElectricViolet.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Contactless, null, tint = CyanAccent)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Safe Sandbox Mode", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text(
                            "No real bank accounts, cards, or NFC charges are ever used.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = zColors.mutedText
                        )
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            GradientButton(
                text = "Explore Features",
                onClick = onGetStarted,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedButton(
                onClick = onSignIn,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, zColors.glassBorder)
            ) {
                Text("Sign In to Demo Account", style = MaterialTheme.typography.labelLarge)
            }
            TextButton(
                onClick = onQuickDemoLogin,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Continue Instantly as @ziad.zpay", color = CyanAccent)
            }
        }
    }
}

private data class IntroSlide(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val accent: Color
)

@Composable
fun IntroSlidesScreen(
    onCreateAccount: () -> Unit,
    onSignIn: () -> Unit
) {
    val slides = remember {
        listOf(
            IntroSlide(
                title = "Multi-Currency Wallet",
                description = "Track simulated EGP, USD, and EUR balances with instant demo conversion rates and detailed receipts.",
                icon = Icons.Rounded.AccountBalanceWallet,
                accent = ElectricViolet
            ),
            IntroSlide(
                title = "zPay Tap Motion Pay",
                description = "Use your phone's gyroscope and accelerometer to simulate contactless payments with haptic confirmation.",
                icon = Icons.Rounded.Contactless,
                accent = CyanAccent
            ),
            IntroSlide(
                title = "Virtual Debit Cards",
                description = "Switch between designer virtual demo cards, reveal credentials securely, and freeze or unfreeze in one tap.",
                icon = Icons.Rounded.CreditCard,
                accent = SuccessGreen
            ),
            IntroSlide(
                title = "Live Spending Analytics",
                description = "Watch your weekly trends, category breakdowns, and monthly budget update live with every simulated payment.",
                icon = Icons.Rounded.Insights,
                accent = ElectricViolet
            )
        )
    }

    val pagerState = rememberPagerState(pageCount = { slides.size })
    val scope = rememberCoroutineScope()
    val zColors = LocalZPayColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ZPayLogo(size = 36.dp)
            TextButton(onClick = onSignIn) {
                Text("Skip", color = zColors.mutedText)
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f)
        ) { page ->
            val slide = slides[page]
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(136.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(slide.accent.copy(alpha = 0.28f), Color.Transparent)
                            )
                        )
                        .border(1.5.dp, slide.accent.copy(alpha = 0.5f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(slide.icon, contentDescription = null, tint = slide.accent, modifier = Modifier.size(60.dp))
                }
                Spacer(Modifier.height(32.dp))
                Text(
                    text = slide.title,
                    style = MaterialTheme.typography.headlineLarge,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = slide.description,
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    color = zColors.mutedText,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(slides.size) { idx ->
                    val active = pagerState.currentPage == idx
                    Box(
                        modifier = Modifier
                            .height(8.dp)
                            .width(if (active) 28.dp else 8.dp)
                            .clip(CircleShape)
                            .background(if (active) CyanAccent else zColors.glassBorder)
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
            if (pagerState.currentPage < slides.lastIndex) {
                GradientButton(
                    text = "Next",
                    onClick = { scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) } },
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                GradientButton(
                    text = "Create Demo Account",
                    onClick = onCreateAccount,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                TextButton(onClick = onSignIn) {
                    Text("Already have a demo account? Sign In", color = CyanAccent)
                }
            }
        }
    }
}

@Composable
fun SignInScreen(
    rememberedEmail: String,
    onBack: () -> Unit,
    onSignInSuccess: () -> Unit,
    onGoToCreateAccount: () -> Unit
) {
    var email by remember { mutableStateOf(rememberedEmail) }
    var password by remember { mutableStateOf("DemoPass123!") }
    var passwordVisible by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val zColors = LocalZPayColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
    ) {
        ZPayTopBar(title = "Sign In", onBack = onBack)

        Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            DemoBadge("LOCAL MOCK AUTHENTICATION")
            Text(
                text = "Welcome back",
                style = MaterialTheme.typography.displayMedium
            )
            Text(
                text = "Sign in to your remembered local zPay demo wallet. Never enter real banking passwords.",
                style = MaterialTheme.typography.bodyMedium,
                color = zColors.mutedText
            )

            OutlinedTextField(
                value = email,
                onValueChange = { email = it; errorMessage = null },
                label = { Text("Demo Email or @username") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyanAccent,
                    unfocusedBorderColor = zColors.glassBorder
                )
            )

            OutlinedTextField(
                value = password,
                onValueChange = { password = it; errorMessage = null },
                label = { Text("Demo Password") },
                singleLine = true,
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = "Toggle password visibility"
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyanAccent,
                    unfocusedBorderColor = zColors.glassBorder
                )
            )

            if (errorMessage != null) {
                Text(errorMessage!!, color = ErrorRed, style = MaterialTheme.typography.bodyMedium)
            }

            GradientButton(
                text = "Sign In",
                onClick = {
                    when {
                        email.isBlank() || (!email.contains("@")) ->
                            errorMessage = "Enter a valid demo email or @username."
                        password.length < 6 ->
                            errorMessage = "Demo password must be at least 6 characters."
                        else -> onSignInSuccess()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("New to zPay?", color = zColors.mutedText, style = MaterialTheme.typography.bodyMedium)
                TextButton(onClick = onGoToCreateAccount) {
                    Text("Create Account", color = CyanAccent)
                }
            }
        }
    }
}

@Composable
fun CreateAccountScreen(
    onBack: () -> Unit,
    onAccountCreated: (fullName: String, username: String, email: String, phone: String) -> Unit
) {
    var fullName by remember { mutableStateOf("Ziad Hassan") }
    var username by remember { mutableStateOf("@ziad.zpay") }
    var email by remember { mutableStateOf("ziad.demo@zpay.app") }
    var phone by remember { mutableStateOf("+20 100 555 0192") }
    var password by remember { mutableStateOf("DemoPass123!") }
    var passwordVisible by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val zColors = LocalZPayColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
    ) {
        ZPayTopBar(title = "Create Account", onBack = onBack)

        Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            DemoBadge("FICTIONAL DEMO PROFILE")
            Text("Set up your zPay ID", style = MaterialTheme.typography.headlineLarge)

            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it; errorMessage = null },
                label = { Text("Full Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            )
            OutlinedTextField(
                value = username,
                onValueChange = { username = it; errorMessage = null },
                label = { Text("zPay Username") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            )
            OutlinedTextField(
                value = email,
                onValueChange = { email = it; errorMessage = null },
                label = { Text("Email Address") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            )
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it; errorMessage = null },
                label = { Text("Phone Number (Demo)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            )
            OutlinedTextField(
                value = password,
                onValueChange = { password = it; errorMessage = null },
                label = { Text("Password (min 6 chars)") },
                singleLine = true,
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = "Toggle password"
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            )

            if (errorMessage != null) {
                Text(errorMessage!!, color = ErrorRed, style = MaterialTheme.typography.bodyMedium)
            }

            Spacer(Modifier.height(6.dp))
            GradientButton(
                text = "Create Demo Account",
                onClick = {
                    when {
                        fullName.trim().length < 2 -> errorMessage = "Enter your full name."
                        username.trim().length < 3 -> errorMessage = "Choose a username (3+ characters)."
                        !email.contains("@") -> errorMessage = "Enter a valid demo email address."
                        password.length < 6 -> errorMessage = "Password must be at least 6 characters."
                        else -> onAccountCreated(fullName.trim(), username.trim(), email.trim(), phone.trim())
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun AccountConfirmationScreen(
    fullName: String,
    username: String,
    onContinueToPin: () -> Unit
) {
    val zColors = LocalZPayColors.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(Modifier.height(16.dp))
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(SuccessGreen.copy(alpha = 0.16f))
                    .border(2.dp, SuccessGreen, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.CheckCircle, null, tint = SuccessGreen, modifier = Modifier.size(54.dp))
            }
            Spacer(Modifier.height(24.dp))
            Text("Account Ready!", style = MaterialTheme.typography.displayMedium)
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Welcome, $fullName ($username).\nYour local demo wallet is initialized with E£24,850.75 in simulated funds.",
                style = MaterialTheme.typography.bodyLarge,
                color = zColors.mutedText,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(16.dp))
            DemoBadge("SIMULATED WALLET READY", SuccessGreen)
        }

        GradientButton(
            text = "Set Up 4-Digit Demo PIN",
            onClick = onContinueToPin,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun PinSetupScreen(
    onBack: () -> Unit,
    onPinConfirmed: (String) -> Unit
) {
    var firstPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var isConfirmStep by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }
    val zColors = LocalZPayColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        ZPayTopBar(title = "Demo PIN Setup", onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (!isConfirmStep) "Create a 4-digit PIN" else "Confirm your PIN",
                    style = MaterialTheme.typography.headlineLarge
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = if (!isConfirmStep) {
                        "Used to confirm simulated transfers inside zPay."
                    } else {
                        "Re-enter the same 4 digits to confirm."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = zColors.mutedText,
                    textAlign = TextAlign.Center
                )
                if (errorText != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(errorText!!, color = ErrorRed, style = MaterialTheme.typography.bodyMedium)
                }
            }

            PinPad(
                pinLength = if (!isConfirmStep) firstPin.length else confirmPin.length,
                onDigit = { digit ->
                    errorText = null
                    if (!isConfirmStep) {
                        if (firstPin.length < 4) {
                            firstPin += digit
                            if (firstPin.length == 4) {
                                isConfirmStep = true
                            }
                        }
                    } else {
                        if (confirmPin.length < 4) {
                            confirmPin += digit
                            if (confirmPin.length == 4) {
                                if (confirmPin == firstPin) {
                                    onPinConfirmed(firstPin)
                                } else {
                                    errorText = "PINs did not match. Try again."
                                    confirmPin = ""
                                }
                            }
                        }
                    }
                },
                onBackspace = {
                    if (!isConfirmStep && firstPin.isNotEmpty()) {
                        firstPin = firstPin.dropLast(1)
                    } else if (isConfirmStep && confirmPin.isNotEmpty()) {
                        confirmPin = confirmPin.dropLast(1)
                    }
                }
            )

            TextButton(onClick = { onPinConfirmed("1234") }) {
                Text("Use default demo PIN (1234)", color = CyanAccent)
            }
        }
    }
}

@Composable
fun BiometricSimulationScreen(
    onComplete: (biometricEnabled: Boolean) -> Unit
) {
    var scanning by remember { mutableStateOf(false) }
    var verified by remember { mutableStateOf(false) }
    val zColors = LocalZPayColors.current

    val infinite = rememberInfiniteTransition(label = "bio")
    val scale by infinite.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "bioScale"
    )

    LaunchedEffect(scanning) {
        if (scanning) {
            delay(1100)
            verified = true
            delay(700)
            onComplete(true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        DemoBadge("BIOMETRIC SIMULATION")

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(144.dp)
                    .scale(if (scanning && !verified) scale else 1f)
                    .clip(CircleShape)
                    .background(
                        when {
                            verified -> SuccessGreen.copy(alpha = 0.2f)
                            scanning -> CyanAccent.copy(alpha = 0.2f)
                            else -> ElectricViolet.copy(alpha = 0.16f)
                        }
                    )
                    .border(
                        2.dp,
                        when {
                            verified -> SuccessGreen
                            scanning -> CyanAccent
                            else -> ElectricViolet
                        },
                        CircleShape
                    )
                    .clickable(enabled = !scanning) { scanning = true },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (verified) Icons.Rounded.CheckCircle else Icons.Rounded.Fingerprint,
                    contentDescription = "Simulated Biometric",
                    tint = if (verified) SuccessGreen else CyanAccent,
                    modifier = Modifier.size(68.dp)
                )
            }
            Spacer(Modifier.height(28.dp))
            Text(
                text = when {
                    verified -> "Biometrics Verified"
                    scanning -> "Scanning..."
                    else -> "Enable Biometric Unlock"
                },
                style = MaterialTheme.typography.headlineLarge
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Tap the sensor icon above to run a local biometric authentication simulation.",
                style = MaterialTheme.typography.bodyLarge,
                color = zColors.mutedText,
                textAlign = TextAlign.Center
            )
            AnimatedVisibility(visible = verified, enter = fadeIn()) {
                Text(
                    text = "Entering zPay Wallet...",
                    color = SuccessGreen,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            GradientButton(
                text = if (scanning) "Verifying..." else "Simulate Biometric Scan",
                onClick = { scanning = true },
                enabled = !scanning,
                modifier = Modifier.fillMaxWidth()
            )
            TextButton(
                onClick = { onComplete(false) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Skip for Now", color = zColors.mutedText)
            }
        }
    }
}
