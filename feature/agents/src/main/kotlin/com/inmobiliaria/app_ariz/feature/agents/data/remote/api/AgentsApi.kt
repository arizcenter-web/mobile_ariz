package com.inmobiliaria.app_ariz.feature.agents.data.remote.api

import com.inmobiliaria.app_ariz.feature.agents.data.remote.dto.AgentProfileDto
import com.inmobiliaria.app_ariz.feature.agents.data.remote.dto.AdvisorPageDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

internal interface AgentsApi {

    @GET("agents")
    suspend fun directory(
        @Query("search") search: String?,
        @Query("department") department: String?,
        @Query("page") page: Int,
        @Query("pageSize") pageSize: Int,
    ): AdvisorPageDto

    @GET("agents/{slugOrId}")
    suspend fun profile(@Path("slugOrId") slugOrId: String): AgentProfileDto
}
