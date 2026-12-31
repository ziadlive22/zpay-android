package com.zpay.wallet.data.repository

import com.zpay.wallet.data.local.NotificationEntity
import com.zpay.wallet.data.local.PaymentRequestEntity
import com.zpay.wallet.data.local.PreferencesManager
import com.zpay.wallet.data.local.TransactionEntity
import com.zpay.wallet.data.local.VirtualCardEntity
import com.zpay.wallet.data.local.ZPayDatabase
import com.zpay.wallet.data.model.AppLanguage
import com.zpay.wallet.data.model.AppPreferences
import com.zpay.wallet.data.model.CardDesign
import com.zpay.wallet.data.model.Currency
import com.zpay.wallet.data.model.NotificationType
import com.zpay.wallet.data.model.TapSensitivity
import com.zpay.wallet.data.model.ThemeMode
import com.zpay.wallet.data.model.TransactionCategory
import com.zpay.wallet.data.model.TransactionStatus
import com.zpay.wallet.data.model.TransactionType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

sealed class TransactionResult {
    data class Success(val transaction: TransactionEntity) : TransactionResult()
    data class Failure(val reason: String) : TransactionResult()
}

object TransactionValidator {
    fun validateOutgoingAmount(amountEgp: Double, availableBalanceEgp: Double): String? {
        if (amountEgp.isNaN() || amountEgp.isInfinite() || amountEgp <= 0.0) {
            return "Enter a valid amount greater than zero."
        }
        if (amountEgp > 100_000.0) {
            return "Demo transfer limit is 100,000 EGP per transaction."
        }
        if (amountEgp > availableBalanceEgp) {
            return "Insufficient wallet balance for this simulated payment."
        }
        return null
    }
}

class DuplicateGuard(private val windowMillis: Long = 8_000L) {
    private val processedKeys = ConcurrentHashMap<String, Long>()
    private val recentFingerprints = ConcurrentHashMap<String, Long>()

    @Synchronized
    fun tryAcquire(idempotencyKey: String, fingerprint: String, nowMillis: Long = System.currentTimeMillis()): Boolean {
        if (processedKeys.containsKey(idempotencyKey)) return false
        val lastSame = recentFingerprints[fingerprint]
        if (lastSame != null && (nowMillis - lastSame) < windowMillis) {
            return false
        }
        processedKeys[idempotencyKey] = nowMillis
        recentFingerprints[fingerprint] = nowMillis
        return true
    }
}

class ZPayRepository(
    private val database: ZPayDatabase,
    private val preferencesManager: PreferencesManager
) {
    private val duplicateGuard = DuplicateGuard()

    val preferences: Flow<AppPreferences> = preferencesManager.preferencesFlow
    val transactions: Flow<List<TransactionEntity>> = database.transactionDao().observeAll()
    val cards: Flow<List<VirtualCardEntity>> = database.virtualCardDao().observeAll()
    val paymentRequests: Flow<List<PaymentRequestEntity>> = database.paymentRequestDao().observeAll()
    val notifications: Flow<List<NotificationEntity>> = database.notificationDao().observeAll()

    suspend fun ensureSeedData() {
        val now = System.currentTimeMillis()
        val hour = 3_600_000L
        val day = 24 * hour

        if (database.virtualCardDao().count() == 0) {
            val prefs = preferences.first()
            database.virtualCardDao().insertAll(
                listOf(
                    VirtualCardEntity(
                        id = "card_obsidian",
                        label = "zPay Obsidian",
                        holderName = prefs.profile.fullName.uppercase(),
                        demoNumber = "4000 0091 2048 4821",
                        lastFour = "4821",
                        expiryDate = "09/29",
                        demoCvv = "000",
                        design = CardDesign.OBSIDIAN_VIOLET.name,
                        isFrozen = false,
                        isSelected = true,
                        monthlyLimitEgp = 25000.0
                    ),
                    VirtualCardEntity(
                        id = "card_cyan",
                        label = "zPay Cyber Tap",
                        holderName = prefs.profile.fullName.uppercase(),
                        demoNumber = "4000 0074 8810 9034",
                        lastFour = "9034",
                        expiryDate = "11/28",
                        demoCvv = "000",
                        design = CardDesign.CYBER_CYAN.name,
                        isFrozen = false,
                        isSelected = false,
                        monthlyLimitEgp = 12000.0
                    ),
                    VirtualCardEntity(
                        id = "card_gold",
                        label = "zPay Prism Demo",
                        holderName = prefs.profile.fullName.uppercase(),
                        demoNumber = "4000 0052 3319 7712",
                        lastFour = "7712",
                        expiryDate = "04/30",
                        demoCvv = "000",
                        design = CardDesign.MIDNIGHT_GOLD.name,
                        isFrozen = true,
                        isSelected = false,
                        monthlyLimitEgp = 40000.0
                    )
                )
            )
        }

        if (database.transactionDao().count() == 0) {
            database.transactionDao().insertAll(
                listOf(
                    TransactionEntity(
                        id = "tx_seed_1",
                        title = "Nova Roasters Café",
                        counterparty = "Nova Roasters • Zamalek",
                        amountEgp = 165.0,
                        type = TransactionType.TAP_PAYMENT.name,
                        status = TransactionStatus.COMPLETED.name,
                        category = TransactionCategory.FOOD.name,
                        timestampMillis = now - 2 * hour,
                        note = "Simulated zPay Tap contactless payment",
                        referenceCode = "ZP-TAP-849201",
                        cardId = "card_obsidian",
                        isSimulatedTap = true
                    ),
                    TransactionEntity(
                        id = "tx_seed_2",
                        title = "Transfer from Nour El-Din",
                        counterparty = "@nour.zpay",
                        amountEgp = 3500.0,
                        type = TransactionType.INCOMING.name,
                        status = TransactionStatus.COMPLETED.name,
                        category = TransactionCategory.TRANSFER.name,
                        timestampMillis = now - 9 * hour,
                        note = "Design sprint split",
                        referenceCode = "ZP-IN-772190"
                    ),
                    TransactionEntity(
                        id = "tx_seed_3",
                        title = "Pulse Fresh Market",
                        counterparty = "Pulse Fresh • Maadi",
                        amountEgp = 640.50,
                        type = TransactionType.TAP_PAYMENT.name,
                        status = TransactionStatus.COMPLETED.name,
                        category = TransactionCategory.SHOPPING.name,
                        timestampMillis = now - 1 * day,
                        note = "Weekly groceries (Simulated Tap)",
                        referenceCode = "ZP-TAP-619344",
                        cardId = "card_obsidian",
                        isSimulatedTap = true
                    ),
                    TransactionEntity(
                        id = "tx_seed_4",
                        title = "AeroRide Mobility",
                        counterparty = "AeroRide Cairo",
                        amountEgp = 138.0,
                        type = TransactionType.OUTGOING.name,
                        status = TransactionStatus.COMPLETED.name,
                        category = TransactionCategory.TRANSPORT.name,
                        timestampMillis = now - 2 * day,
                        note = "Airport drop-off",
                        referenceCode = "ZP-OUT-553012",
                        cardId = "card_cyan"
                    ),
                    TransactionEntity(
                        id = "tx_seed_5",
                        title = "NileNet Fiber Bill",
                        counterparty = "NileNet Utility Demo",
                        amountEgp = 540.0,
                        type = TransactionType.BILL_PAYMENT.name,
                        status = TransactionStatus.COMPLETED.name,
                        category = TransactionCategory.BILLS.name,
                        timestampMillis = now - 3 * day,
                        note = "Monthly fiber subscription",
                        referenceCode = "ZP-BILL-449011"
                    ),
                    TransactionEntity(
                        id = "tx_seed_6",
                        title = "Wallet Demo Top Up",
                        counterparty = "Demo Funding Source",
                        amountEgp = 10000.0,
                        type = TransactionType.TOP_UP.name,
                        status = TransactionStatus.COMPLETED.name,
                        category = TransactionCategory.TOP_UP.name,
                        timestampMillis = now - 4 * day,
                        note = "Simulated wallet reload",
                        referenceCode = "ZP-TOP-330198"
                    ),
                    TransactionEntity(
                        id = "tx_seed_7",
                        title = "Lumen IMAX Cinema",
                        counterparty = "Lumen Entertainment",
                        amountEgp = 320.0,
                        type = TransactionType.OUTGOING.name,
                        status = TransactionStatus.COMPLETED.name,
                        category = TransactionCategory.ENTERTAINMENT.name,
                        timestampMillis = now - 5 * day,
                        note = "2x IMAX Tickets",
                        referenceCode = "ZP-OUT-218934",
                        cardId = "card_obsidian"
                    ),
                    TransactionEntity(
                        id = "tx_seed_8",
                        title = "Pending Freelance Payout",
                        counterparty = "@studio.cairo",
                        amountEgp = 1250.0,
                        type = TransactionType.INCOMING.name,
                        status = TransactionStatus.PENDING.name,
                        category = TransactionCategory.TRANSFER.name,
                        timestampMillis = now - 6 * hour,
                        note = "Awaiting demo settlement",
                        referenceCode = "ZP-PND-991204"
                    )
                )
            )
        }

        if (database.paymentRequestDao().count() == 0) {
            database.paymentRequestDao().insertAll(
                listOf(
                    PaymentRequestEntity(
                        id = "req_seed_1",
                        requesterUsername = "@ziad.zpay",
                        payerLabel = "Omar Tarek (@omar.t)",
                        amountEgp = 450.0,
                        note = "Weekend dinner split",
                        isPaid = false,
                        createdAtMillis = now - 12 * hour
                    ),
                    PaymentRequestEntity(
                        id = "req_seed_2",
                        requesterUsername = "@ziad.zpay",
                        payerLabel = "Salma Mansour (@salma.m)",
                        amountEgp = 850.0,
                        note = "Concert tickets",
                        isPaid = true,
                        createdAtMillis = now - 3 * day
                    )
                )
            )
        }

        if (database.notificationDao().count() == 0) {
            database.notificationDao().insertAll(
                listOf(
                    NotificationEntity(
                        id = "n_seed_1",
                        title = "Simulated Tap Successful",
                        message = "You paid E£165.00 at Nova Roasters Café using zPay Obsidian (•••• 4821).",
                        type = NotificationType.PAYMENT_SUCCESS.name,
                        timestampMillis = now - 2 * hour,
                        isRead = false
                    ),
                    NotificationEntity(
                        id = "n_seed_2",
                        title = "Money Received",
                        message = "Nour El-Din (@nour.zpay) sent you E£3,500.00.",
                        type = NotificationType.INCOMING_TRANSFER.name,
                        timestampMillis = now - 9 * hour,
                        isRead = false
                    ),
                    NotificationEntity(
                        id = "n_seed_3",
                        title = "Payment Request Active",
                        message = "Your request for E£450.00 to Omar Tarek is awaiting confirmation.",
                        type = NotificationType.PAYMENT_REQUEST.name,
                        timestampMillis = now - 12 * hour,
                        isRead = true
                    ),
                    NotificationEntity(
                        id = "n_seed_4",
                        title = "Welcome to zPay Demo",
                        message = "All balances, virtual cards, and Tap gestures are local simulations.",
                        type = NotificationType.ACCOUNT_ACTIVITY.name,
                        timestampMillis = now - 2 * day,
                        isRead = true
                    )
                )
            )
        }
    }

    suspend fun sendMoney(
        recipientName: String,
        recipientHandle: String,
        amountEgp: Double,
        note: String,
        idempotencyKey: String
    ): TransactionResult {
        val prefs = preferences.first()
        val validationError = TransactionValidator.validateOutgoingAmount(amountEgp, prefs.balanceEgp)
        if (validationError != null) {
            addNotification(
                title = "Transfer Failed",
                message = "Could not send E£${"%.2f".format(amountEgp)} to $recipientName: $validationError",
                type = NotificationType.PAYMENT_FAILED
            )
            return TransactionResult.Failure(validationError)
        }

        val fingerprint = "SEND:$recipientHandle:${"%.2f".format(amountEgp)}"
        if (!duplicateGuard.tryAcquire(idempotencyKey, fingerprint)) {
            return TransactionResult.Failure("Duplicate transfer blocked. Please wait a moment before sending the same transfer again.")
        }

        val tx = TransactionEntity(
            id = "tx_${UUID.randomUUID()}",
            title = "Sent to $recipientName",
            counterparty = recipientHandle,
            amountEgp = amountEgp,
            type = TransactionType.OUTGOING.name,
            status = TransactionStatus.COMPLETED.name,
            category = TransactionCategory.TRANSFER.name,
            timestampMillis = System.currentTimeMillis(),
            note = note.ifBlank { "Simulated P2P transfer" },
            referenceCode = generateReference("TRF")
        )

        preferencesManager.updateBalanceEgp(prefs.balanceEgp - amountEgp)
        database.transactionDao().insert(tx)
        addNotification(
            title = "Transfer Sent",
            message = "You sent E£${"%.2f".format(amountEgp)} to $recipientName ($recipientHandle).",
            type = NotificationType.PAYMENT_SUCCESS
        )
        return TransactionResult.Success(tx)
    }

    suspend fun executeSimulatedTapPayment(
        merchantName: String,
        category: TransactionCategory,
        amountEgp: Double,
        cardId: String,
        idempotencyKey: String
    ): TransactionResult {
        val card = database.virtualCardDao().getById(cardId)
            ?: return TransactionResult.Failure("Selected virtual card was not found.")

        if (card.isFrozen) {
            addNotification(
                title = "zPay Tap Declined",
                message = "Card ${card.label} (•••• ${card.lastFour}) is currently frozen.",
                type = NotificationType.PAYMENT_FAILED
            )
            return TransactionResult.Failure("Your selected card (${card.label}) is frozen. Unfreeze it or pick another card.")
        }

        val prefs = preferences.first()
        val validationError = TransactionValidator.validateOutgoingAmount(amountEgp, prefs.balanceEgp)
        if (validationError != null) {
            addNotification(
                title = "zPay Tap Declined",
                message = "Simulated tap at $merchantName declined: $validationError",
                type = NotificationType.PAYMENT_FAILED
            )
            return TransactionResult.Failure(validationError)
        }

        val fingerprint = "TAP:$merchantName:$cardId:${"%.2f".format(amountEgp)}"
        if (!duplicateGuard.tryAcquire(idempotencyKey, fingerprint)) {
            return TransactionResult.Failure("Duplicate tap payment prevented. Confirm a new payment to tap again.")
        }

        val tx = TransactionEntity(
            id = "tx_${UUID.randomUUID()}",
            title = merchantName,
            counterparty = "$merchantName • SIMULATED TAP",
            amountEgp = amountEgp,
            type = TransactionType.TAP_PAYMENT.name,
            status = TransactionStatus.COMPLETED.name,
            category = category.name,
            timestampMillis = System.currentTimeMillis(),
            note = "Motion-detected simulated contactless payment (${card.label} •••• ${card.lastFour})",
            referenceCode = generateReference("TAP"),
            cardId = card.id,
            isSimulatedTap = true
        )

        preferencesManager.updateBalanceEgp(prefs.balanceEgp - amountEgp)
        database.transactionDao().insert(tx)
        addNotification(
            title = "Simulated Tap Approved",
            message = "Paid E£${"%.2f".format(amountEgp)} at $merchantName via ${card.label}.",
            type = NotificationType.PAYMENT_SUCCESS
        )
        return TransactionResult.Success(tx)
    }

    suspend fun payService(
        title: String,
        provider: String,
        amountEgp: Double,
        type: TransactionType,
        category: TransactionCategory,
        note: String,
        idempotencyKey: String
    ): TransactionResult {
        val prefs = preferences.first()
        val validationError = TransactionValidator.validateOutgoingAmount(amountEgp, prefs.balanceEgp)
        if (validationError != null) {
            return TransactionResult.Failure(validationError)
        }

        val fingerprint = "SVC:$provider:${"%.2f".format(amountEgp)}"
        if (!duplicateGuard.tryAcquire(idempotencyKey, fingerprint)) {
            return TransactionResult.Failure("Duplicate payment prevented.")
        }

        val tx = TransactionEntity(
            id = "tx_${UUID.randomUUID()}",
            title = title,
            counterparty = provider,
            amountEgp = amountEgp,
            type = type.name,
            status = TransactionStatus.COMPLETED.name,
            category = category.name,
            timestampMillis = System.currentTimeMillis(),
            note = note,
            referenceCode = generateReference("PAY")
        )
        preferencesManager.updateBalanceEgp(prefs.balanceEgp - amountEgp)
        database.transactionDao().insert(tx)
        addNotification(
            title = "Payment Completed",
            message = "Paid E£${"%.2f".format(amountEgp)} for $title.",
            type = NotificationType.PAYMENT_SUCCESS
        )
        return TransactionResult.Success(tx)
    }

    suspend fun topUpWallet(amountEgp: Double, sourceLabel: String): TransactionResult {
        if (amountEgp <= 0.0 || amountEgp > 250_000.0) {
            return TransactionResult.Failure("Enter a demo top-up amount between 1 and 250,000 EGP.")
        }
        val prefs = preferences.first()
        val tx = TransactionEntity(
            id = "tx_${UUID.randomUUID()}",
            title = "Wallet Top Up",
            counterparty = sourceLabel,
            amountEgp = amountEgp,
            type = TransactionType.TOP_UP.name,
            status = TransactionStatus.COMPLETED.name,
            category = TransactionCategory.TOP_UP.name,
            timestampMillis = System.currentTimeMillis(),
            note = "Simulated wallet reload",
            referenceCode = generateReference("TOP")
        )
        preferencesManager.updateBalanceEgp(prefs.balanceEgp + amountEgp)
        database.transactionDao().insert(tx)
        addNotification(
            title = "Wallet Topped Up",
            message = "Added E£${"%.2f".format(amountEgp)} to your zPay demo wallet.",
            type = NotificationType.INCOMING_TRANSFER
        )
        return TransactionResult.Success(tx)
    }

    suspend fun createPaymentRequest(payerLabel: String, amountEgp: Double, note: String): PaymentRequestEntity {
        val prefs = preferences.first()
        val req = PaymentRequestEntity(
            id = "req_${UUID.randomUUID()}",
            requesterUsername = prefs.profile.username,
            payerLabel = payerLabel.ifBlank { "Anyone with link" },
            amountEgp = amountEgp,
            note = note.ifBlank { "zPay payment request" },
            isPaid = false,
            createdAtMillis = System.currentTimeMillis()
        )
        database.paymentRequestDao().insert(req)
        addNotification(
            title = "Payment Request Created",
            message = "Requested E£${"%.2f".format(amountEgp)} from ${req.payerLabel}.",
            type = NotificationType.PAYMENT_REQUEST
        )
        return req
    }

    suspend fun simulateFulfillPaymentRequest(request: PaymentRequestEntity) {
        if (request.isPaid) return
        val prefs = preferences.first()
        database.paymentRequestDao().markPaid(request.id)
        val tx = TransactionEntity(
            id = "tx_${UUID.randomUUID()}",
            title = "Request Paid • ${request.payerLabel}",
            counterparty = request.payerLabel,
            amountEgp = request.amountEgp,
            type = TransactionType.INCOMING.name,
            status = TransactionStatus.COMPLETED.name,
            category = TransactionCategory.TRANSFER.name,
            timestampMillis = System.currentTimeMillis(),
            note = request.note,
            referenceCode = generateReference("REQ")
        )
        preferencesManager.updateBalanceEgp(prefs.balanceEgp + request.amountEgp)
        database.transactionDao().insert(tx)
        addNotification(
            title = "Payment Request Fulfilled",
            message = "${request.payerLabel} paid your request of E£${"%.2f".format(request.amountEgp)}.",
            type = NotificationType.INCOMING_TRANSFER
        )
    }

    suspend fun toggleCardFreeze(cardId: String, freeze: Boolean) {
        database.virtualCardDao().setFrozen(cardId, freeze)
        addNotification(
            title = if (freeze) "Virtual Card Frozen" else "Virtual Card Unfrozen",
            message = if (freeze) "Card temporarily locked for simulated tap payments." else "Card is active again for simulated payments.",
            type = NotificationType.ACCOUNT_ACTIVITY
        )
    }

    suspend fun selectCard(cardId: String) {
        database.virtualCardDao().selectCard(cardId)
    }

    suspend fun markNotificationRead(id: String) {
        database.notificationDao().markRead(id)
    }

    suspend fun markAllNotificationsRead() {
        database.notificationDao().markAllRead()
    }

    suspend fun completeOnboardingAndLogin(
        fullName: String? = null,
        username: String? = null,
        email: String? = null,
        phone: String? = null,
        pinCode: String? = null,
        biometricEnabled: Boolean? = null
    ) {
        preferencesManager.completeOnboardingAndLogin(
            fullName = fullName,
            username = username,
            email = email,
            phone = phone,
            pinCode = pinCode,
            biometricEnabled = biometricEnabled
        )
        if (!fullName.isNullOrBlank()) {
            database.virtualCardDao().updateAllHolderNames(fullName.uppercase())
        }
    }

    suspend fun updateProfile(fullName: String, username: String, email: String, phone: String) {
        preferencesManager.updateProfile(fullName, username, email, phone)
        database.virtualCardDao().updateAllHolderNames(fullName.trim().uppercase())
        addNotification(
            title = "Profile Updated",
            message = "Your local zPay demo profile details were updated.",
            type = NotificationType.ACCOUNT_ACTIVITY
        )
    }

    suspend fun setLoggedIn(loggedIn: Boolean) = preferencesManager.setLoggedIn(loggedIn)
    suspend fun setPin(pin: String) = preferencesManager.setPin(pin)
    suspend fun setBiometricEnabled(enabled: Boolean) = preferencesManager.setBiometricEnabled(enabled)
    suspend fun toggleBalanceHidden(hidden: Boolean) = preferencesManager.toggleBalanceHidden(hidden)
    suspend fun setCurrency(currency: Currency) = preferencesManager.setCurrency(currency)
    suspend fun setThemeMode(mode: ThemeMode) = preferencesManager.setThemeMode(mode)
    suspend fun setLanguage(language: AppLanguage) = preferencesManager.setLanguage(language)
    suspend fun setTapSensitivity(sensitivity: TapSensitivity) = preferencesManager.setTapSensitivity(sensitivity)
    suspend fun setTapSmoothing(smoothing: com.zpay.wallet.data.model.TapSmoothing) = preferencesManager.setTapSmoothing(smoothing)
    suspend fun setInvertTapAxis(inverted: Boolean) = preferencesManager.setInvertTapAxis(inverted)
    suspend fun setHapticFeedback(enabled: Boolean) = preferencesManager.setHapticFeedback(enabled)
    suspend fun setNotificationsEnabled(enabled: Boolean) = preferencesManager.setNotificationsEnabled(enabled)
    suspend fun setReducedTransparency(enabled: Boolean) = preferencesManager.setReducedTransparency(enabled)
    suspend fun setReducedMotion(enabled: Boolean) = preferencesManager.setReducedMotion(enabled)

    private suspend fun addNotification(title: String, message: String, type: NotificationType) {
        val prefs = preferences.first()
        if (!prefs.notificationsEnabled) return
        database.notificationDao().insert(
            NotificationEntity(
                id = "n_${UUID.randomUUID()}",
                title = title,
                message = message,
                type = type.name,
                timestampMillis = System.currentTimeMillis(),
                isRead = false
            )
        )
    }

    private fun generateReference(prefix: String): String {
        val randomNum = (100_000..999_999).random()
        return "ZP-$prefix-$randomNum"
    }
}
