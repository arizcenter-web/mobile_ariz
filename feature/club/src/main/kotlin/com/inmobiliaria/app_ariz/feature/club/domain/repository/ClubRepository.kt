package com.inmobiliaria.app_ariz.feature.club.domain.repository

import com.inmobiliaria.app_ariz.core.common.AppResult
import com.inmobiliaria.app_ariz.feature.club.domain.model.ArizProject
import com.inmobiliaria.app_ariz.feature.club.domain.model.ClubPlan
import com.inmobiliaria.app_ariz.feature.club.domain.model.MyClubMembership
import com.inmobiliaria.app_ariz.feature.club.domain.model.SubscriptionDraft

/** Membresías vitalicias de ARIZ Club (`club-memberships` en el backend). */
interface ClubRepository {
    /** Tipos de membresía activos. Es público: no pide sesión. */
    suspend fun plans(): AppResult<List<ClubPlan>>

    /** Solicitudes abiertas de la persona con sesión. */
    suspend fun mine(): AppResult<List<MyClubMembership>>

    /** Proyectos de ARIZ (lotizaciones y departamentos) para declarar la compra. */
    suspend fun arizProjects(): AppResult<List<ArizProject>>

    suspend fun request(planId: String, draft: SubscriptionDraft): AppResult<Unit>
}
