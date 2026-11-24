package com.inmobiliaria.app_ariz.feature.listings.domain.repository

import com.inmobiliaria.app_ariz.core.common.AppResult
import com.inmobiliaria.app_ariz.feature.listings.domain.model.PropertyDetail

interface ListingsRepository {
    suspend fun getPropertyDetail(slug: String): AppResult<PropertyDetail>

    /** Crea (o reactiva) el aviso de bajada de precio de la propiedad. Requiere sesión. */
    suspend fun createPriceAlert(propertyId: String): AppResult<Unit>
}
