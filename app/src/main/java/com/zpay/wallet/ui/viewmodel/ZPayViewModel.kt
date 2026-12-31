package com.zpay.wallet.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.zpay.wallet.data.local.NotificationEntity
import com.zpay.wallet.data.local.PaymentRequestEntity
import com.zpay.wallet.data.local.TransactionEntity
import com.zpay.wallet.data.local.VirtualCardEntity
import com.zpay.wallet.data.model.AppLanguage
import com.zpay.wallet.data.model.AppPreferences
import com.zpay.wallet.data.model.Currency
import com.zpay.wallet.data.model.TapSensitivity
import com.zpay.wallet.data.model.ThemeMode
import com.zpay.wallet.data.model.TransactionCategory
import com.zpay.wallet.data.model.TransactionStatus
import com.zpay.wallet.data.model.TransactionType
import com.zpay.wallet.data.repository.TransactionResult
import com.zpay.wallet.data.repository.ZPayRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AnalyticsSummary(
    val monthlySpendingEgp: Double = 0.0,
    val weeklySpendingEgp: Double = 0.0,
    val totalIncomeEgp: Double = 0.0,
    val totalExpenseEgp: Double = 0.0,
    val categoryTotalsEgp: Map<TransactionCategory, Double> = emptyMap(),
    val dailySpendingLast7Days: List<Pair<String, Double>> = emptyList(),
    val transactionCount: Int = 0
)

data class ZPayUiState(
    val isReady: Boolean = false,
    val preferences: AppPreferences = AppPreferences(),
    val transactions: List<TransactionEntity> = emptyList(),
    val cards: List<VirtualCardEntity> = emptyList(),
    val paymentRequests: List<PaymentRequestEntity> = emptyList(),
    val notifications: List<NotificationEntity> = emptyList(),
    val analytics: AnalyticsSummary = AnalyticsSummary(),
    val selectedReceipt: TransactionEntity? = null
) {
    val unreadNotificationCount: Int
        get() = notifications.count { !it.isRead }

    val activeCard: VirtualCardEntity?
        get() = cards.firstOrNull { it.isSelected } ?: cards.firstOrNull()
}

class ZPayViewModel(
    private val repository: ZPayRepository
) : ViewModel() {

    private val _selectedReceipt = MutableStateFlow<TransactionEntity?>(null)
    private val _isReady = MutableStateFlow(false)

    init {
        viewModelScope.launch {
            repository.ensureSeedData()
            _isReady.value = true
        }
    }

    val uiState: StateFlow<ZPayUiState> = combine(
        _isReady,
        repository.preferences,
        repository.transactions,
        repository.cards,
        repository.paymentRequests,
        repository.notifications,
        _selectedReceipt
    ) { values ->
        val ready = values[0] as Boolean
        val prefs = values[1] as AppPreferences
        @Suppress("UNCHECKED_CAST")
        val txs = values[2] as List<TransactionEntity>
        @Suppress("UNCHECKED_CAST")
        val cards = values[3] as List<VirtualCardEntity>
        @Suppress("UNCHECKED_CAST")
        val requests = values[4] as List<PaymentRequestEntity>
        @Suppress("UNCHECKED_CAST")
        val notifs = values[5] as List<NotificationEntity>
        val receipt = values[6] as TransactionEntity?

        ZPayUiState(
            isReady = ready,
            preferences = prefs,
            transactions = txs,
            cards = cards,
            paymentRequests = requests,
            notifications = notifs,
            analytics = computeAnalytics(txs),
            selectedReceipt = receipt
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ZPayUiState()
    )

    fun openReceipt(tx: TransactionEntity?) {
        _selectedReceipt.value = tx
    }

    fun completeOnboardingAndLogin(
        fullName: String? = null,
        username: String? = null,
        email: String? = null,
        phone: String? = null,
        pinCode: String? = null,
        biometricEnabled: Boolean? = null
    ) {
        viewModelScope.launch {
            repository.completeOnboardingAndLogin(fullName, username, email, phone, pinCode, biometricEnabled)
        }
    }

    fun signOut() {
        viewModelScope.launch { repository.setLoggedIn(false) }
    }

    fun signInDemo() {
        viewModelScope.launch { repository.completeOnboardingAndLogin() }
    }

    fun toggleBalanceHidden() {
        val current = uiState.value.preferences.balanceHidden
        viewModelScope.launch { repository.toggleBalanceHidden(!current) }
    }

    fun setCurrency(currency: Currency) {
        viewModelScope.launch { repository.setCurrency(currency) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { repository.setThemeMode(mode) }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { repository.setLanguage(language) }
    }

    fun setTapSensitivity(sensitivity: TapSensitivity) {
        viewModelScope.launch { repository.setTapSensitivity(sensitivity) }
    }

    fun setTapSmoothing(smoothing: com.zpay.wallet.data.model.TapSmoothing) {
        viewModelScope.launch { repository.setTapSmoothing(smoothing) }
    }

    fun setInvertTapAxis(inverted: Boolean) {
        viewModelScope.launch { repository.setInvertTapAxis(inverted) }
    }

    fun setHapticFeedback(enabled: Boolean) {
        viewModelScope.launch { repository.setHapticFeedback(enabled) }
    }

    fun setBiometricEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setBiometricEnabled(enabled) }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setNotificationsEnabled(enabled) }
    }

    fun setReducedTransparency(enabled: Boolean) {
        viewModelScope.launch { repository.setReducedTransparency(enabled) }
    }

    fun setReducedMotion(enabled: Boolean) {
        viewModelScope.launch { repository.setReducedMotion(enabled) }
    }

    fun updatePin(newPin: String) {
        viewModelScope.launch { repository.setPin(newPin) }
    }

    fun updateProfile(fullName: String, username: String, email: String, phone: String) {
        viewModelScope.launch { repository.updateProfile(fullName, username, email, phone) }
    }

    fun toggleCardFreeze(cardId: String, freeze: Boolean) {
        viewModelScope.launch { repository.toggleCardFreeze(cardId, freeze) }
    }

    fun selectCard(cardId: String) {
        viewModelScope.launch { repository.selectCard(cardId) }
    }

    fun markNotificationRead(id: String) {
        viewModelScope.launch { repository.markNotificationRead(id) }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch { repository.markAllNotificationsRead() }
    }

    fun createPaymentRequest(payerLabel: String, amountEgp: Double, note: String) {
        viewModelScope.launch { repository.createPaymentRequest(payerLabel, amountEgp, note) }
    }

    fun fulfillPaymentRequest(request: PaymentRequestEntity) {
        viewModelScope.launch { repository.simulateFulfillPaymentRequest(request) }
    }

    suspend fun sendMoney(
        recipientName: String,
        recipientHandle: String,
        amountEgp: Double,
        note: String,
        idempotencyKey: String
    ): TransactionResult {
        return repository.sendMoney(recipientName, recipientHandle, amountEgp, note, idempotencyKey)
    }

    suspend fun executeSimulatedTapPayment(
        merchantName: String,
        category: TransactionCategory,
        amountEgp: Double,
        cardId: String,
        idempotencyKey: String
    ): TransactionResult {
        return repository.executeSimulatedTapPayment(merchantName, category, amountEgp, cardId, idempotencyKey)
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
        return repository.payService(title, provider, amountEgp, type, category, note, idempotencyKey)
    }

    suspend fun topUpWallet(amountEgp: Double, sourceLabel: String): TransactionResult {
        return repository.topUpWallet(amountEgp, sourceLabel)
    }

    private fun computeAnalytics(transactions: List<TransactionEntity>): AnalyticsSummary {
        val now = System.currentTimeMillis()
        val dayMs = 86_400_000L
        val weekCutoff = now - 7 * dayMs
        val monthCutoff = now - 30 * dayMs

        val completed = transactions.filter { it.txStatus == TransactionStatus.COMPLETED }
        val expenses = completed.filter { !it.isIncoming }
        val incomes = completed.filter { it.isIncoming }

        val monthlySpending = expenses.filter { it.timestampMillis >= monthCutoff }.sumOf { it.amountEgp }
        val weeklySpending = expenses.filter { it.timestampMillis >= weekCutoff }.sumOf { it.amountEgp }
        val totalIncome = incomes.sumOf { it.amountEgp }
        val totalExpense = expenses.sumOf { it.amountEgp }

        val categoryTotals = expenses
            .groupBy { it.txCategory }
            .mapValues { (_, list) -> list.sumOf { it.amountEgp } }
            .entries
            .sortedByDescending { it.value }
            .associate { it.key to it.value }

        val dayLabels = listOf("6d", "5d", "4d", "3d", "2d", "Yest", "Today")
        val dailyBuckets = (6 downTo 0).mapIndexed { index, daysAgo ->
            val start = now - (daysAgo + 1) * dayMs
            val end = now - daysAgo * dayMs
            val sum = expenses
                .filter { it.timestampMillis in start..end }
                .sumOf { it.amountEgp }
            dayLabels[index] to sum
        }

        return AnalyticsSummary(
            monthlySpendingEgp = monthlySpending,
            weeklySpendingEgp = weeklySpending,
            totalIncomeEgp = totalIncome,
            totalExpenseEgp = totalExpense,
            categoryTotalsEgp = categoryTotals,
            dailySpendingLast7Days = dailyBuckets,
            transactionCount = completed.size
        )
    }

    companion object {
        fun factory(repository: ZPayRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ZPayViewModel(repository) as T
                }
            }
    }
}
