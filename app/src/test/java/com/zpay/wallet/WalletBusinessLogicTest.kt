package com.zpay.wallet

import com.zpay.wallet.data.model.Currency
import com.zpay.wallet.data.model.CurrencyConverter
import com.zpay.wallet.data.repository.DuplicateGuard
import com.zpay.wallet.data.repository.TransactionValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WalletBusinessLogicTest {

    @Test
    fun currencyConverterRoundTripsDemoRates() {
        val egp = 4850.0
        val usd = CurrencyConverter.fromEgp(egp, Currency.USD)
        assertEquals(100.0, usd, 0.001)
        assertEquals(egp, CurrencyConverter.toEgp(usd, Currency.USD), 0.001)

        val formatted = CurrencyConverter.format(1250.5, Currency.EGP, includeSign = true, isIncoming = true)
        assertEquals("+E£1,250.50", formatted)
    }

    @Test
    fun transactionValidatorChecksAmountAndBalance() {
        assertNotNull(TransactionValidator.validateOutgoingAmount(0.0, 1000.0))
        assertNotNull(TransactionValidator.validateOutgoingAmount(-50.0, 1000.0))
        assertNotNull(TransactionValidator.validateOutgoingAmount(1500.0, 1000.0))
        assertNotNull(TransactionValidator.validateOutgoingAmount(150_000.0, 200_000.0))
        assertNull(TransactionValidator.validateOutgoingAmount(250.0, 1000.0))
    }

    @Test
    fun duplicateGuardBlocksSameKeyAndRapidIdenticalFingerprints() {
        val guard = DuplicateGuard(windowMillis = 5_000L)
        assertTrue(guard.tryAcquire("key-1", "SEND:@nour:200.00", nowMillis = 1_000L))
        // Same idempotency key is always blocked
        assertFalse(guard.tryAcquire("key-1", "SEND:@other:100.00", nowMillis = 10_000L))
        // Different key but identical fingerprint within 5s window is blocked
        assertFalse(guard.tryAcquire("key-2", "SEND:@nour:200.00", nowMillis = 3_000L))
        // Different key after 5s window is allowed
        assertTrue(guard.tryAcquire("key-3", "SEND:@nour:200.00", nowMillis = 7_000L))
    }
}
