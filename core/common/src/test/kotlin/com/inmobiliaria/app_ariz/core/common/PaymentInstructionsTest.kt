package com.inmobiliaria.app_ariz.core.common

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PaymentInstructionsTest {
    private val empty = PaymentInstructions("", "", "", "", "")

    @Test
    fun `sin celular ni cuenta no hay medio de pago`() {
        assertFalse(empty.isConfigured)
        assertFalse(empty.copy(bankName = "BCP", accountHolder = "ARIZ").isConfigured)
    }

    @Test
    fun `con Yape o con cuenta hay medio de pago`() {
        assertTrue(empty.copy(yapePlinNumber = "999888777").isConfigured)
        assertTrue(empty.copy(bankAccount = "123-456").isConfigured)
    }
}
