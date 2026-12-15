package com.unifi.qr

import java.math.BigDecimal
import java.math.RoundingMode
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

/** Validation and UPI URI helpers. This class has no Android dependencies. */
object UpiPayment {
    private val upiIdPattern = Regex("^[A-Za-z0-9][A-Za-z0-9._-]{0,254}@[A-Za-z][A-Za-z0-9.-]{0,63}$")
    private val amountPattern = Regex("^[0-9]+(?:\\.[0-9]{1,2})?$")
    private val maximumAmount = BigDecimal("10000000.00")

    data class AmountResult(
        val amount: BigDecimal? = null,
        val error: String? = null
    )

    fun upiIdError(rawValue: String): String? {
        val value = rawValue.trim()
        return if (upiIdPattern.matches(value)) {
            null
        } else {
            "Please enter a valid UPI ID, for example name@okaxis."
        }
    }

    fun validateAmount(rawValue: String): AmountResult {
        val value = rawValue.trim()
        if (value.isEmpty()) {
            return AmountResult(error = "Please enter a payment amount.")
        }
        if (!amountPattern.matches(value)) {
            return AmountResult(error = "Enter a valid amount with up to two decimal places.")
        }

        val amount = try {
            BigDecimal(value)
        } catch (_: NumberFormatException) {
            return AmountResult(error = "Enter a valid amount in Indian Rupees (INR).")
        }

        if (amount <= BigDecimal.ZERO) {
            return AmountResult(error = "The payment amount must be greater than ₹0.00.")
        }
        if (amount > maximumAmount) {
            return AmountResult(error = "The maximum payment amount is ₹1,00,00,000.00.")
        }

        return AmountResult(amount = amount.setScale(2, RoundingMode.UNNECESSARY))
    }

    fun buildPaymentUri(upiId: String, amount: BigDecimal): String {
        val formattedAmount = amount.setScale(2, RoundingMode.UNNECESSARY).toPlainString()
        return "upi://pay?pa=${encodeQueryValue(upiId.trim())}" +
            "&pn=${encodeQueryValue("UPI Payment")}" +
            "&am=${encodeQueryValue(formattedAmount)}" +
            "&cu=INR"
    }

    fun formatAmount(amount: BigDecimal): String {
        val parts = amount.setScale(2, RoundingMode.UNNECESSARY).toPlainString().split('.')
        val integerPart = parts[0]
        val groupedInteger = if (integerPart.length <= 3) {
            integerPart
        } else {
            val finalThree = integerPart.takeLast(3)
            val leading = integerPart.dropLast(3)
            leading.reversed().chunked(2).joinToString(",").reversed() + "," + finalThree
        }
        return "₹$groupedInteger.${parts[1]}"
    }

    private fun encodeQueryValue(value: String): String =
        URLEncoder.encode(value, StandardCharsets.UTF_8.name()).replace("+", "%20")
}
