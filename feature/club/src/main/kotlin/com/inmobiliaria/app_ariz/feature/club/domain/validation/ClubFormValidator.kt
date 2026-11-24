package com.inmobiliaria.app_ariz.feature.club.domain.validation

import com.inmobiliaria.app_ariz.feature.club.domain.model.PurchaseType
import com.inmobiliaria.app_ariz.feature.club.domain.model.SubscriptionDraft

enum class ClubField {
    FULL_NAME, EMAIL, DNI, PHONE, BIRTH_DATE, MARITAL_STATUS, ADDRESS, REGION, PROVINCE, DISTRICT,
    PURCHASE_TYPE, PURCHASE_PROJECT, PURCHASE_BLOCK, PURCHASE_REFERENCE, PURCHASE_PRICE, TERMS,
}

/** Qué está mal; la pantalla lo traduce a texto con `strings.xml`. */
enum class ClubFieldError { REQUIRED, INVALID_EMAIL, INVALID_DNI, INVALID_PHONE, INVALID_DATE, FUTURE_DATE, INVALID_PRICE, TERMS_REQUIRED }

/** Reglas puras de la solicitud, las mismas del web (`subscription-form.ts`) y del backend. */
object ClubFormValidator {
    const val AddressMax = 300
    private val Email = Regex("""^[^\s@]+@[^\s@]+\.[^\s@]+$""")
    private val IsoDate = Regex("""^(\d{4})-(\d{2})-(\d{2})$""")

    /** [today] es el día de hoy en `yyyy-MM-dd`; se compara como texto (el formato ordena igual que las fechas). */
    fun validate(draft: SubscriptionDraft, today: String): Map<ClubField, ClubFieldError> = buildMap {
        if (draft.fullName.isBlank()) put(ClubField.FULL_NAME, ClubFieldError.REQUIRED)
        if (!Email.matches(draft.email.trim())) put(ClubField.EMAIL, ClubFieldError.INVALID_EMAIL)
        if (!isDigits(draft.dni, 8)) put(ClubField.DNI, ClubFieldError.INVALID_DNI)
        if (!isDigits(draft.phone, 9)) put(ClubField.PHONE, ClubFieldError.INVALID_PHONE)
        birthDateError(draft.birthDate, today)?.let { put(ClubField.BIRTH_DATE, it) }
        if (draft.maritalStatus == null) put(ClubField.MARITAL_STATUS, ClubFieldError.REQUIRED)
        if (draft.address.isBlank()) put(ClubField.ADDRESS, ClubFieldError.REQUIRED)
        if (draft.region.isBlank()) put(ClubField.REGION, ClubFieldError.REQUIRED)
        if (draft.province.isBlank()) put(ClubField.PROVINCE, ClubFieldError.REQUIRED)
        if (draft.district.isBlank()) put(ClubField.DISTRICT, ClubFieldError.REQUIRED)

        if (draft.isClient) {
            if (draft.purchaseType == null) put(ClubField.PURCHASE_TYPE, ClubFieldError.REQUIRED)
            if (draft.purchaseProjectId.isBlank()) put(ClubField.PURCHASE_PROJECT, ClubFieldError.REQUIRED)
            if (draft.purchaseType == PurchaseType.LOT && draft.purchaseBlock.isBlank()) put(ClubField.PURCHASE_BLOCK, ClubFieldError.REQUIRED)
            if (draft.purchaseReference.isBlank()) put(ClubField.PURCHASE_REFERENCE, ClubFieldError.REQUIRED)
            if ((draft.purchasePrice.toDoubleOrNull() ?: 0.0) <= 0.0) put(ClubField.PURCHASE_PRICE, ClubFieldError.INVALID_PRICE)
        }
        if (!draft.acceptTerms) put(ClubField.TERMS, ClubFieldError.TERMS_REQUIRED)
    }

    private fun birthDateError(value: String, today: String): ClubFieldError? {
        if (value.isBlank()) return ClubFieldError.REQUIRED
        val match = IsoDate.matchEntire(value) ?: return ClubFieldError.INVALID_DATE
        val (year, month, day) = match.destructured
        if (year.toInt() < MinYear || month.toInt() !in 1..12 || day.toInt() !in 1..daysIn(year.toInt(), month.toInt())) return ClubFieldError.INVALID_DATE
        return if (value > today) ClubFieldError.FUTURE_DATE else null
    }

    private fun daysIn(year: Int, month: Int): Int = when (month) {
        2 -> if (year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)) 29 else 28
        4, 6, 9, 11 -> 30
        else -> 31
    }

    private fun isDigits(value: String, length: Int) = value.length == length && value.all(Char::isDigit)

    private const val MinYear = 1900
}
