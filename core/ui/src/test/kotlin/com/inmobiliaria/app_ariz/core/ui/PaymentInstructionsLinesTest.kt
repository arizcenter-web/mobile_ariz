package com.inmobiliaria.app_ariz.core.ui

import com.inmobiliaria.app_ariz.core.common.PaymentInstructions
import com.inmobiliaria.app_ariz.core.ui.component.lines
import org.junit.Assert.assertEquals
import org.junit.Test

class PaymentInstructionsLinesTest {

    @Test
    fun `solo se muestran los datos que existen y en orden`() {
        val lines = PaymentInstructions("999888777", "BCP", "123-456", "", "ARIZ SAC").lines()
        assertEquals(listOf("Yape / Plin", "BCP", "Titular"), lines.map { it.first })
        assertEquals("123-456", lines[1].second)
    }

    @Test
    fun `sin nombre de banco la cuenta se llama Cuenta`() {
        assertEquals("Cuenta", PaymentInstructions("", "", "123-456", "", "").lines().single().first)
    }
}
