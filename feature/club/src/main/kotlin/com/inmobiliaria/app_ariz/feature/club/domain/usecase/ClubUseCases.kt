package com.inmobiliaria.app_ariz.feature.club.domain.usecase

import com.inmobiliaria.app_ariz.core.common.AppError
import com.inmobiliaria.app_ariz.core.common.AppResult
import com.inmobiliaria.app_ariz.core.common.todayLima
import com.inmobiliaria.app_ariz.core.session.SessionManager
import com.inmobiliaria.app_ariz.core.session.SessionState
import com.inmobiliaria.app_ariz.feature.club.domain.model.ArizProject
import com.inmobiliaria.app_ariz.feature.club.domain.model.ClubAccount
import com.inmobiliaria.app_ariz.feature.club.domain.model.ClubOverview
import com.inmobiliaria.app_ariz.feature.club.domain.model.ClubPlan
import com.inmobiliaria.app_ariz.feature.club.domain.model.SubscriptionDraft
import com.inmobiliaria.app_ariz.feature.club.domain.repository.ClubRepository
import com.inmobiliaria.app_ariz.feature.club.domain.validation.ClubFormValidator
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/** Quién tiene la sesión (o `null`): precarga el formulario y decide si se piden las solicitudes propias. */
class ObserveClubAccountUseCase @Inject constructor(private val sessionManager: SessionManager) {
    operator fun invoke(): Flow<ClubAccount?> = sessionManager.state.map { session ->
        (session as? SessionState.SignedIn)?.let { ClubAccount(name = it.user.name, email = it.user.email) }
    }
}

/** Los planes (imprescindibles) y, con sesión, las solicitudes de la persona (si fallan, se muestran vacías). */
class LoadClubUseCase @Inject constructor(private val repository: ClubRepository) {
    suspend operator fun invoke(signedIn: Boolean): AppResult<ClubOverview> = coroutineScope {
        val plans = async { repository.plans() }
        val mine = async { if (signedIn) repository.mine() else AppResult.Success(emptyList()) }
        when (val result = plans.await()) {
            is AppResult.Failure -> result
            is AppResult.Success -> AppResult.Success(ClubOverview(result.data, (mine.await() as? AppResult.Success)?.data.orEmpty()))
        }
    }
}

class LoadArizProjectsUseCase @Inject constructor(private val repository: ClubRepository) {
    suspend operator fun invoke(): AppResult<List<ArizProject>> = repository.arizProjects()
}

/** Envía la solicitud. Vuelve a validar por seguridad: el servidor tiene la última palabra. */
class RequestClubUseCase @Inject constructor(private val repository: ClubRepository) {
    suspend operator fun invoke(plan: ClubPlan, draft: SubscriptionDraft): AppResult<Unit> =
        if (ClubFormValidator.validate(draft, todayLima()).isNotEmpty()) AppResult.Failure(AppError.Validation("Revisa los datos del formulario"))
        else repository.request(plan.id, draft)
}
