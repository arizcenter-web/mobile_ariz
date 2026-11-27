package com.inmobiliaria.app_ariz.feature.home.domain.repository

import com.inmobiliaria.app_ariz.core.common.AppResult
import com.inmobiliaria.app_ariz.feature.home.domain.model.Promotion

interface PromotionsRepository {
    /** Las activas y dentro de sus fechas, según el servidor. */
    suspend fun current(): AppResult<List<Promotion>>
}
