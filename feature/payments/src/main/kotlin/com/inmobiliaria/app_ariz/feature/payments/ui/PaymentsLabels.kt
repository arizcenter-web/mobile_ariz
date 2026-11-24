package com.inmobiliaria.app_ariz.feature.payments.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.inmobiliaria.app_ariz.core.designsystem.theme.ArizColors
import com.inmobiliaria.app_ariz.feature.payments.R
import com.inmobiliaria.app_ariz.feature.payments.domain.model.ArizProgram
import com.inmobiliaria.app_ariz.feature.payments.domain.model.PartnerStatus
import com.inmobiliaria.app_ariz.feature.payments.domain.model.ReviewStatus

/** Texto de un concepto de pago del CRM (`reserva`, `cuota_inicial`...); si no se conoce, se muestra legible. */
@Composable
fun paymentTypeLabel(type: String): String = when (type) {
    "reserva" -> stringResource(R.string.pay_type_reservation)
    "adelanto" -> stringResource(R.string.pay_type_advance)
    "cuota_inicial" -> stringResource(R.string.pay_type_down_payment)
    "cuota" -> stringResource(R.string.pay_type_installment)
    else -> type.replace('_', ' ').replaceFirstChar { it.uppercase() }
}

@Composable
fun reviewLabel(status: ReviewStatus): String = when (status) {
    ReviewStatus.PENDING -> stringResource(R.string.pay_review_pending)
    ReviewStatus.APPROVED -> stringResource(R.string.pay_review_approved)
    ReviewStatus.REJECTED -> stringResource(R.string.pay_review_rejected)
    ReviewStatus.OTHER -> stringResource(R.string.pay_review_other)
}

fun reviewColor(status: ReviewStatus): Color = when (status) {
    ReviewStatus.PENDING -> ArizColors.Warning
    ReviewStatus.APPROVED -> ArizColors.Success
    ReviewStatus.REJECTED -> ArizColors.Error
    ReviewStatus.OTHER -> ArizColors.Muted
}

@Composable
fun partnerStatusLabel(status: PartnerStatus): String = when (status) {
    PartnerStatus.PENDING -> stringResource(R.string.pay_partner_pending)
    PartnerStatus.ACTIVE -> stringResource(R.string.pay_partner_active)
    PartnerStatus.INACTIVE -> stringResource(R.string.pay_partner_inactive)
}

fun partnerStatusColor(status: PartnerStatus): Color = when (status) {
    PartnerStatus.PENDING -> ArizColors.Warning
    PartnerStatus.ACTIVE -> ArizColors.Success
    PartnerStatus.INACTIVE -> ArizColors.Muted
}

/** Programa aliado (`business`, `impulsa`) con el nombre que ve el usuario. */
@Composable
fun serviceLabel(slug: String): String = when (slug) {
    "business" -> stringResource(R.string.pay_service_business)
    "impulsa" -> stringResource(R.string.pay_service_impulsa)
    else -> slug
}

@Composable
fun programLabel(program: ArizProgram): String = stringResource(
    when (program) {
        ArizProgram.CLUB -> R.string.pay_service_club
        ArizProgram.BUSINESS -> R.string.pay_service_business
        ArizProgram.IMPULSA -> R.string.pay_service_impulsa
    },
)
