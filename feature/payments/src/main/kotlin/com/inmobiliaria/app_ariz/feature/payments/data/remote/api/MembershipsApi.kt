package com.inmobiliaria.app_ariz.feature.payments.data.remote.api

import com.inmobiliaria.app_ariz.feature.payments.data.remote.dto.BusinessRequestBody
import com.inmobiliaria.app_ariz.feature.payments.data.remote.dto.ClubPlanDto
import com.inmobiliaria.app_ariz.feature.payments.data.remote.dto.ClubRequestBody
import com.inmobiliaria.app_ariz.feature.payments.data.remote.dto.MembershipDto
import com.inmobiliaria.app_ariz.feature.payments.data.remote.dto.ProgramDto
import okhttp3.ResponseBody
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

/** Membresías ARIZ del usuario con sesión (`ariz-memberships` en el backend). */
internal interface MembershipsApi {
    @GET("ariz-memberships/programs")
    suspend fun programs(): List<ProgramDto>

    @GET("ariz-memberships/me")
    suspend fun mine(): List<MembershipDto>

    @GET("ariz-memberships/club/plans")
    suspend fun clubPlans(): List<ClubPlanDto>

    @POST("ariz-memberships/{program}/request")
    suspend fun requestBusiness(@Path("program") program: String, @Body body: BusinessRequestBody): ResponseBody

    @POST("ariz-memberships/club/plans/{planId}/request")
    suspend fun requestClub(@Path("planId") planId: String, @Body body: ClubRequestBody): ResponseBody
}
