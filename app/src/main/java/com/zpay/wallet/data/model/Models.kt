package com.zpay.wallet.data.model

enum class Currency(val code: String, val symbol: String, val label: String) {
    EGP("EGP", "E£", "Egyptian Pound"),
    USD("USD", "$", "US Dollar"),
    EUR("EUR", "€", "Euro")
}

enum class TransactionType(val label: String) {
    INCOMING("Incoming"),
    OUTGOING("Outgoing"),
    TAP_PAYMENT("zPay Tap"),
    TOP_UP("Top Up"),
    BILL_PAYMENT("Bill Payment"),
    RECHARGE("Mobile Recharge")
}

enum class TransactionStatus(val label: String) {
    COMPLETED("Completed"),
    PENDING("Pending"),
    FAILED("Failed")
}

enum class TransactionCategory(val label: String) {
    TRANSFER("Transfers"),
    FOOD("Dining & Coffee"),
    SHOPPING("Shopping"),
    TRANSPORT("Transport"),
    BILLS("Bills & Utilities"),
    ENTERTAINMENT("Entertainment"),
    TOP_UP("Wallet Top Up"),
    RECHARGE("Mobile Recharge")
}

enum class CardDesign(val title: String, val subtitle: String) {
    OBSIDIAN_VIOLET("Obsidian Matte", "Signature Virtual Debit"),
    CYBER_CYAN("Brushed Titanium", "Contactless Tap Edition"),
    MIDNIGHT_GOLD("Deep Alpine", "Executive Demo Card")
}

enum class TapSensitivity(
    val label: String,
    val shortLabel: String,
    val accelThreshold: Float,
    val gyroThreshold: Float,
    val pitchDeltaDeg: Float,
    val combinedThreshold: Float
) {
    LOW("Low (Firm Tap)", "Low", 5.6f, 2.2f, 16f, 6.8f),
    MEDIUM("Balanced", "Balanced", 4.0f, 1.55f, 12f, 5.0f),
    HIGH("High (Light Tap)", "High", 2.8f, 1.05f, 8.5f, 3.6f)
}

enum class TapSmoothing(
    val label: String,
    val shortLabel: String,
    val filterAlpha: Float
) {
    RESPONSIVE("Responsive", "Fast", 0.52f),
    BALANCED("Balanced", "Balanced", 0.34f),
    STEADY("Steady (Low Jitter)", "Steady", 0.20f)
}

enum class ThemeMode(val label: String) {
    DARK("Dark"),
    LIGHT("Light"),
    SYSTEM("System")
}

enum class AppLanguage(val label: String, val code: String) {
    ENGLISH("English", "en"),
    ARABIC("العربية (Demo)", "ar")
}

enum class NotificationType(val label: String) {
    PAYMENT_SUCCESS("Payment Sent"),
    PAYMENT_FAILED("Payment Failed"),
    INCOMING_TRANSFER("Money Received"),
    PAYMENT_REQUEST("Payment Request"),
    ACCOUNT_ACTIVITY("Account Security")
}

data class Merchant(
    val id: String,
    val name: String,
    val category: TransactionCategory,
    val tagline: String,
    val location: String,
    val suggestedAmountEgp: Double
)

data class ContactUser(
    val id: String,
    val name: String,
    val username: String,
    val phone: String,
    val initials: String
)

data class UpcomingPayment(
    val id: String,
    val title: String,
    val merchantName: String,
    val amountEgp: Double,
    val dueLabel: String,
    val category: TransactionCategory
)

data class UserProfile(
    val fullName: String = "Ziad Hassan",
    val username: String = "@ziad.zpay",
    val email: String = "ziad.demo@zpay.app",
    val phone: String = "+20 100 555 0192",
    val memberSince: String = "Demo Member • 2026"
)

data class AppPreferences(
    val isOnboardingComplete: Boolean = false,
    val isLoggedIn: Boolean = false,
    val pinCode: String = "1234",
    val biometricEnabled: Boolean = true,
    val balanceHidden: Boolean = false,
    val balanceEgp: Double = 24850.75,
    val pendingBalanceEgp: Double = 1250.00,
    val selectedCurrency: Currency = Currency.EGP,
    val themeMode: ThemeMode = ThemeMode.DARK,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val tapSensitivity: TapSensitivity = TapSensitivity.MEDIUM,
    val tapSmoothing: TapSmoothing = TapSmoothing.BALANCED,
    val invertTapAxis: Boolean = false,
    val hapticFeedbackEnabled: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val reducedTransparency: Boolean = false,
    val reducedMotion: Boolean = false,
    val monthlyBudgetEgp: Double = 15000.0,
    val profile: UserProfile = UserProfile()
)

object DemoCatalog {
    val merchants = listOf(
        Merchant(
            id = "m_nova_coffee",
            name = "Nova Roasters Café",
            category = TransactionCategory.FOOD,
            tagline = "Specialty Coffee & Bakery",
            location = "Zamalek, Cairo",
            suggestedAmountEgp = 145.0
        ),
        Merchant(
            id = "m_metro_mart",
            name = "Pulse Fresh Market",
            category = TransactionCategory.SHOPPING,
            tagline = "Express Groceries",
            location = "Maadi, Cairo",
            suggestedAmountEgp = 420.0
        ),
        Merchant(
            id = "m_cairo_ride",
            name = "AeroRide Mobility",
            category = TransactionCategory.TRANSPORT,
            tagline = "City Ride & Transit",
            location = "New Cairo",
            suggestedAmountEgp = 115.0
        ),
        Merchant(
            id = "m_zen_cinema",
            name = "Lumen IMAX Cinema",
            category = TransactionCategory.ENTERTAINMENT,
            tagline = "Movies & Lounges",
            location = "Sheikh Zayed",
            suggestedAmountEgp = 290.0
        ),
        Merchant(
            id = "m_vertex_tech",
            name = "Vertex Electronics",
            category = TransactionCategory.SHOPPING,
            tagline = "Gadgets & Accessories",
            location = "Heliopolis, Cairo",
            suggestedAmountEgp = 1250.0
        ),
        Merchant(
            id = "m_nile_bistro",
            name = "Nile Horizon Bistro",
            category = TransactionCategory.FOOD,
            tagline = "Contemporary Dining",
            location = "Garden City, Cairo",
            suggestedAmountEgp = 680.0
        )
    )

    val contacts = listOf(
        ContactUser("c1", "Nour El-Din", "@nour.zpay", "+20 101 234 5678", "NE"),
        ContactUser("c2", "Salma Mansour", "@salma.m", "+20 112 987 6543", "SM"),
        ContactUser("c3", "Omar Tarek", "@omar.t", "+20 120 456 7890", "OT"),
        ContactUser("c4", "Youssef Karim", "@youssef.k", "+20 155 321 9087", "YK"),
        ContactUser("c5", "Maya Farid", "@maya.f", "+20 109 876 1122", "MF")
    )

    val upcomingPayments = listOf(
        UpcomingPayment("u1", "Home Fiber Internet", "NileNet Fiber", 540.0, "Due in 3 days", TransactionCategory.BILLS),
        UpcomingPayment("u2", "Electricity Bill", "Cairo Grid Demo", 780.0, "Due in 6 days", TransactionCategory.BILLS),
        UpcomingPayment("u3", "Cloud Stream Plus", "Lumen Media", 199.0, "Due in 9 days", TransactionCategory.ENTERTAINMENT)
    )
}
