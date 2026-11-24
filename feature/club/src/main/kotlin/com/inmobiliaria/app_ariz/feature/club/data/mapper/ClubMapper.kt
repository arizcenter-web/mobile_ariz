package com.inmobiliaria.app_ariz.feature.club.data.mapper

import com.inmobiliaria.app_ariz.feature.club.data.remote.dto.ClubPlanDto
import com.inmobiliaria.app_ariz.feature.club.data.remote.dto.ClubRequestBody
import com.inmobiliaria.app_ariz.feature.club.data.remote.dto.MyClubMembershipDto
import com.inmobiliaria.app_ariz.feature.club.domain.model.ClubPlan
import com.inmobiliaria.app_ariz.feature.club.domain.model.ClubStatus
import com.inmobiliaria.app_ariz.feature.club.domain.model.MyClubMembership
import com.inmobiliaria.app_ariz.feature.club.domain.model.PurchaseType
import com.inmobiliaria.app_ariz.feature.club.domain.model.SubscriptionDraft

internal fun ClubPlanDto.toDomain() = ClubPlan(
    id = id,
    name = name,
    tagline = tagline,
    includes = includes?.takeIf { it.isNotBlank() },
    benefits = benefits,
    acquisition = acquisition,
    colorFrom = colorFrom,
    colorTo = colorTo,
    ribbonColor = ribbonColor,
    // Sin duraciones declaradas, solo se ofrece la de por defecto.
    durationOptions = durationOptions.ifEmpty { listOf(defaultDurationMonths) },
    defaultDurationMonths = defaultDurationMonths,
)

internal fun MyClubMembershipDto.toDomain() = MyClubMembership(
    id = id,
    planId = planId,
    status = when (status) {
        "PENDING" -> ClubStatus.PENDING
        "PENDING_PAYMENT" -> ClubStatus.PENDING_PAYMENT
        "ACTIVE" -> ClubStatus.ACTIVE
        "REJECTED" -> ClubStatus.REJECTED
        else -> ClubStatus.OTHER
    },
)

/** Los datos de la compra solo viajan si la persona es cliente; la manzana, solo en lotes. */
internal fun SubscriptionDraft.toBody(planId: String): ClubRequestBody {
    val client = isClient
    return ClubRequestBody(
        planId = planId,
        fullName = fullName.trim(),
        email = email.trim(),
        dni = dni,
        phone = phone,
        birthDate = birthDate,
        maritalStatus = maritalStatus?.apiValue.orEmpty(),
        address = address.trim(),
        region = region.trim(),
        province = province.trim(),
        district = district.trim(),
        isClient = client,
        durationMonths = durationMonths,
        acceptTerms = acceptTerms,
        purchaseType = purchaseType?.apiValue.takeIf { client },
        purchaseProjectId = purchaseProjectId.takeIf { client },
        purchaseBlock = purchaseBlock.trim().takeIf { client && purchaseType == PurchaseType.LOT },
        purchaseReference = purchaseReference.trim().takeIf { client },
        purchasePrice = purchasePrice.toDoubleOrNull().takeIf { client },
        advisorName = advisorName.trim().ifEmpty { null },
    )
}
