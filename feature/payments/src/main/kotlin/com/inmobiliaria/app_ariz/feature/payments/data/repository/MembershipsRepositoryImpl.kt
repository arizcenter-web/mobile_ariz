package com.inmobiliaria.app_ariz.feature.payments.data.repository

import com.inmobiliaria.app_ariz.core.common.AppResult
import com.inmobiliaria.app_ariz.core.common.map
import com.inmobiliaria.app_ariz.core.media.MediaRepository
import com.inmobiliaria.app_ariz.core.network.safeApiCall
import com.inmobiliaria.app_ariz.feature.payments.data.mapper.toDomain
import com.inmobiliaria.app_ariz.feature.payments.data.mapper.toMemberships
import com.inmobiliaria.app_ariz.feature.payments.data.mapper.toOffers
import com.inmobiliaria.app_ariz.feature.payments.data.remote.api.MembershipsApi
import com.inmobiliaria.app_ariz.feature.payments.data.remote.dto.BusinessRequestBody
import com.inmobiliaria.app_ariz.feature.payments.data.remote.dto.ClubRequestBody
import com.inmobiliaria.app_ariz.feature.payments.domain.model.ArizMembership
import com.inmobiliaria.app_ariz.feature.payments.domain.model.ArizProgram
import com.inmobiliaria.app_ariz.feature.payments.domain.model.ClubPlan
import com.inmobiliaria.app_ariz.feature.payments.domain.model.ProgramOffer
import com.inmobiliaria.app_ariz.feature.payments.domain.repository.MembershipsRepository
import javax.inject.Inject

private const val ReceiptsFolder = "ariz/receipts"

internal class MembershipsRepositoryImpl @Inject constructor(
    private val api: MembershipsApi,
    private val media: MediaRepository,
) : MembershipsRepository {

    override suspend fun offers(): AppResult<List<ProgramOffer>> = safeApiCall { api.programs() }.map { it.toOffers() }

    override suspend fun mine(): AppResult<List<ArizMembership>> = safeApiCall { api.mine() }.map { it.toMemberships() }

    override suspend fun clubPlans(): AppResult<List<ClubPlan>> = safeApiCall { api.clubPlans() }.map { list -> list.map { it.toDomain() } }

    override suspend fun requestBusiness(program: ArizProgram, businessName: String, receiptUri: String): AppResult<Unit> {
        val receiptUrl = when (val upload = media.uploadImage(receiptUri, ReceiptsFolder)) {
            is AppResult.Failure -> return upload
            is AppResult.Success -> upload.data.url
        }
        return safeApiCall { api.requestBusiness(program.key, BusinessRequestBody(businessName, receiptUrl)) }.map { }
    }

    override suspend fun requestClub(planId: String, receiptUri: String?): AppResult<Unit> {
        val receiptUrl = receiptUri?.let {
            when (val upload = media.uploadImage(it, ReceiptsFolder)) {
                is AppResult.Failure -> return upload
                is AppResult.Success -> upload.data.url
            }
        }
        return safeApiCall { api.requestClub(planId, ClubRequestBody(receiptUrl)) }.map { }
    }
}
