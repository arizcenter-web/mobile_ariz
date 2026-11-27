package com.inmobiliaria.app_ariz.feature.simulator

import com.inmobiliaria.app_ariz.feature.simulator.domain.QuoteError
import com.inmobiliaria.app_ariz.feature.simulator.domain.QuoteField
import com.inmobiliaria.app_ariz.feature.simulator.domain.QuoteInput
import com.inmobiliaria.app_ariz.feature.simulator.domain.QuoteResult
import com.inmobiliaria.app_ariz.feature.simulator.domain.simulateQuote
import org.junit.Assert.assertEquals
import org.junit.Test

class QuoteTest {

    private fun quote(input: QuoteInput) = (simulateQuote(input) as QuoteResult.Success).quote

    private fun errors(input: QuoteInput) = (simulateQuote(input) as QuoteResult.Invalid).errors

    @Test
    fun `sin interes la cuota reparte lo financiado entre los meses`() {
        val quote = quote(QuoteInput(price = "60000", initial = "6000", months = "120", annualPercent = "0"))
        assertEquals(450.0, quote.monthly, 0.001)
        assertEquals(54000.0, quote.financed, 0.001)
        assertEquals(54000.0, quote.installmentsTotal, 0.001)
        assertEquals(60000.0, quote.total, 0.001)
    }

    @Test
    fun `con interes se usa la cuota fija con la tasa anual entre doce`() {
        val quote = quote(QuoteInput(price = "12000", initial = "0", months = "12", annualPercent = "12"))
        assertEquals(1066.19, quote.monthly, 0.001)
        assertEquals(12794.28, quote.total, 0.001)
    }

    @Test
    fun `sin interes no sobran centimos aunque la cuota se redondee`() {
        val quote = quote(QuoteInput(price = "1000", initial = "0", months = "12", annualPercent = "0"))
        assertEquals(83.33, quote.monthly, 0.001)
        assertEquals(1000.0, quote.total, 0.001)
    }

    @Test
    fun `el plazo puede ser cualquier cantidad de meses`() {
        val quote = quote(QuoteInput(price = "1000", initial = "300", months = "7", annualPercent = "0"))
        assertEquals(100.0, quote.monthly, 0.001)
    }

    @Test
    fun `datos incompletos o imposibles no se simulan`() {
        assertEquals(QuoteError.PRICE_REQUIRED, errors(QuoteInput(price = ""))[QuoteField.PRICE])
        assertEquals(QuoteError.INITIAL_REQUIRED, errors(QuoteInput(initial = "abc"))[QuoteField.INITIAL])
        assertEquals(QuoteError.INITIAL_TOO_HIGH, errors(QuoteInput(price = "5000", initial = "5000"))[QuoteField.INITIAL])
        listOf("", "0", "12.5").forEach {
            assertEquals(QuoteError.MONTHS_INVALID, errors(QuoteInput(months = it))[QuoteField.MONTHS])
        }
        assertEquals(QuoteError.INTEREST_OUT_OF_RANGE, errors(QuoteInput(annualPercent = "101"))[QuoteField.INTEREST])
    }
}
