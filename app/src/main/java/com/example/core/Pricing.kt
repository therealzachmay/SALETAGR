package com.example.core

import java.util.Locale

/**
 * Exact Kotlin port of src/lib/pricing.ts.
 */
object Pricing {
    const val LISTING_PRICE_CENTS = 799
    const val SUBSCRIPTION_PRICE_MONTHLY_CENTS = 3599
    const val MAX_WINDOW_HOURS = 72.0
    const val PUBLIC_BASE_URL = "https://saletagr.app"

    private val EMAIL_REGEX = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")

    fun isValidEmail(email: String): Boolean = EMAIL_REGEX.matches(email.trim())

    fun windowHours(startMillis: Long, endMillis: Long): Double {
        return (endMillis - startMillis).toDouble() / (1000.0 * 60.0 * 60.0)
    }

    fun assertThreeDayWindow(startMillis: Long, endMillis: Long) {
        val hours = windowHours(startMillis, endMillis)
        if (hours <= 0.0 || hours > MAX_WINDOW_HOURS) {
            throw IllegalArgumentException("Listing must be within a 3-day (72h) window.")
        }
    }

    fun isActive(nowMillis: Long, startMillis: Long, endMillis: Long): Boolean {
        return nowMillis in startMillis..endMillis
    }

    fun salePublicUrl(slug: String, refFlyer: Boolean = false): String {
        val suffix = if (refFlyer) "?ref=flyer" else ""
        return "$PUBLIC_BASE_URL/s/$slug$suffix"
    }

    fun formatUsdFromCents(cents: Int): String {
        return String.format(Locale.US, "$%.2f", cents / 100.0)
    }
}
