package com.inmobiliaria.app_ariz.feature.club.data.repository

import com.inmobiliaria.app_ariz.core.catalog.domain.CatalogRepository
import com.inmobiliaria.app_ariz.core.catalog.domain.ProjectOrigin
import com.inmobiliaria.app_ariz.core.common.AppResult
import com.inmobiliaria.app_ariz.core.common.map
import com.inmobiliaria.app_ariz.core.network.safeApiCall
import com.inmobiliaria.app_ariz.feature.club.data.mapper.toBody
import com.inmobiliaria.app_ariz.feature.club.data.mapper.toDomain
import com.inmobiliaria.app_ariz.feature.club.data.remote.api.ClubApi
import com.inmobiliaria.app_ariz.feature.club.domain.model.ArizProject
import com.inmobiliaria.app_ariz.feature.club.domain.model.ClubPlan
import com.inmobiliaria.app_ariz.feature.club.domain.model.MyClubMembership
import com.inmobiliaria.app_ariz.feature.club.domain.model.SubscriptionDraft
import com.inmobiliaria.app_ariz.feature.club.domain.repository.ClubRepository
import javax.inject.Inject

/** Cuántos proyectos de ARIZ se piden de una vez (el web pide 200). */
private const val ProjectsPageSize = 200

internal class ClubRepositoryImpl @Inject constructor(
    private val api: ClubApi,
    private val catalog: CatalogRepository,
) : ClubRepository {

    override suspend fun plans(): AppResult<List<ClubPlan>> = safeApiCall { api.plans() }.map { list -> list.map { it.toDomain() } }

    override suspend fun mine(): AppResult<List<MyClubMembership>> = safeApiCall { api.mine() }.map { list -> list.map { it.toDomain() } }

    override suspend fun arizProjects(): AppResult<List<ArizProject>> =
        catalog.projects(pageSize = ProjectsPageSize, origin = ProjectOrigin.ARIZ).map { page ->
            page.items.map { ArizProject(id = it.id, name = it.name, category = it.category) }
        }

    override suspend fun request(planId: String, draft: SubscriptionDraft): AppResult<Unit> =
        safeApiCall { api.request(draft.toBody(planId)) }.map { }
}
