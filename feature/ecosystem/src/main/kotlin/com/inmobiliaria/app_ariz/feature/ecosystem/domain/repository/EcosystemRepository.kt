package com.inmobiliaria.app_ariz.feature.ecosystem.domain.repository

import com.inmobiliaria.app_ariz.core.common.AppResult
import com.inmobiliaria.app_ariz.feature.ecosystem.domain.model.MyPartner
import com.inmobiliaria.app_ariz.feature.ecosystem.domain.model.PartnerDraft
import com.inmobiliaria.app_ariz.feature.ecosystem.domain.model.PublicPartner

/** Empresas aliadas del ecosistema (ARIZ Business e Impulsa). */
interface EcosystemRepository {
    /** Empresas visibles de un servicio. Es público: no pide sesión. */
    suspend fun publicPartners(serviceSlug: String): AppResult<List<PublicPartner>>

    /** Solicitudes de la persona con sesión. */
    suspend fun myPartners(): AppResult<List<MyPartner>>

    /** Solicita ser aliada de [serviceSlug]. Si hay logo, se sube antes de pedir. */
    suspend fun create(serviceSlug: String, draft: PartnerDraft): AppResult<Unit>
}
