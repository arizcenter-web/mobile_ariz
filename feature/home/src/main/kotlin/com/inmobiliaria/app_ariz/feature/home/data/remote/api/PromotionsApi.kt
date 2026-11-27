package com.inmobiliaria.app_ariz.feature.home.data.remote.api

import com.inmobiliaria.app_ariz.feature.home.data.remote.dto.PromotionDto
import retrofit2.http.GET

internal interface PromotionsApi {
    @GET("promotions/current")
    suspend fun current(): List<PromotionDto>
}
