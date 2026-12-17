package com.zpay.wallet.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions ORDER BY timestampMillis DESC")
    fun observeAll(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE cardId = :cardId ORDER BY timestampMillis DESC")
    fun observeByCard(cardId: String): Flow<List<TransactionEntity>>

    @Query("SELECT COUNT(*) FROM transactions")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(transaction: TransactionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(transactions: List<TransactionEntity>)
}

@Dao
interface VirtualCardDao {
    @Query("SELECT * FROM virtual_cards ORDER BY id ASC")
    fun observeAll(): Flow<List<VirtualCardEntity>>

    @Query("SELECT * FROM virtual_cards WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): VirtualCardEntity?

    @Query("SELECT COUNT(*) FROM virtual_cards")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(cards: List<VirtualCardEntity>)

    @Query("UPDATE virtual_cards SET isFrozen = :frozen WHERE id = :id")
    suspend fun setFrozen(id: String, frozen: Boolean)

    @Query("UPDATE virtual_cards SET isSelected = CASE WHEN id = :id THEN 1 ELSE 0 END")
    suspend fun selectCard(id: String)

    @Query("UPDATE virtual_cards SET holderName = :holderName")
    suspend fun updateAllHolderNames(holderName: String)
}

@Dao
interface PaymentRequestDao {
    @Query("SELECT * FROM payment_requests ORDER BY createdAtMillis DESC")
    fun observeAll(): Flow<List<PaymentRequestEntity>>

    @Query("SELECT COUNT(*) FROM payment_requests")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(request: PaymentRequestEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(requests: List<PaymentRequestEntity>)

    @Query("UPDATE payment_requests SET isPaid = 1 WHERE id = :id")
    suspend fun markPaid(id: String)
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications ORDER BY timestampMillis DESC")
    fun observeAll(): Flow<List<NotificationEntity>>

    @Query("SELECT COUNT(*) FROM notifications")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(notification: NotificationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(notifications: List<NotificationEntity>)

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    suspend fun markRead(id: String)

    @Query("UPDATE notifications SET isRead = 1")
    suspend fun markAllRead()
}
