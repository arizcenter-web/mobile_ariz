package com.inmobiliaria.app_ariz.core.common

/** Datos para pagar a ARIZ por Yape, Plin o transferencia. Los textos vacíos son datos que no se configuraron. */
data class PaymentInstructions(
    val yapePlinNumber: String,
    val bankName: String,
    val bankAccount: String,
    val bankCci: String,
    val accountHolder: String,
) {
    /** Hay al menos un medio de pago real: el celular de Yape/Plin o la cuenta bancaria. */
    val isConfigured: Boolean get() = yapePlinNumber.isNotBlank() || bankAccount.isNotBlank()

    companion object {
        /** La cuenta configurada al compilar la app (ver `core/common/build.gradle.kts`). */
        val Current = PaymentInstructions(
            yapePlinNumber = BuildConfig.PAYMENT_YAPE_PLIN.trim(),
            bankName = BuildConfig.PAYMENT_BANK_NAME.trim(),
            bankAccount = BuildConfig.PAYMENT_BANK_ACCOUNT.trim(),
            bankCci = BuildConfig.PAYMENT_BANK_CCI.trim(),
            accountHolder = BuildConfig.PAYMENT_ACCOUNT_HOLDER.trim(),
        )
    }
}
