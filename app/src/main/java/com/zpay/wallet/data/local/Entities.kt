package com.zpay.wallet.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.zpay.wallet.data.model.CardDesign
import com.zpay.wallet.data.model.NotificationType
import com.zpay.wallet.data.model.TransactionCategory
import com.zpay.wallet.data.model.TransactionStatus
import com.zpay.wallet.data.model.TransactionType

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey val id: String,
    val title: String,
    val counterparty: String,
    val amountEgp: Double,
    val type: String,
    val status: String,
    val category: String,
    val timestampMillis: Long,
    val note: String,
    val referenceCode: String,
    val cardId: String? = null,
    val isSimulatedTap: Boolean = false
) {
    val txType: TransactionType
        get() = runCatching { TransactionType.valueOf(type) }.getOrDefault(TransactionType.OUTGOING)

    val txStatus: TransactionStatus
        get() = runCatching { TransactionStatus.valueOf(status) }.getOrDefault(TransactionStatus.COMPLETED)

    val txCategory: TransactionCategory
        get() = runCatching { TransactionCategory.valueOf(category) }.getOrDefault(TransactionCategory.TRANSFER)

    val isIncoming: Boolean
        get() = txType == TransactionType.INCOMING || txType == TransactionType.TOP_UP
}

@Entity(tableName = "virtual_cards")
data class VirtualCardEntity(
    @PrimaryKey val id: String,
    val label: String,
    val holderName: String,
    val demoNumber: String,
    val lastFour: String,
    val expiryDate: String,
    val demoCvv: String,
    val design: String,
    val isFrozen: Boolean,
    val isSelected: Boolean,
    val monthlyLimitEgp: Double
) {
    val cardDesign: CardDesign
        get() = runCatching { CardDesign.valueOf(design) }.getOrDefault(CardDesign.OBSIDIAN_VIOLET)
}

@Entity(tableName = "payment_requests")
data class PaymentRequestEntity(
    @PrimaryKey val id: String,
    val requesterUsername: String,
    val payerLabel: String,
    val amountEgp: Double,
    val note: String,
    val isPaid: Boolean,
    val createdAtMillis: Long
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey val id: String,
    val title: String,
    val message: String,
    val type: String,
    val timestampMillis: Long,
    val isRead: Boolean
) {
    val notifType: NotificationType
        get() = runCatching { NotificationType.valueOf(type) }.getOrDefault(NotificationType.ACCOUNT_ACTIVITY)
}
