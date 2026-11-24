package com.inmobiliaria.app_ariz.feature.payments.ui.membership

import com.inmobiliaria.app_ariz.core.common.AppError
import com.inmobiliaria.app_ariz.feature.payments.domain.model.ArizProgram
import com.inmobiliaria.app_ariz.feature.payments.domain.model.ClubPlan
import com.inmobiliaria.app_ariz.feature.payments.domain.model.MembershipOverview
import com.inmobiliaria.app_ariz.feature.payments.ui.PaymentsMessage

/** Solicitud que la persona está preparando: el programa, (en Club) el plan, el nombre del negocio y el comprobante. */
data class RequestDraft(
    val program: ArizProgram,
    val plan: ClubPlan? = null,
    val businessName: String = "",
    val imageUri: String? = null,
    val isSending: Boolean = false,
    val error: String? = null,
) {
    /** Los planes gratuitos de Club no piden comprobante. */
    val needsReceipt: Boolean get() = plan == null || plan.price > 0

    /** Hay algo que se perdería al salir. */
    val isDirty: Boolean get() = imageUri != null || businessName.isNotBlank()

    val canSend: Boolean
        get() = when (program) {
            ArizProgram.CLUB -> !needsReceipt || imageUri != null
            else -> businessName.isNotBlank() && imageUri != null
        }
}

data class MembershipUiState(
    val isLoading: Boolean = true,
    val error: AppError? = null,
    val overview: MembershipOverview? = null,
    val request: RequestDraft? = null,
    val message: PaymentsMessage? = null,
)

sealed interface MembershipAction {
    data object Retry : MembershipAction
    data class StartBusiness(val program: ArizProgram) : MembershipAction
    data class StartClub(val plan: ClubPlan) : MembershipAction
    data class BusinessNameChanged(val value: String) : MembershipAction
    data class ImageChosen(val uri: String) : MembershipAction
    data object Send : MembershipAction
    data object Dismiss : MembershipAction
    data object MessageShown : MembershipAction
}
