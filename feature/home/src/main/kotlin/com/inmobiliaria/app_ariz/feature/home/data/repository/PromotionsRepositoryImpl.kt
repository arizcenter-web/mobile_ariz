package com.inmobiliaria.app_ariz.feature.home.data.repository

import com.inmobiliaria.app_ariz.core.common.AppResult
import com.inmobiliaria.app_ariz.core.common.map
import com.inmobiliaria.app_ariz.core.network.safeApiCall
import com.inmobiliaria.app_ariz.feature.home.data.remote.api.PromotionsApi
import com.inmobiliaria.app_ariz.feature.home.domain.model.Promotion
import com.inmobiliaria.app_ariz.feature.home.domain.repository.PromotionsRepository
import javax.inject.Inject

internal class PromotionsRepositoryImpl @Inject constructor(private val api: PromotionsApi) : PromotionsRepository {

    override suspend fun current(): AppResult<List<Promotion>> =
        safeApiCall { api.current() }.map { list -> list.map { Promotion(it.id, it.title, it.imageUrl) } }
}
