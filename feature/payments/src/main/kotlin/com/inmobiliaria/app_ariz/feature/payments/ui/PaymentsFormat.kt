package com.inmobiliaria.app_ariz.feature.payments.ui

import java.text.NumberFormat
import java.util.Locale

private val peru = Locale("es", "PE")

/** Importe en soles, como el web (`S/ 1,250.00`). */
fun formatMoney(amount: Double): String = NumberFormat.getCurrencyInstance(peru).format(amount)
