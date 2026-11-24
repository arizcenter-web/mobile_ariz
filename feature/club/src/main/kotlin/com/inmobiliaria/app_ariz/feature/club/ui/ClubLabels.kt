package com.inmobiliaria.app_ariz.feature.club.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.inmobiliaria.app_ariz.feature.club.R
import com.inmobiliaria.app_ariz.feature.club.domain.model.MaritalStatus
import com.inmobiliaria.app_ariz.feature.club.domain.model.PurchaseType

/** Color de un plan escrito como `#RRGGBB` por el equipo; si no se puede leer, se usa [fallback]. */
internal fun planColor(hex: String, fallback: Color): Color = parseHexColor(hex) ?: fallback

/** `#RGB`, `#RRGGBB` o `#AARRGGBB` a color; `null` si no es un valor válido. */
internal fun parseHexColor(hex: String): Color? {
    val digits = hex.trim().removePrefix("#")
    if (digits.any { !it.isDigit() && it.lowercaseChar() !in 'a'..'f' }) return null
    val argb = when (digits.length) {
        3 -> digits.map { "$it$it" }.joinToString("").toLongOrNull(16)?.let { 0xFF000000 or it }
        6 -> digits.toLongOrNull(16)?.let { 0xFF000000 or it }
        8 -> digits.toLongOrNull(16)
        else -> null
    } ?: return null
    return Color(argb.toInt())
}

/** "Anual", "Trimestral"... o "N meses" si la duración no tiene nombre propio. */
@Composable
internal fun durationLabel(months: Int): String = when (months) {
    1 -> stringResource(R.string.club_dur_1)
    2 -> stringResource(R.string.club_dur_2)
    3 -> stringResource(R.string.club_dur_3)
    6 -> stringResource(R.string.club_dur_6)
    12 -> stringResource(R.string.club_dur_12)
    24 -> stringResource(R.string.club_dur_24)
    else -> stringResource(R.string.club_dur_n, months)
}

@Composable
internal fun maritalLabel(status: MaritalStatus?): String = stringResource(
    when (status) {
        null -> R.string.club_select
        MaritalStatus.SINGLE -> R.string.club_marital_single
        MaritalStatus.MARRIED -> R.string.club_marital_married
        MaritalStatus.COHABITING -> R.string.club_marital_cohabiting
        MaritalStatus.DIVORCED -> R.string.club_marital_divorced
        MaritalStatus.WIDOWED -> R.string.club_marital_widowed
    },
)

@Composable
internal fun purchaseTypeLabel(type: PurchaseType?): String = stringResource(
    when (type) {
        null -> R.string.club_select
        PurchaseType.LOT -> R.string.club_purchase_lot
        PurchaseType.APARTMENT -> R.string.club_purchase_apartment
    },
)
