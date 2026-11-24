package com.inmobiliaria.app_ariz.feature.payments.ui.businesses

import com.inmobiliaria.app_ariz.core.common.AppError
import com.inmobiliaria.app_ariz.feature.payments.domain.model.PartnerPayment
import com.inmobiliaria.app_ariz.feature.payments.domain.model.VoucherTarget
import com.inmobiliaria.app_ariz.feature.payments.ui.PaymentsMessage

data class BusinessesUiState(
    val isLoading: Boolean = true,
    val error: AppError? = null,
    val partners: List<PartnerPayment> = emptyList(),
    val message: PaymentsMessage? = null,
)

sealed interface BusinessesAction {
    data object Retry : BusinessesAction
    data class SendProof(val target: VoucherTarget.Partner, val description: String) : BusinessesAction
    data object MessageShown : BusinessesAction
}
