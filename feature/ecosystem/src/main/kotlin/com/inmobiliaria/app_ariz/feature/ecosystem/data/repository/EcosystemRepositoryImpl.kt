package com.inmobiliaria.app_ariz.feature.ecosystem.data.repository

import com.inmobiliaria.app_ariz.core.common.AppResult
import com.inmobiliaria.app_ariz.core.common.map
import com.inmobiliaria.app_ariz.core.media.MediaRepository
import com.inmobiliaria.app_ariz.core.network.safeApiCall
import com.inmobiliaria.app_ariz.feature.ecosystem.data.mapper.toBody
import com.inmobiliaria.app_ariz.feature.ecosystem.data.mapper.toDomain
import com.inmobiliaria.app_ariz.feature.ecosystem.data.remote.api.EcosystemApi
import com.inmobiliaria.app_ariz.feature.ecosystem.domain.model.MyPartner
import com.inmobiliaria.app_ariz.feature.ecosystem.domain.model.PartnerDraft
import com.inmobiliaria.app_ariz.feature.ecosystem.domain.model.PublicPartner
import com.inmobiliaria.app_ariz.feature.ecosystem.domain.repository.EcosystemRepository
import javax.inject.Inject

private const val LogosFolder = "ariz/partners"

internal class EcosystemRepositoryImpl @Inject constructor(
    private val api: EcosystemApi,
    private val media: MediaRepository,
) : EcosystemRepository {

    override suspend fun publicPartners(serviceSlug: String): AppResult<List<PublicPartner>> =
        safeApiCall { api.publicPartners(serviceSlug) }.map { list -> list.map { it.toDomain() } }

    override suspend fun myPartners(): AppResult<List<MyPartner>> =
        safeApiCall { api.myPartners() }.map { list -> list.map { it.toDomain() } }

    override suspend fun create(serviceSlug: String, draft: PartnerDraft): AppResult<Unit> {
        val logoUrl = draft.logoUri?.let {
            when (val upload = media.uploadImage(it, LogosFolder)) {
                is AppResult.Failure -> return upload
                is AppResult.Success -> upload.data.url
            }
        }
        return safeApiCall { api.create(draft.toBody(serviceSlug, logoUrl)) }.map { }
    }
}
