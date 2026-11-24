package com.inmobiliaria.app_ariz.feature.club.ui

import com.inmobiliaria.app_ariz.core.common.AppError
import com.inmobiliaria.app_ariz.feature.club.domain.model.ArizProject
import com.inmobiliaria.app_ariz.feature.club.domain.model.ClubAccount
import com.inmobiliaria.app_ariz.feature.club.domain.model.ClubOverview
import com.inmobiliaria.app_ariz.feature.club.domain.model.ClubPlan
import com.inmobiliaria.app_ariz.feature.club.domain.model.SubscriptionDraft
import com.inmobiliaria.app_ariz.feature.club.domain.validation.ClubField
import com.inmobiliaria.app_ariz.feature.club.domain.validation.ClubFieldError

/** Formulario de solicitud abierto: el plan, lo escrito, los errores por campo y el envío. */
data class ClubFormState(
    val plan: ClubPlan,
    val draft: SubscriptionDraft,
    val errors: Map<ClubField, ClubFieldError> = emptyMap(),
    val isSending: Boolean = false,
    val error: String? = null,
) {
    /** Hay algo que se perdería al salir: cualquier dato distinto de lo que ya venía precargado. */
    fun isDirty(prefilled: SubscriptionDraft): Boolean = draft != prefilled
}

data class ClubUiState(
    val isLoading: Boolean = true,
    val error: AppError? = null,
    val overview: ClubOverview? = null,
    val account: ClubAccount? = null,
    val form: ClubFormState? = null,
    /** Proyectos de ARIZ para declarar la compra; se piden al abrir el formulario. */
    val projects: List<ArizProject> = emptyList(),
    /** Nombre del plan recién solicitado, para el aviso de "Envío exitoso". */
    val submittedPlan: String? = null,
)

sealed interface ClubAction {
    data object Retry : ClubAction
    data class Request(val plan: ClubPlan) : ClubAction
    data class FormChanged(val change: (SubscriptionDraft) -> SubscriptionDraft) : ClubAction
    data object Submit : ClubAction
    data object DismissForm : ClubAction
    data object SubmittedAcknowledged : ClubAction
}
