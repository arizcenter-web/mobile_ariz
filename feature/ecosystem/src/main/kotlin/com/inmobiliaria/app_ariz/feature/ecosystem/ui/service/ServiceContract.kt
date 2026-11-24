package com.inmobiliaria.app_ariz.feature.ecosystem.ui.service

import com.inmobiliaria.app_ariz.core.common.AppError
import com.inmobiliaria.app_ariz.feature.ecosystem.domain.model.Account
import com.inmobiliaria.app_ariz.feature.ecosystem.domain.model.EcosystemService
import com.inmobiliaria.app_ariz.feature.ecosystem.domain.model.MyPartner
import com.inmobiliaria.app_ariz.feature.ecosystem.domain.model.PartnerDraft
import com.inmobiliaria.app_ariz.feature.ecosystem.domain.model.PublicPartner
import com.inmobiliaria.app_ariz.feature.ecosystem.domain.validation.PartnerField
import com.inmobiliaria.app_ariz.feature.ecosystem.domain.validation.PartnerFieldError

/** Formulario "Suscribir mi negocio" abierto: lo escrito, los errores por campo y el envío. */
data class PartnerFormState(
    val draft: PartnerDraft,
    val errors: Map<PartnerField, PartnerFieldError> = emptyMap(),
    val isSending: Boolean = false,
    val error: String? = null,
) {
    /** Hay algo que se perdería al salir: cualquier dato que la persona haya escrito o elegido (el contacto precargado no cuenta). */
    fun isDirty(prefilled: PartnerDraft): Boolean = draft != prefilled
}

/** Aviso de una sola vez tras una acción. */
sealed interface ServiceMessage {
    data object PartnerSent : ServiceMessage
}

data class ServiceUiState(
    /** `null` si el enlace trae un servicio que no existe. */
    val service: EcosystemService? = null,
    val isLoading: Boolean = true,
    val error: AppError? = null,
    val partners: List<PublicPartner> = emptyList(),
    val mine: List<MyPartner> = emptyList(),
    val account: Account? = null,
    val form: PartnerFormState? = null,
    val message: ServiceMessage? = null,
)

sealed interface ServiceAction {
    data object Retry : ServiceAction
    data object OpenForm : ServiceAction
    data class FormChanged(val change: (PartnerDraft) -> PartnerDraft) : ServiceAction
    data object Submit : ServiceAction
    data object DismissForm : ServiceAction
    data object MessageShown : ServiceAction
}
