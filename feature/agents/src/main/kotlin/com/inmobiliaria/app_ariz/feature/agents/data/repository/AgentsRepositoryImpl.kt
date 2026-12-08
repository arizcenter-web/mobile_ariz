package com.inmobiliaria.app_ariz.feature.agents.data.repository

import com.inmobiliaria.app_ariz.core.common.AppResult
import com.inmobiliaria.app_ariz.core.common.map
import com.inmobiliaria.app_ariz.core.network.safeApiCall
import com.inmobiliaria.app_ariz.feature.agents.data.mapper.toDomain
import com.inmobiliaria.app_ariz.feature.agents.data.remote.api.AgentsApi
import com.inmobiliaria.app_ariz.feature.agents.domain.model.AgentProfile
import com.inmobiliaria.app_ariz.feature.agents.domain.repository.AgentsRepository
import com.inmobiliaria.app_ariz.feature.agents.data.remote.dto.toDomain
import com.inmobiliaria.app_ariz.feature.agents.domain.model.AdvisorPage
import com.inmobiliaria.app_ariz.feature.agents.domain.model.AdvisorsPageSize
import javax.inject.Inject


internal class AgentsRepositoryImpl @Inject constructor(
    private val api: AgentsApi,
) : AgentsRepository {

    override suspend fun directory(search: String, department: String, page: Int): AppResult<AdvisorPage> =
        safeApiCall {
            api.directory(search.trim().ifEmpty { null }, department.trim().ifEmpty { null }, page, AdvisorsPageSize)
        }.map { it.toDomain() }

    override suspend fun getProfile(slugOrId: String): AppResult<AgentProfile> =
        safeApiCall { api.profile(slugOrId) }.map { it.toDomain() }
}
