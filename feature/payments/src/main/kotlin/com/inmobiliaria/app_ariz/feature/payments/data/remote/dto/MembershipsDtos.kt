package com.inmobiliaria.app_ariz.feature.payments.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class ProgramDto(
    val program: String,
    val enrollmentPrice: Double? = null,
    val monthlyPrice: Double? = null,
)

@Serializable
internal data class MembershipDto(
    val program: String,
    val code: String? = null,
    val businessName: String? = null,
    val status: String = "",
    val expiresAt: String? = null,
    val rejectionReason: String? = null,
)

@Serializable
internal data class ClubPlanDto(
    val id: String,
    val name: String = "",
    val price: Double = 0.0,
    val currency: String = "PEN",
    val durationDays: Int = 0,
)

@Serializable
internal data class BusinessRequestBody(val businessName: String, val receiptUrl: String)

@Serializable
internal data class ClubRequestBody(val receiptUrl: String? = null)
