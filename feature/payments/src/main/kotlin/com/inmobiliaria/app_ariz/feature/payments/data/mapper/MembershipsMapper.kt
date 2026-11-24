package com.inmobiliaria.app_ariz.feature.payments.data.mapper

import com.inmobiliaria.app_ariz.feature.payments.data.remote.dto.ClubPlanDto
import com.inmobiliaria.app_ariz.feature.payments.data.remote.dto.MembershipDto
import com.inmobiliaria.app_ariz.feature.payments.data.remote.dto.ProgramDto
import com.inmobiliaria.app_ariz.feature.payments.domain.model.ArizMembership
import com.inmobiliaria.app_ariz.feature.payments.domain.model.ArizProgram
import com.inmobiliaria.app_ariz.feature.payments.domain.model.ClubPlan
import com.inmobiliaria.app_ariz.feature.payments.domain.model.MembershipStatus
import com.inmobiliaria.app_ariz.feature.payments.domain.model.ProgramOffer

/** Un programa que la app no conoce se descarta en vez de romper la pantalla. */
internal fun List<ProgramDto>.toOffers(): List<ProgramOffer> = mapNotNull { dto ->
    ArizProgram.fromKey(dto.program)?.let { ProgramOffer(it, dto.enrollmentPrice, dto.monthlyPrice) }
}

internal fun List<MembershipDto>.toMemberships(): List<ArizMembership> = mapNotNull { dto ->
    ArizProgram.fromKey(dto.program)?.let {
        ArizMembership(
            program = it,
            code = dto.code,
            businessName = dto.businessName,
            status = statusOf(dto.status),
            expiresAt = dto.expiresAt?.take(10),
            rejectionReason = dto.rejectionReason,
        )
    }
}

private fun statusOf(raw: String): MembershipStatus = when (raw) {
    "ACTIVE" -> MembershipStatus.ACTIVE
    "PENDING_PAYMENT" -> MembershipStatus.PENDING_PAYMENT
    "REJECTED" -> MembershipStatus.REJECTED
    "EXPIRED" -> MembershipStatus.EXPIRED
    else -> MembershipStatus.OTHER
}

internal fun ClubPlanDto.toDomain() = ClubPlan(id = id, name = name, price = price, currency = currency, durationDays = durationDays)
