package com.inmobiliaria.app_ariz.feature.ecosystem.data.remote.api

import com.inmobiliaria.app_ariz.feature.ecosystem.data.remote.dto.CreatePartnerBody
import com.inmobiliaria.app_ariz.feature.ecosystem.data.remote.dto.MyPartnerDto
import com.inmobiliaria.app_ariz.feature.ecosystem.data.remote.dto.PublicPartnerDto
import okhttp3.ResponseBody
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

/** Empresas aliadas (`ecosystem/partners` en el backend). La lista pública no pide sesión. */
internal interface EcosystemApi {
    @GET("ecosystem/partners")
    suspend fun publicPartners(@Query("service") service: String): List<PublicPartnerDto>

    @GET("ecosystem/partners/me")
    suspend fun myPartners(): List<MyPartnerDto>

    @POST("ecosystem/partners")
    suspend fun create(@Body body: CreatePartnerBody): ResponseBody
}
