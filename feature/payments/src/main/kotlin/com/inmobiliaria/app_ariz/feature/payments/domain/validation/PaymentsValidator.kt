package com.inmobiliaria.app_ariz.feature.payments.domain.validation

/** Reglas puras de los formularios de pagos (las mismas del web y del backend). */
object PaymentsValidator {
    const val DniLength = 8
    const val LinkCodeLength = 6
    const val NoteMaxLength = 500

    fun isValidDni(value: String): Boolean = value.length == DniLength && value.all(Char::isDigit)

    fun isValidLinkCode(value: String): Boolean = value.length == LinkCodeLength && value.all(Char::isDigit)

    fun isValidNote(value: String): Boolean = value.trim().length <= NoteMaxLength
}
