package com.inmobiliaria.app_ariz.feature.ecosystem.data.mapper

import com.inmobiliaria.app_ariz.feature.ecosystem.data.remote.dto.CreatePartnerBody
import com.inmobiliaria.app_ariz.feature.ecosystem.data.remote.dto.MyPartnerDto
import com.inmobiliaria.app_ariz.feature.ecosystem.data.remote.dto.PublicPartnerDto
import com.inmobiliaria.app_ariz.feature.ecosystem.domain.model.MyPartner
import com.inmobiliaria.app_ariz.feature.ecosystem.domain.model.PartnerDraft
import com.inmobiliaria.app_ariz.feature.ecosystem.domain.model.PartnerStatus
import com.inmobiliaria.app_ariz.feature.ecosystem.domain.model.PublicPartner

internal fun PublicPartnerDto.toDomain() = PublicPartner(
    id = id,
    businessName = businessName,
    category = category,
    description = description,
    offer = offer?.takeIf { it.isNotBlank() },
    whatsapp = whatsapp,
    website = website?.takeIf { it.isNotBlank() },
    logoUrl = logoUrl?.takeIf { it.isNotBlank() },
    isFeatured = isFeatured,
)

internal fun MyPartnerDto.toDomain() = MyPartner(
    id = id,
    serviceSlug = serviceSlug,
    businessName = businessName,
    status = when (status) {
        "ACTIVE" -> PartnerStatus.ACTIVE
        "INACTIVE" -> PartnerStatus.INACTIVE
        "REJECTED" -> PartnerStatus.REJECTED
        else -> PartnerStatus.PENDING
    },
    paidUntil = paidUntil?.take(10),
)

/** Texto opcional: se omite si está vacío. */
private fun String.orNull(): String? = trim().ifEmpty { null }

internal fun PartnerDraft.toBody(serviceSlug: String, logoUrl: String?) = CreatePartnerBody(
    serviceSlug = serviceSlug,
    businessName = businessName.trim(),
    ruc = ruc,
    category = category.trim(),
    description = description.trim(),
    offer = offer.orNull(),
    whatsapp = whatsapp,
    website = website.orNull(),
    socialLink = socialLink.orNull(),
    logoUrl = logoUrl,
    contactName = contactName.trim(),
    contactEmail = contactEmail.trim(),
    acceptTerms = acceptTerms,
)
