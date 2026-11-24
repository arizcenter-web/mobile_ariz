package com.inmobiliaria.app_ariz.feature.payments.data.mapper

import com.inmobiliaria.app_ariz.feature.payments.data.remote.dto.OpenInstallmentDto
import com.inmobiliaria.app_ariz.feature.payments.data.remote.dto.PartnerPaymentDto
import com.inmobiliaria.app_ariz.feature.payments.data.remote.dto.PartnerProofDto
import com.inmobiliaria.app_ariz.feature.payments.data.remote.dto.PaymentDto
import com.inmobiliaria.app_ariz.feature.payments.data.remote.dto.PortalOverviewDto
import com.inmobiliaria.app_ariz.feature.payments.data.remote.dto.QuoteDto
import com.inmobiliaria.app_ariz.feature.payments.data.remote.dto.SaleDto
import com.inmobiliaria.app_ariz.feature.payments.data.remote.dto.SubmissionDto
import com.inmobiliaria.app_ariz.feature.payments.domain.model.OpenInstallment
import com.inmobiliaria.app_ariz.feature.payments.domain.model.PartnerPayment
import com.inmobiliaria.app_ariz.feature.payments.domain.model.PartnerProof
import com.inmobiliaria.app_ariz.feature.payments.domain.model.PartnerStatus
import com.inmobiliaria.app_ariz.feature.payments.domain.model.Payment
import com.inmobiliaria.app_ariz.feature.payments.domain.model.PaymentStatus
import com.inmobiliaria.app_ariz.feature.payments.domain.model.PortalState
import com.inmobiliaria.app_ariz.feature.payments.domain.model.Quote
import com.inmobiliaria.app_ariz.feature.payments.domain.model.ReviewStatus
import com.inmobiliaria.app_ariz.feature.payments.domain.model.Sale
import com.inmobiliaria.app_ariz.feature.payments.domain.model.VoucherSubmission

private const val Paid = "pagado"

internal fun PortalOverviewDto.toDomain(): PortalState = when (status) {
    "READY" -> PortalState.Ready(
        holder = holder,
        sales = sales.map { it.toDomain() },
        payments = payments.map { it.toDomain() },
        quotes = quotes.map { it.toDomain() },
    )
    "NOT_LINKED" -> PortalState.NotLinked(emailVerified)
    else -> PortalState.Unavailable
}

private fun SaleDto.toDomain() = Sale(
    id = id,
    project = project,
    lot = lot,
    saleDate = saleDate,
    price = price,
    installmentsCount = installmentsCount,
    installmentsPaid = installments.count { it.status == Paid },
    installmentAmount = installmentAmount,
    nextInstallment = nextInstallment?.toDomain(),
)

private fun OpenInstallmentDto.toDomain() = OpenInstallment(id = installmentId, number = number, amount = amount, dueDate = dueDate)

private fun PaymentDto.toDomain() = Payment(
    id = id,
    project = project,
    lot = lot,
    type = type,
    amount = amount,
    dueDate = dueDate,
    paidAt = paidAt,
    status = when (status) {
        Paid -> PaymentStatus.PAID
        "pendiente" -> PaymentStatus.PENDING
        else -> PaymentStatus.OTHER
    },
    statusLabel = status,
    submission = submission?.toDomain(),
    receiptAvailable = receiptAvailable,
)

private fun SubmissionDto.toDomain() = VoucherSubmission(status = reviewStatusOf(status), rejectionReason = rejectionReason)

private fun QuoteDto.toDomain() = Quote(
    id = id,
    project = project,
    lot = lot,
    createdAt = createdAt,
    price = price,
    reviewStatus = reviewStatusOf(reviewStatus),
)

/** El CRM usa `pendiente` / `aprobada` / `rechazada`; los comprobantes de aliadas, `PENDING` / `APPROVED` / `REJECTED`. */
private fun reviewStatusOf(raw: String): ReviewStatus = when (raw.lowercase()) {
    "pendiente", "pending" -> ReviewStatus.PENDING
    "aprobada", "approved" -> ReviewStatus.APPROVED
    "rechazada", "rejected" -> ReviewStatus.REJECTED
    else -> ReviewStatus.OTHER
}

internal fun PartnerPaymentDto.toDomain() = PartnerPayment(
    id = id,
    serviceSlug = serviceSlug,
    businessName = businessName,
    status = when (status) {
        "ACTIVE" -> PartnerStatus.ACTIVE
        "INACTIVE" -> PartnerStatus.INACTIVE
        else -> PartnerStatus.PENDING
    },
    paidUntil = paidUntil?.take(10),
    proof = proof?.toDomain(),
    canSubmit = canSubmit,
)

private fun PartnerProofDto.toDomain() = PartnerProof(
    status = reviewStatusOf(status),
    createdAt = createdAt,
    rejectionReason = rejectionReason,
    monthsGranted = monthsGranted,
)
