package com.inmobiliaria.app_ariz.feature.agents.domain.repository

import com.inmobiliaria.app_ariz.core.common.AppResult
import com.inmobiliaria.app_ariz.feature.agents.domain.model.AgentProfile

interface AgentsRepository {
    suspend fun getProfile(slugOrId: String): AppResult<AgentProfile>
}
