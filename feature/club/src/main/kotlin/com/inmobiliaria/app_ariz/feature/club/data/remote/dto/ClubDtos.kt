package com.inmobiliaria.app_ariz.feature.club.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class ClubPlanDto(
    val id: String,
    val name: String = "",
    val tagline: String = "",
    val includes: String? = null,
    val benefits: List<String> = emptyList(),
    val acquisition: String = "",
    val colorFrom: String = "",
    val colorTo: String = "",
    val ribbonColor: String = "",
    val durationOptions: List<Int> = emptyList(),
    val defaultDurationMonths: Int = 12,
)

@Serializable
internal data class MyClubMembershipDto(val id: String, val planId: String, val status: String = "")

/** Cuerpo de `POST club/memberships`. Los opcionales sin valor se omiten (los valores por defecto no se envían). */
@Serializable
internal data class ClubRequestBody(
    val planId: String,
    val fullName: String,
    val email: String,
    val dni: String,
    val phone: String,
    val birthDate: String,
    val maritalStatus: String,
    val address: String,
    val region: String,
    val province: String,
    val district: String,
    val isClient: Boolean,
    val durationMonths: Int,
    val acceptTerms: Boolean,
    val purchaseType: String? = null,
    val purchaseProjectId: String? = null,
    val purchaseBlock: String? = null,
    val purchaseReference: String? = null,
    val purchasePrice: Double? = null,
    val advisorName: String? = null,
)
