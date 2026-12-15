package com.unifi.qr

import java.math.BigDecimal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UpiPaymentTest {
    @Test
    fun acceptsAWellFormedUpiIdAndTrimsWhitespace() {
        assertNull(UpiPayment.upiIdError("  dipankar@okaxis  "))
    }

    @Test
    fun rejectsAnEmptyOrMalformedUpiId() {
        assertNotNull(UpiPayment.upiIdError(""))
        assertNotNull(UpiPayment.upiIdError("dipankar"))
        assertNotNull(UpiPayment.upiIdError("dipankar@@okaxis"))
        assertNotNull(UpiPayment.upiIdError("@okaxis"))
    }

    @Test
    fun acceptsValidAmountsAndAddsTwoDecimalPlaces() {
        assertEquals(BigDecimal("0.01"), UpiPayment.validateAmount("0.01").amount)
        assertEquals(BigDecimal("1250.00"), UpiPayment.validateAmount("1250").amount)
        assertEquals(BigDecimal("10000000.00"), UpiPayment.validateAmount("10000000").amount)
    }

    @Test
    fun rejectsEmptyZeroNegativeOverLimitAndTooManyDecimals() {
        assertNotNull(UpiPayment.validateAmount("").error)
        assertNotNull(UpiPayment.validateAmount("0").error)
        assertNotNull(UpiPayment.validateAmount("-1").error)
        assertNotNull(UpiPayment.validateAmount("10000000.01").error)
        assertNotNull(UpiPayment.validateAmount("1.234").error)
        assertNotNull(UpiPayment.validateAmount("abc").error)
    }

    @Test
    fun buildsAnEncodedStandardUpiPaymentUri() {
        val amount = BigDecimal("1250.5").setScale(2)
        val uri = UpiPayment.buildPaymentUri("name@okaxis", amount)
        assertEquals("upi://pay?pa=name%40okaxis&pn=UPI%20Payment&am=1250.50&cu=INR", uri)
    }

    @Test
    fun formatsAmountUsingIndianGrouping() {
        assertEquals("₹1,250.00", UpiPayment.formatAmount(BigDecimal("1250")))
        assertEquals("₹1,00,00,000.00", UpiPayment.formatAmount(BigDecimal("10000000")))
    }
}
