package com.inmobiliaria.app_ariz.feature.payments.domain.usecase

import com.inmobiliaria.app_ariz.core.common.AppError
import com.inmobiliaria.app_ariz.core.common.AppResult
import com.inmobiliaria.app_ariz.feature.payments.domain.model.ArizProgram
import com.inmobiliaria.app_ariz.feature.payments.domain.model.ClubPlan
import com.inmobiliaria.app_ariz.feature.payments.domain.model.MembershipOverview
import com.inmobiliaria.app_ariz.feature.payments.domain.repository.MembershipsRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import javax.inject.Inject

/**
 * Carga en paralelo los programas, las membresías de la persona y los planes de Club. Los programas y las
 * membresías son imprescindibles; si fallan los planes, solo se deja de ofrecer Club.
 */
class LoadMembershipsUseCase @Inject constructor(private val repository: MembershipsRepository) {
    suspend operator fun invoke(): AppResult<MembershipOverview> = coroutineScope {
        val offers = async { repository.offers() }
        val mine = async { repository.mine() }
        val plans = async { repository.clubPlans() }
        val offersResult = offers.await()
        val mineResult = mine.await()
        when {
            offersResult is AppResult.Failure -> offersResult
            mineResult is AppResult.Failure -> mineResult
            else -> AppResult.Success(
                MembershipOverview(
                    offers = (offersResult as AppResult.Success).data,
                    memberships = (mineResult as AppResult.Success).data,
                    clubPlans = (plans.await() as? AppResult.Success)?.data.orEmpty(),
                ),
            )
        }
    }
}

const val BusinessNameMin = 2
const val BusinessNameMax = 150

/** Solicita Business o Impulsa. Corta antes de subir la imagen si falta el nombre o el comprobante. */
class RequestBusinessMembershipUseCase @Inject constructor(private val repository: MembershipsRepository) {
    suspend operator fun invoke(program: ArizProgram, businessName: String, receiptUri: String?): AppResult<Unit> {
        val name = businessName.trim()
        return when {
            program == ArizProgram.CLUB -> AppResult.Failure(AppError.Validation("Usa la solicitud de ARIZ Club"))
            name.length < BusinessNameMin -> AppResult.Failure(AppError.Validation("Escribe el nombre de tu negocio"))
            name.length > BusinessNameMax -> AppResult.Failure(AppError.Validation("El nombre no puede pasar de $BusinessNameMax caracteres"))
            receiptUri.isNullOrBlank() -> AppResult.Failure(AppError.Validation("Adjunta el comprobante de tu pago"))
            else -> repository.requestBusiness(program, name, receiptUri)
        }
    }
}

/** Solicita un plan de Club: los planes con precio piden comprobante; los gratuitos, no. */
class RequestClubMembershipUseCase @Inject constructor(private val repository: MembershipsRepository) {
    suspend operator fun invoke(plan: ClubPlan, receiptUri: String?): AppResult<Unit> = when {
        plan.price > 0 && receiptUri.isNullOrBlank() -> AppResult.Failure(AppError.Validation("Adjunta el comprobante de tu pago"))
        else -> repository.requestClub(plan.id, receiptUri.takeIf { plan.price > 0 })
    }
}
