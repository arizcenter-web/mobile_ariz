package com.inmobiliaria.app_ariz.feature.payments.data.remote.dto

import kotlinx.serialization.Serializable

/** `GET /portal/overview`: el estado decide qué otros campos vienen (ver `PortalState` del web). */
@Serializable
internal data class PortalOverviewDto(
    val status: String = "",
    val emailVerified: Boolean = false,
    val holder: String = "",
    val sales: List<SaleDto> = emptyList(),
    val payments: List<PaymentDto> = emptyList(),
    val quotes: List<QuoteDto> = emptyList(),
)

@Serializable
internal data class InstallmentDto(val status: String = "")

@Serializable
internal data class OpenInstallmentDto(
    val installmentId: Int,
    val number: Int,
    val amount: Double,
    val dueDate: String,
)

@Serializable
internal data class SaleDto(
    val id: Int,
    val project: String = "",
    val lot: String = "",
    val saleDate: String = "",
    val price: Double = 0.0,
    val installmentsCount: Int = 0,
    val installmentAmount: Double = 0.0,
    val installments: List<InstallmentDto> = emptyList(),
    val nextInstallment: OpenInstallmentDto? = null,
)

@Serializable
internal data class SubmissionDto(
    val status: String = "",
    val rejectionReason: String? = null,
)

@Serializable
internal data class PaymentDto(
    val id: Int,
    val project: String = "",
    val lot: String = "",
    val type: String = "",
    val amount: Double = 0.0,
    val dueDate: String? = null,
    val paidAt: String? = null,
    val status: String = "",
    val submission: SubmissionDto? = null,
    val receiptAvailable: Boolean = false,
)

@Serializable
internal data class QuoteDto(
    val id: Int,
    val project: String = "",
    val lot: String = "",
    val createdAt: String = "",
    val price: Double = 0.0,
    val reviewStatus: String = "",
)

@Serializable
internal data class LinkCodeRequest(val dni: String)

@Serializable
internal data class LinkConfirmRequest(val code: String)

@Serializable
internal data class PartnerProofDto(
    val status: String = "",
    val createdAt: String = "",
    val rejectionReason: String? = null,
    val monthsGranted: Int? = null,
)

@Serializable
internal data class PartnerPaymentDto(
    val id: String,
    val serviceSlug: String = "",
    val businessName: String = "",
    val status: String = "",
    val paidUntil: String? = null,
    val proof: PartnerProofDto? = null,
    val canSubmit: Boolean = true,
)
