package com.zpay.wallet.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Contactless
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zpay.wallet.ui.components.PinPad
import com.zpay.wallet.ui.components.StatusPill
import com.zpay.wallet.ui.components.ZPayLogo
import com.zpay.wallet.ui.components.ZPayPrimaryButton
import com.zpay.wallet.ui.components.ZPaySecondaryButton
import com.zpay.wallet.ui.components.ZPayTextField
import com.zpay.wallet.ui.components.ZPayTopBar
import com.zpay.wallet.ui.theme.LiquidGlassSurface
import com.zpay.wallet.ui.theme.LiquidGlassVariant
import com.zpay.wallet.ui.theme.LocalZPayTokens
import com.zpay.wallet.ui.theme.ZPayAmbientCanvas
import com.zpay.wallet.ui.theme.ZPayRadius
import com.zpay.wallet.ui.theme.ZPaySpacing
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(
    isReady: Boolean,
    isLoggedIn: Boolean,
    onNavigateToWelcome: () -> Unit,
    onNavigateToMain: () -> Unit
) {
    val tokens = LocalZPayTokens.current

    LaunchedEffect(isReady, isLoggedIn) {
        if (isReady) {
            delay(if (tokens.reducedMotion) 350 else 950)
            if (isLoggedIn) onNavigateToMain() else onNavigateToWelcome()
        }
    }

    ZPayAmbientCanvas(glowCenterYFraction = 0.42f, glowIntensity = 1.1f) {
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LiquidGlassSurface(
                modifier = Modifier.size(104.dp),
                variant = LiquidGlassVariant.REGULAR,
                cornerRadius = 30.dp
            ) {
                ZPayLogo(size = 76.dp, modifier = Modifier.align(Alignment.Center))
            }
            Spacer(Modifier.height(22.dp))
            Text(
                text = "zPay",
                style = MaterialTheme.typography.displayMedium,
                color = tokens.textPrimary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Money, simplified.",
                style = MaterialTheme.typography.bodyMedium,
                color = tokens.textSecondary
            )
        }
    }
}

@Composable
fun WelcomeScreen(
    onGetStarted: () -> Unit,
    onSignIn: () -> Unit,
    onQuickDemoLogin: () -> Unit
) {
    val tokens = LocalZPayTokens.current

    ZPayAmbientCanvas(glowCenterYFraction = 0.14f, glowIntensity = 1.15f) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = ZPaySpacing.xl, vertical = ZPaySpacing.lg),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ZPayLogo(size = 38.dp)
                    Spacer(Modifier.width(10.dp))
                    Text("zPay", style = MaterialTheme.typography.titleLarge, color = tokens.textPrimary)
                }
                StatusPill("Local Sandbox", tokens.accentInteractive)
            }

            Column(verticalArrangement = Arrangement.spacedBy(ZPaySpacing.lg)) {
                // Architectural Hero Visual
                LiquidGlassSurface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(148.dp),
                    variant = LiquidGlassVariant.REGULAR,
                    cornerRadius = ZPayRadius.xl,
                    contentPadding = PaddingValues(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Simulated Balance", style = MaterialTheme.typography.labelMedium, color = tokens.textSecondary)
                            Text(
                                "E£24,850.75",
                                style = MaterialTheme.typography.displayMedium.copy(fontSize = 28.sp),
                                color = tokens.textPrimary
                            )
                            Text("EGP • USD • EUR", style = MaterialTheme.typography.labelSmall, color = tokens.accentInteractive)
                        }
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(tokens.accentInteractive.copy(alpha = 0.16f))
                                .border(1.dp, tokens.accentInteractive.copy(alpha = 0.35f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.Contactless,
                                contentDescription = null,
                                tint = tokens.accentInteractive,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Calm, precise\nmobile finance.",
                        style = MaterialTheme.typography.displayLarge.copy(fontSize = 38.sp, lineHeight = 44.sp),
                        color = tokens.textPrimary
                    )
                    Text(
                        text = "Multi-currency demo wallet, metallic virtual cards, instant local transfers, and calibrated motion-powered zPay Tap — entirely offline with zero real banking credentials.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = tokens.textSecondary
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ZPayPrimaryButton(
                    text = "Get Started",
                    onClick = onGetStarted,
                    useAccentTint = true,
                    modifier = Modifier.fillMaxWidth()
                )
                ZPaySecondaryButton(
                    text = "Sign In",
                    onClick = onSignIn,
                    modifier = Modifier.fillMaxWidth()
                )
                TextButton(
                    onClick = onQuickDemoLogin,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Continue immediately as @ziad.zpay", color = tokens.accentInteractive, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

private data class IntroSlide(
    val title: String,
    val description: String,
    val artworkIndex: Int
)

@Composable
fun IntroSlidesScreen(
    onCreateAccount: () -> Unit,
    onSignIn: () -> Unit
) {
    val slides = remember {
        listOf(
            IntroSlide(
                title = "Multi-Currency Vault",
                description = "View simulated EGP, USD, and EUR balances with transparent demo exchange rates and itemized receipts.",
                artworkIndex = 0
            ),
            IntroSlide(
                title = "Calibrated zPay Tap",
                description = "Fuses your gyroscope and accelerometer with real-time zero-bias calibration for tactile contactless simulations.",
                artworkIndex = 1
            ),
            IntroSlide(
                title = "Metallic Virtual Cards",
                description = "Swipe across Carbon Noir, Glacier Titanium, and Warm Champagne demo cards with instant freeze controls.",
                artworkIndex = 2
            ),
            IntroSlide(
                title = "Live Spending Clarity",
                description = "Interactive 7-day trend curves, category breakdown rings, and budget tracking update on every transaction.",
                artworkIndex = 3
            )
        )
    }

    val pagerState = rememberPagerState(pageCount = { slides.size })
    val scope = rememberCoroutineScope()
    val tokens = LocalZPayTokens.current

    ZPayAmbientCanvas(glowCenterYFraction = 0.25f) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = ZPaySpacing.xl, vertical = ZPaySpacing.lg),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ZPayLogo(size = 34.dp)
                TextButton(onClick = onSignIn) {
                    Text("Skip", color = tokens.textSecondary)
                }
            }

            HorizontalPager(state = pagerState, modifier = Modifier.weight(1f)) { page ->
                val slide = slides[page]
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    IntroSlideArtwork(
                        index = slide.artworkIndex,
                        accent = tokens.accentInteractive,
                        success = tokens.success,
                        surface = tokens.surfaceElevated,
                        border = tokens.borderSubtle
                    )
                    Spacer(Modifier.height(34.dp))
                    Text(
                        text = slide.title,
                        style = MaterialTheme.typography.headlineLarge,
                        textAlign = TextAlign.Center,
                        color = tokens.textPrimary
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = slide.description,
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                        color = tokens.textSecondary,
                        modifier = Modifier.padding(horizontal = 6.dp)
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(slides.size) { idx ->
                        val active = pagerState.currentPage == idx
                        Box(
                            modifier = Modifier
                                .height(6.dp)
                                .width(if (active) 28.dp else 6.dp)
                                .clip(CircleShape)
                                .background(if (active) tokens.accentInteractive else tokens.borderSubtle)
                        )
                    }
                }
                Spacer(Modifier.height(26.dp))
                if (pagerState.currentPage < slides.lastIndex) {
                    ZPayPrimaryButton(
                        text = "Continue",
                        useAccentTint = true,
                        onClick = { scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) } },
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    ZPayPrimaryButton(
                        text = "Create Demo Account",
                        useAccentTint = true,
                        onClick = onCreateAccount,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(6.dp))
                    TextButton(onClick = onSignIn) {
                        Text("Already have an account? Sign In", color = tokens.accentInteractive)
                    }
                }
            }
        }
    }
}

@Composable
private fun IntroSlideArtwork(
    index: Int,
    accent: Color,
    success: Color,
    surface: Color,
    border: Color
) {
    LiquidGlassSurface(
        modifier = Modifier.size(196.dp),
        variant = LiquidGlassVariant.REGULAR,
        cornerRadius = 48.dp
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(28.dp)) {
            val w = size.width
            val h = size.height
            when (index) {
                0 -> {
                    // Multi-currency concentric vault rings
                    drawCircle(color = accent.copy(alpha = 0.14f), radius = w * 0.48f)
                    drawCircle(color = accent.copy(alpha = 0.55f), radius = w * 0.34f, style = Stroke(2.dp.toPx()))
                    drawCircle(color = success.copy(alpha = 0.7f), radius = w * 0.16f)
                    drawLine(accent, Offset(w * 0.18f, h * 0.82f), Offset(w * 0.82f, h * 0.82f), 2.dp.toPx(), StrokeCap.Round)
                }
                1 -> {
                    // Optical gyro waves
                    drawCircle(color = accent.copy(alpha = 0.22f), radius = w * 0.46f, style = Stroke(1.5.dp.toPx()))
                    drawCircle(color = accent.copy(alpha = 0.42f), radius = w * 0.32f, style = Stroke(2.dp.toPx()))
                    drawCircle(color = accent.copy(alpha = 0.82f), radius = w * 0.16f)
                    drawLine(Color.White.copy(alpha = 0.5f), Offset(w * 0.5f, h * 0.12f), Offset(w * 0.5f, h * 0.24f), 2.dp.toPx(), StrokeCap.Round)
                    drawLine(Color.White.copy(alpha = 0.5f), Offset(w * 0.5f, h * 0.76f), Offset(w * 0.5f, h * 0.88f), 2.dp.toPx(), StrokeCap.Round)
                }
                2 -> {
                    // Stacked virtual cards silhouette
                    drawRoundRect(
                        color = border.copy(alpha = 0.7f),
                        topLeft = Offset(w * 0.14f, h * 0.18f),
                        size = Size(w * 0.72f, h * 0.44f),
                        cornerRadius = CornerRadius(12.dp.toPx())
                    )
                    drawRoundRect(
                        brush = Brush.linearGradient(listOf(surface, accent.copy(alpha = 0.45f))),
                        topLeft = Offset(w * 0.08f, h * 0.34f),
                        size = Size(w * 0.84f, h * 0.48f),
                        cornerRadius = CornerRadius(14.dp.toPx())
                    )
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.45f),
                        topLeft = Offset(w * 0.18f, h * 0.48f),
                        size = Size(w * 0.18f, h * 0.12f),
                        cornerRadius = CornerRadius(4.dp.toPx())
                    )
                }
                else -> {
                    // Smooth analytics curve
                    val path = Path().apply {
                        moveTo(w * 0.08f, h * 0.76f)
                        cubicTo(w * 0.30f, h * 0.72f, w * 0.36f, h * 0.32f, w * 0.56f, h * 0.42f)
                        cubicTo(w * 0.72f, h * 0.50f, w * 0.78f, h * 0.18f, w * 0.92f, h * 0.22f)
                    }
                    drawPath(path, color = accent, style = Stroke(3.5.dp.toPx(), cap = StrokeCap.Round))
                    drawCircle(success, radius = 6.dp.toPx(), center = Offset(w * 0.92f, h * 0.22f))
                    drawCircle(accent.copy(alpha = 0.25f), radius = 13.dp.toPx(), center = Offset(w * 0.92f, h * 0.22f))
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
    val tokens = LocalZPayTokens.current

    ZPayAmbientCanvas(glowCenterYFraction = 0.05f) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
        ) {
            ZPayTopBar(title = "Sign In", onBack = onBack)

            Column(
                modifier = Modifier.padding(horizontal = ZPaySpacing.xl, vertical = ZPaySpacing.md),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Welcome back", style = MaterialTheme.typography.displayMedium, color = tokens.textPrimary)
                    Text(
                        text = "Sign in to your local demo wallet. Never enter real banking credentials.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = tokens.textSecondary
                    )
                }

                ZPayTextField(
                    value = email,
                    onValueChange = { email = it; errorMessage = null },
                    label = "Demo Email or @username",
                    placeholder = "ziad.demo@zpay.app",
                    leadingIcon = Icons.Rounded.MailOutline
                )

                ZPayTextField(
                    value = password,
                    onValueChange = { password = it; errorMessage = null },
                    label = "Demo Password",
                    placeholder = "Enter demo password",
                    leadingIcon = Icons.Rounded.Lock,
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingContent = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }, modifier = Modifier.size(36.dp)) {
                            Icon(
                                if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = "Toggle password visibility",
                                tint = tokens.textSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                )

                if (errorMessage != null) {
                    Text(errorMessage!!, color = tokens.error, style = MaterialTheme.typography.bodySmall)
                }

                Spacer(Modifier.height(4.dp))

                ZPayPrimaryButton(
                    text = "Sign In",
                    useAccentTint = true,
                    onClick = {
                        when {
                            email.isBlank() || !email.contains("@") -> errorMessage = "Enter a valid demo email or @username."
                            password.length < 6 -> errorMessage = "Demo password must be at least 6 characters."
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
                    Text("New to zPay?", color = tokens.textSecondary, style = MaterialTheme.typography.bodyMedium)
                    TextButton(onClick = onGoToCreateAccount) {
                        Text("Create Account", color = tokens.accentInteractive, fontWeight = FontWeight.SemiBold)
                    }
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
    val tokens = LocalZPayTokens.current

    ZPayAmbientCanvas(glowCenterYFraction = 0.05f) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
        ) {
            ZPayTopBar(title = "Create Account", onBack = onBack)

            Column(
                modifier = Modifier.padding(horizontal = ZPaySpacing.xl, vertical = ZPaySpacing.md),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("Create your demo ID", style = MaterialTheme.typography.headlineLarge, color = tokens.textPrimary)

                ZPayTextField(
                    value = fullName,
                    onValueChange = { fullName = it; errorMessage = null },
                    label = "Full Name",
                    leadingIcon = Icons.Rounded.Person
                )
                ZPayTextField(
                    value = username,
                    onValueChange = { username = it; errorMessage = null },
                    label = "zPay Username"
                )
                ZPayTextField(
                    value = email,
                    onValueChange = { email = it; errorMessage = null },
                    label = "Email Address",
                    leadingIcon = Icons.Rounded.MailOutline,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                )
                ZPayTextField(
                    value = phone,
                    onValueChange = { phone = it; errorMessage = null },
                    label = "Phone Number (Demo)",
                    leadingIcon = Icons.Rounded.Phone,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                )
                ZPayTextField(
                    value = password,
                    onValueChange = { password = it; errorMessage = null },
                    label = "Password (min 6 chars)",
                    leadingIcon = Icons.Rounded.Lock,
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingContent = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }, modifier = Modifier.size(36.dp)) {
                            Icon(
                                if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = "Toggle password",
                                tint = tokens.textSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                )

                if (errorMessage != null) {
                    Text(errorMessage!!, color = tokens.error, style = MaterialTheme.typography.bodySmall)
                }

                Spacer(Modifier.height(6.dp))
                ZPayPrimaryButton(
                    text = "Create Demo Account",
                    useAccentTint = true,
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
}

@Composable
fun AccountConfirmationScreen(
    fullName: String,
    username: String,
    onContinueToPin: () -> Unit
) {
    val tokens = LocalZPayTokens.current
    ZPayAmbientCanvas(glowCenterYFraction = 0.35f) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(ZPaySpacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(Modifier.height(12.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                LiquidGlassSurface(
                    modifier = Modifier.size(96.dp),
                    variant = LiquidGlassVariant.TINTED,
                    tintColor = tokens.success,
                    cornerRadius = ZPayRadius.pill
                ) {
                    Icon(
                        Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = tokens.success,
                        modifier = Modifier.align(Alignment.Center).size(44.dp)
                    )
                }
                Spacer(Modifier.height(24.dp))
                Text("Account Ready", style = MaterialTheme.typography.displayMedium, color = tokens.textPrimary)
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Welcome, $fullName ($username).\nYour local demo wallet is funded with E£24,850.75 in simulated balance.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = tokens.textSecondary,
                    textAlign = TextAlign.Center
                )
            }
            ZPayPrimaryButton(
                text = "Set 4-Digit Demo PIN",
                useAccentTint = true,
                onClick = onContinueToPin,
                modifier = Modifier.fillMaxWidth()
            )
        }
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
    val tokens = LocalZPayTokens.current

    ZPayAmbientCanvas(glowCenterYFraction = 0.08f) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            ZPayTopBar(title = "Demo PIN", onBack = onBack)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = ZPaySpacing.xl, vertical = ZPaySpacing.md),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (!isConfirmStep) "Create a 4-digit PIN" else "Confirm your PIN",
                        style = MaterialTheme.typography.headlineLarge,
                        color = tokens.textPrimary
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (!isConfirmStep) "Used to authorize simulated transfers." else "Re-enter the same 4 digits.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = tokens.textSecondary,
                        textAlign = TextAlign.Center
                    )
                    if (errorText != null) {
                        Spacer(Modifier.height(8.dp))
                        Text(errorText!!, color = tokens.error, style = MaterialTheme.typography.bodySmall)
                    }
                }

                PinPad(
                    pinLength = if (!isConfirmStep) firstPin.length else confirmPin.length,
                    onDigit = { digit ->
                        errorText = null
                        if (!isConfirmStep) {
                            if (firstPin.length < 4) {
                                firstPin += digit
                                if (firstPin.length == 4) isConfirmStep = true
                            }
                        } else {
                            if (confirmPin.length < 4) {
                                confirmPin += digit
                                if (confirmPin.length == 4) {
                                    if (confirmPin == firstPin) onPinConfirmed(firstPin)
                                    else {
                                        errorText = "PINs did not match. Try again."
                                        confirmPin = ""
                                    }
                                }
                            }
                        }
                    },
                    onBackspace = {
                        if (!isConfirmStep && firstPin.isNotEmpty()) firstPin = firstPin.dropLast(1)
                        else if (isConfirmStep && confirmPin.isNotEmpty()) confirmPin = confirmPin.dropLast(1)
                    }
                )

                TextButton(onClick = { onPinConfirmed("1234") }) {
                    Text("Use default demo PIN (1234)", color = tokens.accentInteractive, fontWeight = FontWeight.Medium)
                }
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
    val tokens = LocalZPayTokens.current

    val infinite = rememberInfiniteTransition(label = "bioRing")
    val pulse by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing), RepeatMode.Restart),
        label = "bioPulse"
    )

    LaunchedEffect(scanning) {
        if (scanning) {
            delay(if (tokens.reducedMotion) 400 else 950)
            verified = true
            delay(500)
            onComplete(true)
        }
    }

    ZPayAmbientCanvas(glowCenterYFraction = 0.36f) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(ZPaySpacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            StatusPill("Biometric Simulation", tokens.accentInteractive)

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(modifier = Modifier.size(168.dp), contentAlignment = Alignment.Center) {
                    if (scanning && !verified && !tokens.reducedMotion) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val maxR = size.minDimension / 2f
                            val baseR = maxR * 0.54f
                            drawCircle(
                                color = tokens.accentInteractive.copy(alpha = (1f - pulse) * 0.45f),
                                radius = baseR + (maxR - baseR) * pulse,
                                style = Stroke(width = 2.dp.toPx())
                            )
                        }
                    }

                    LiquidGlassSurface(
                        modifier = Modifier.size(116.dp),
                        variant = if (verified) LiquidGlassVariant.TINTED else LiquidGlassVariant.REGULAR,
                        tintColor = if (verified) tokens.success else tokens.accentInteractive,
                        cornerRadius = ZPayRadius.pill,
                        onClick = if (!scanning) { { scanning = true } } else null
                    ) {
                        Icon(
                            imageVector = if (verified) Icons.Rounded.CheckCircle else Icons.Rounded.Fingerprint,
                            contentDescription = "Simulate Biometric Scan",
                            tint = if (verified) tokens.success else tokens.accentInteractive,
                            modifier = Modifier.align(Alignment.Center).size(52.dp)
                        )
                    }
                }
                Spacer(Modifier.height(22.dp))
                Text(
                    text = when {
                        verified -> "Biometrics Verified"
                        scanning -> "Scanning..."
                        else -> "Biometric Unlock"
                    },
                    style = MaterialTheme.typography.headlineLarge,
                    color = tokens.textPrimary
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Tap the optical sensor to run a local biometric authentication simulation.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = tokens.textSecondary,
                    textAlign = TextAlign.Center
                )
                AnimatedVisibility(visible = verified, enter = fadeIn()) {
                    Text(
                        text = "Opening zPay Wallet...",
                        color = tokens.success,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                ZPayPrimaryButton(
                    text = if (scanning) "Verifying..." else "Simulate Biometric Scan",
                    useAccentTint = true,
                    onClick = { scanning = true },
                    enabled = !scanning,
                    modifier = Modifier.fillMaxWidth()
                )
                TextButton(onClick = { onComplete(false) }, modifier = Modifier.fillMaxWidth()) {
                    Text("Skip for Now", color = tokens.textSecondary)
                }
            }
        }
    }
}
