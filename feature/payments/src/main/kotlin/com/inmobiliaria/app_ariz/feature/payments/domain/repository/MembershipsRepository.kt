package com.inmobiliaria.app_ariz.feature.payments.domain.repository

import com.inmobiliaria.app_ariz.core.common.AppResult
import com.inmobiliaria.app_ariz.feature.payments.domain.model.ArizMembership
import com.inmobiliaria.app_ariz.feature.payments.domain.model.ArizProgram
import com.inmobiliaria.app_ariz.feature.payments.domain.model.ClubPlan
import com.inmobiliaria.app_ariz.feature.payments.domain.model.ProgramOffer

/** Membresías ARIZ del usuario con sesión (Club, Business e Impulsa). */
interface MembershipsRepository {
    suspend fun offers(): AppResult<List<ProgramOffer>>

    suspend fun mine(): AppResult<List<ArizMembership>>

    suspend fun clubPlans(): AppResult<List<ClubPlan>>

    /** Solicita Business o Impulsa con el comprobante de [receiptUri] (la imagen se sube antes de pedir). */
    suspend fun requestBusiness(program: ArizProgram, businessName: String, receiptUri: String): AppResult<Unit>

    /** Solicita un plan de Club. [receiptUri] es nulo solo en los planes gratuitos. */
    suspend fun requestClub(planId: String, receiptUri: String?): AppResult<Unit>
}
