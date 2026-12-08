package com.inmobiliaria.app_ariz.feature.agents.domain.repository

import com.inmobiliaria.app_ariz.core.common.AppResult
import com.inmobiliaria.app_ariz.feature.agents.domain.model.AgentProfile
import com.inmobiliaria.app_ariz.feature.agents.domain.model.AdvisorPage

interface AgentsRepository {
    suspend fun directory(search: String, department: String, page: Int): AppResult<AdvisorPage>
    suspend fun getProfile(slugOrId: String): AppResult<AgentProfile>
}
