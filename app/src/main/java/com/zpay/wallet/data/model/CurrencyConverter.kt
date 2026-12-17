package com.zpay.wallet.data.model

import java.text.NumberFormat
import java.util.Locale

/**
 * Fictional demo exchange rates anchored to EGP.
 * Clearly presented in UI as simulated demo values — never real FX quotes.
 */
object CurrencyConverter {
    const val DEMO_USD_TO_EGP = 48.50
    const val DEMO_EUR_TO_EGP = 52.80

    fun fromEgp(amountEgp: Double, target: Currency): Double = when (target) {
        Currency.EGP -> amountEgp
        Currency.USD -> amountEgp / DEMO_USD_TO_EGP
        Currency.EUR -> amountEgp / DEMO_EUR_TO_EGP
    }

    fun toEgp(amount: Double, source: Currency): Double = when (source) {
        Currency.EGP -> amount
        Currency.USD -> amount * DEMO_USD_TO_EGP
        Currency.EUR -> amount * DEMO_EUR_TO_EGP
    }

    fun format(amountEgp: Double, currency: Currency, includeSign: Boolean = false, isIncoming: Boolean = false): String {
        val converted = fromEgp(amountEgp, currency)
        val formatter = NumberFormat.getNumberInstance(Locale.US).apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }
        val sign = when {
            !includeSign -> ""
            isIncoming -> "+"
            else -> "-"
        }
        return "$sign${currency.symbol}${formatter.format(kotlin.math.abs(converted))}"
    }

    fun demoRateSummary(currency: Currency): String = when (currency) {
        Currency.EGP -> "Demo FX: 1 USD = $DEMO_USD_TO_EGP EGP • 1 EUR = $DEMO_EUR_TO_EGP EGP"
        Currency.USD -> "Demo FX: 1 USD = $DEMO_USD_TO_EGP EGP (Simulated)"
        Currency.EUR -> "Demo FX: 1 EUR = $DEMO_EUR_TO_EGP EGP (Simulated)"
    }
}
