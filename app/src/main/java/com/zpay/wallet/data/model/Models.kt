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
    OBSIDIAN_VIOLET("Obsidian Violet", "Signature Virtual Debit"),
    CYBER_CYAN("Cyber Cyan", "Contactless Tap Edition"),
    MIDNIGHT_GOLD("Midnight Prism", "Executive Demo Card")
}

enum class TapSensitivity(
    val label: String,
    val accelThreshold: Float,
    val gyroThreshold: Float,
    val combinedThreshold: Float
) {
    LOW("Low (Firm Tap)", 5.8f, 2.4f, 6.8f),
    MEDIUM("Medium (Balanced)", 4.2f, 1.7f, 5.0f),
    HIGH("High (Light Tap)", 2.9f, 1.1f, 3.6f)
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
    val suggestedAmountEgp: Double,
    val accentHex: Long
)

data class ContactUser(
    val id: String,
    val name: String,
    val username: String,
    val phone: String,
    val initials: String,
    val accentHex: Long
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
    val hapticFeedbackEnabled: Boolean = true,
    val notificationsEnabled: Boolean = true,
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
            suggestedAmountEgp = 145.0,
            accentHex = 0xFF7357FF
        ),
        Merchant(
            id = "m_metro_mart",
            name = "Pulse Fresh Market",
            category = TransactionCategory.SHOPPING,
            tagline = "Express Groceries",
            location = "Maadi, Cairo",
            suggestedAmountEgp = 420.0,
            accentHex = 0xFF35D5F5
        ),
        Merchant(
            id = "m_cairo_ride",
            name = "AeroRide Mobility",
            category = TransactionCategory.TRANSPORT,
            tagline = "City Ride & Transit",
            location = "New Cairo",
            suggestedAmountEgp = 115.0,
            accentHex = 0xFF30D69A
        ),
        Merchant(
            id = "m_zen_cinema",
            name = "Lumen IMAX Cinema",
            category = TransactionCategory.ENTERTAINMENT,
            tagline = "Movies & Lounges",
            location = "Sheikh Zayed",
            suggestedAmountEgp = 290.0,
            accentHex = 0xFFFFB648
        ),
        Merchant(
            id = "m_vertex_tech",
            name = "Vertex Electronics",
            category = TransactionCategory.SHOPPING,
            tagline = "Gadgets & Accessories",
            location = "Heliopolis, Cairo",
            suggestedAmountEgp = 1250.0,
            accentHex = 0xFFFF5D70
        ),
        Merchant(
            id = "m_nile_bistro",
            name = "Nile Horizon Bistro",
            category = TransactionCategory.FOOD,
            tagline = "Contemporary Dining",
            location = "Garden City, Cairo",
            suggestedAmountEgp = 680.0,
            accentHex = 0xFF8E75FF
        )
    )

    val contacts = listOf(
        ContactUser("c1", "Nour El-Din", "@nour.zpay", "+20 101 234 5678", "NE", 0xFF7357FF),
        ContactUser("c2", "Salma Mansour", "@salma.m", "+20 112 987 6543", "SM", 0xFF35D5F5),
        ContactUser("c3", "Omar Tarek", "@omar.t", "+20 120 456 7890", "OT", 0xFF30D69A),
        ContactUser("c4", "Youssef Karim", "@youssef.k", "+20 155 321 9087", "YK", 0xFFFFB648),
        ContactUser("c5", "Maya Farid", "@maya.f", "+20 109 876 1122", "MF", 0xFFFF5D70)
    )

    val upcomingPayments = listOf(
        UpcomingPayment("u1", "Home Fiber Internet", "NileNet Fiber", 540.0, "Due in 3 days", TransactionCategory.BILLS),
        UpcomingPayment("u2", "Electricity Bill", "Cairo Grid Demo", 780.0, "Due in 6 days", TransactionCategory.BILLS),
        UpcomingPayment("u3", "Cloud Stream Plus", "Lumen Media", 199.0, "Due in 9 days", TransactionCategory.ENTERTAINMENT)
    )
}
