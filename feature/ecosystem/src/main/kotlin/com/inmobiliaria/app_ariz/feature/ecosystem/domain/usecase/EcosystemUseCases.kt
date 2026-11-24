package com.inmobiliaria.app_ariz.feature.ecosystem.domain.usecase

import com.inmobiliaria.app_ariz.core.common.AppError
import com.inmobiliaria.app_ariz.core.common.AppResult
import com.inmobiliaria.app_ariz.core.session.SessionManager
import com.inmobiliaria.app_ariz.core.session.SessionState
import com.inmobiliaria.app_ariz.feature.ecosystem.domain.model.Account
import com.inmobiliaria.app_ariz.feature.ecosystem.domain.model.PartnerDraft
import com.inmobiliaria.app_ariz.feature.ecosystem.domain.model.ServicePartners
import com.inmobiliaria.app_ariz.feature.ecosystem.domain.repository.EcosystemRepository
import com.inmobiliaria.app_ariz.feature.ecosystem.domain.validation.PartnerFormValidator
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/** Quién tiene la sesión (o `null`): precarga el contacto de la empresa y decide si se pueden pedir sus solicitudes. */
class ObserveAccountUseCase @Inject constructor(private val sessionManager: SessionManager) {
    operator fun invoke(): Flow<Account?> = sessionManager.state.map { session ->
        (session as? SessionState.SignedIn)?.let { Account(name = it.user.name, email = it.user.email) }
    }
}

/**
 * Las empresas visibles del servicio y, con sesión, las solicitudes de la persona en él. Las empresas son
 * imprescindibles; si fallan las solicitudes propias, se muestran vacías.
 */
class LoadServicePartnersUseCase @Inject constructor(private val repository: EcosystemRepository) {
    suspend operator fun invoke(serviceSlug: String, signedIn: Boolean): AppResult<ServicePartners> = coroutineScope {
        val partners = async { repository.publicPartners(serviceSlug) }
        val mine = async { if (signedIn) repository.myPartners() else AppResult.Success(emptyList()) }
        when (val result = partners.await()) {
            is AppResult.Failure -> result
            is AppResult.Success -> AppResult.Success(
                ServicePartners(
                    partners = result.data,
                    mine = (mine.await() as? AppResult.Success)?.data.orEmpty().filter { it.serviceSlug == serviceSlug },
                ),
            )
        }
    }
}

/** Envía la solicitud. Vuelve a validar por seguridad: el servidor tiene la última palabra. */
class CreatePartnerUseCase @Inject constructor(private val repository: EcosystemRepository) {
    suspend operator fun invoke(serviceSlug: String, draft: PartnerDraft): AppResult<Unit> =
        if (PartnerFormValidator.validate(draft).isNotEmpty()) AppResult.Failure(AppError.Validation("Revisa los datos del formulario"))
        else repository.create(serviceSlug, draft)
}
