package com.inmobiliaria.app_ariz.feature.ecosystem.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class PublicPartnerDto(
    val id: String,
    val businessName: String = "",
    val category: String = "",
    val description: String = "",
    val offer: String? = null,
    val whatsapp: String = "",
    val website: String? = null,
    val logoUrl: String? = null,
    val isFeatured: Boolean = false,
)

@Serializable
internal data class MyPartnerDto(
    val id: String,
    val serviceSlug: String = "",
    val businessName: String = "",
    val status: String = "",
    val paidUntil: String? = null,
)

/** Cuerpo de `POST ecosystem/partners`; los opcionales vacíos viajan como `null`. */
@Serializable
internal data class CreatePartnerBody(
    val serviceSlug: String,
    val businessName: String,
    val ruc: String,
    val category: String,
    val description: String,
    val offer: String?,
    val whatsapp: String,
    val website: String?,
    val socialLink: String?,
    val logoUrl: String?,
    val contactName: String,
    val contactEmail: String,
    val acceptTerms: Boolean,
)
