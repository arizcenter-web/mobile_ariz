package com.inmobiliaria.app_ariz.feature.club.data.remote.api

import com.inmobiliaria.app_ariz.feature.club.data.remote.dto.ClubPlanDto
import com.inmobiliaria.app_ariz.feature.club.data.remote.dto.ClubRequestBody
import com.inmobiliaria.app_ariz.feature.club.data.remote.dto.MyClubMembershipDto
import okhttp3.ResponseBody
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

/** Membresías vitalicias de ARIZ Club. La lista de planes es pública; lo demás usa la sesión. */
internal interface ClubApi {
    @GET("club/plans")
    suspend fun plans(): List<ClubPlanDto>

    @GET("club/memberships/me")
    suspend fun mine(): List<MyClubMembershipDto>

    @POST("club/memberships")
    suspend fun request(@Body body: ClubRequestBody): ResponseBody
}
