package com.inmobiliaria.app_ariz.feature.payments.domain.model

/** Estado de un pago registrado en el CRM (`pagado` / `pendiente`). */
enum class PaymentStatus { PAID, PENDING, OTHER }

/** Estado de una revisión del personal (boletas, proformas y comprobantes). */
enum class ReviewStatus { PENDING, APPROVED, REJECTED, OTHER }

/** Última boleta que el cliente envió para un pago. */
data class VoucherSubmission(val status: ReviewStatus, val rejectionReason: String?)

/** La siguiente cuota por pagar: el cliente puede enviar su boleta directamente sobre ella. */
data class OpenInstallment(val id: Int, val number: Int, val amount: Double, val dueDate: String)

data class Sale(
    val id: Int,
    val project: String,
    val lot: String,
    val saleDate: String,
    val price: Double,
    val installmentsCount: Int,
    val installmentsPaid: Int,
    val installmentAmount: Double,
    val nextInstallment: OpenInstallment?,
)

data class Payment(
    val id: Int,
    val project: String,
    val lot: String,
    /** Clave del CRM (`reserva`, `adelanto`, `cuota_inicial`, `cuota`...); la pantalla la traduce. */
    val type: String,
    val amount: Double,
    val dueDate: String?,
    val paidAt: String?,
    val status: PaymentStatus,
    val statusLabel: String,
    val submission: VoucherSubmission?,
    /** El pago está confirmado y tiene recibo de caja para descargar. */
    val receiptAvailable: Boolean,
)

data class Quote(
    val id: Int,
    val project: String,
    val lot: String,
    val createdAt: String,
    val price: Double,
    val reviewStatus: ReviewStatus,
)

/** Lo que responde el portal del cliente: aún no vinculado, caído, o con su información. */
sealed interface PortalState {
    data class NotLinked(val emailVerified: Boolean) : PortalState

    data object Unavailable : PortalState

    data class Ready(
        val holder: String,
        val sales: List<Sale>,
        val payments: List<Payment>,
        val quotes: List<Quote>,
    ) : PortalState
}

enum class PartnerStatus { PENDING, ACTIVE, INACTIVE }

data class PartnerProof(
    val status: ReviewStatus,
    val createdAt: String,
    val rejectionReason: String?,
    val monthsGranted: Int?,
)

/** Una empresa aliada del usuario (ARIZ Business / Impulsa) con su vigencia y su último comprobante. */
data class PartnerPayment(
    val id: String,
    val serviceSlug: String,
    val businessName: String,
    val status: PartnerStatus,
    /** Último día de vigencia (`yyyy-MM-dd`); nulo si todavía no se activó. */
    val paidUntil: String?,
    val proof: PartnerProof?,
    /** Falso mientras haya un comprobante en revisión. */
    val canSubmit: Boolean,
)

/** A qué se envía una boleta o un comprobante. */
sealed interface VoucherTarget {
    data class Payment(val id: Int) : VoucherTarget

    data class Installment(val id: Int) : VoucherTarget

    data class Partner(val id: String) : VoucherTarget
}

/** Documento PDF que el portal genera para el cliente. */
sealed interface PortalDocument {
    data class Receipt(val paymentId: Int) : PortalDocument

    data class Quote(val quoteId: Int) : PortalDocument
}
