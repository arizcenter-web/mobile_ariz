package com.inmobiliaria.app_ariz.core.common

import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

private val peru = Locale("es", "PE")

/**
 * Fecha corta (`21 ene 2027`). Acepta `yyyy-MM-dd` o una fecha ISO completa: solo se lee el día, para que la zona
 * horaria no lo retroceda. Devuelve "—" si no hay fecha o no se puede leer.
 */
fun formatDay(value: String?): String {
    val day = value?.take(10)?.takeIf { it.length == 10 } ?: return "—"
    return runCatching {
        val parsed = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }.parse(day)
        SimpleDateFormat("dd MMM yyyy", peru).format(parsed!!).replace(".", "")
    }.getOrDefault("—")
}

/** Hoy en Lima (`yyyy-MM-dd`): las vigencias se cuentan por día peruano, no por el de la zona del teléfono. */
fun todayLima(nowMillis: Long = System.currentTimeMillis()): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = TimeZone.getTimeZone("America/Lima") }.format(nowMillis)
