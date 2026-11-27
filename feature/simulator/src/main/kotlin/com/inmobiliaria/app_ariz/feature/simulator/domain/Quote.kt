package com.inmobiliaria.app_ariz.feature.simulator.domain

import kotlin.math.expm1
import kotlin.math.ln1p
import kotlin.math.roundToLong

/** Lo que escribe la persona, tal cual; se valida al simular. */
data class QuoteInput(
    val price: String = "60000",
    val initial: String = "6000",
    val months: String = "120",
    val annualPercent: String = "0",
)

data class Quote(
    val price: Double,
    val initial: Double,
    val monthly: Double,
    val financed: Double,
    val installmentsTotal: Double,
    val total: Double,
)

enum class QuoteField { PRICE, INITIAL, MONTHS, INTEREST }

enum class QuoteError { PRICE_REQUIRED, INITIAL_REQUIRED, INITIAL_TOO_HIGH, MONTHS_INVALID, INTEREST_OUT_OF_RANGE }

sealed interface QuoteResult {
    data class Success(val quote: Quote) : QuoteResult
    data class Invalid(val errors: Map<QuoteField, QuoteError>) : QuoteResult
}

private fun String.toAmount(): Double? = trim().replace(',', '.').toDoubleOrNull()?.takeIf { it.isFinite() }

private fun roundMoney(amount: Double): Double = (amount * 100).roundToLong() / 100.0

/** Simulación referencial con cuotas iguales. El interés anual se reparte en doce meses. */
fun simulateQuote(input: QuoteInput): QuoteResult {
    val price = input.price.toAmount()?.takeIf { it > 0 }
    val initial = input.initial.toAmount()?.takeIf { it >= 0 }
    val months = input.months.trim().toIntOrNull()?.takeIf { it >= 1 }
    val annualPercent = input.annualPercent.toAmount()?.takeIf { it in 0.0..100.0 }

    val errors = buildMap {
        if (price == null) put(QuoteField.PRICE, QuoteError.PRICE_REQUIRED)
        if (initial == null) {
            put(QuoteField.INITIAL, QuoteError.INITIAL_REQUIRED)
        } else if (price != null && initial >= price) {
            put(QuoteField.INITIAL, QuoteError.INITIAL_TOO_HIGH)
        }
        if (months == null) put(QuoteField.MONTHS, QuoteError.MONTHS_INVALID)
        if (annualPercent == null) put(QuoteField.INTEREST, QuoteError.INTEREST_OUT_OF_RANGE)
    }
    if (price == null || initial == null || months == null || annualPercent == null || errors.isNotEmpty()) return QuoteResult.Invalid(errors)

    val financed = roundMoney(price - initial)
    val rate = annualPercent / 12 / 100
    val monthly = roundMoney(
        if (rate == 0.0) financed / months else financed * rate / -expm1(-months * ln1p(rate)),
    )
    // Sin interés se devuelve exactamente lo financiado: la cuota redondeada podría dejar céntimos de diferencia.
    val installmentsTotal = if (rate == 0.0) financed else roundMoney(monthly * months)

    return QuoteResult.Success(
        Quote(price, initial, monthly, financed, installmentsTotal, total = roundMoney(installmentsTotal + initial)),
    )
}
