package com.inmobiliaria.app_ariz.feature.payments.ui.portal

import com.inmobiliaria.app_ariz.core.common.AppError
import com.inmobiliaria.app_ariz.feature.payments.domain.model.PortalDocument
import com.inmobiliaria.app_ariz.feature.payments.domain.model.PortalState
import com.inmobiliaria.app_ariz.feature.payments.domain.model.VoucherTarget
import com.inmobiliaria.app_ariz.feature.payments.ui.PaymentsMessage

enum class LinkStep { DNI, CODE }

/** Vinculación de la cuenta con la ficha de cliente: primero el DNI y luego el código que llega al correo. */
data class LinkUiState(
    val step: LinkStep = LinkStep.DNI,
    val dni: String = "",
    val code: String = "",
    val isBusy: Boolean = false,
    val error: String? = null,
    /** Se está enviando el enlace de verificación del correo. */
    val isSendingVerification: Boolean = false,
)

data class PortalUiState(
    val isLoading: Boolean = true,
    val error: AppError? = null,
    val portal: PortalState? = null,
    val link: LinkUiState = LinkUiState(),
    /** PDF que se está descargando; bloquea solo su botón. */
    val downloading: PortalDocument? = null,
    val message: PaymentsMessage? = null,
)

sealed interface PortalAction {
    data object Retry : PortalAction
    data class DniChanged(val value: String) : PortalAction
    data class CodeChanged(val value: String) : PortalAction
    data object SendVerification : PortalAction
    data object RequestCode : PortalAction
    data object ConfirmCode : PortalAction
    data object ChangeDni : PortalAction
    data class SendVoucher(val target: VoucherTarget, val description: String) : PortalAction
    data class OpenDocument(val document: PortalDocument) : PortalAction
    data object MessageShown : PortalAction
}
