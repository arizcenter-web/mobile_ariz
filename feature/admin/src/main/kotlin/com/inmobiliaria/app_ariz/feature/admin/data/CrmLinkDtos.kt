package com.inmobiliaria.app_ariz.feature.admin.data

import com.inmobiliaria.app_ariz.feature.admin.domain.CrmBlock
import com.inmobiliaria.app_ariz.feature.admin.domain.CrmLink
import com.inmobiliaria.app_ariz.feature.admin.domain.CrmLinkMethod
import com.inmobiliaria.app_ariz.feature.admin.domain.LinkedUser
import kotlinx.serialization.Serializable

@Serializable
internal data class CrmLinkDto(
    val id: String,
    val crmClientId: Int,
    val method: String = "",
    val clientName: String? = null,
    val createdAt: String = "",
)

@Serializable
internal data class CrmBlockDto(
    val id: String,
    val crmClientId: Int,
    val clientName: String? = null,
    val createdAt: String = "",
)

/** `GET admin/crm-links?email=`: la cuenta con sus vinculaciones y las fichas que se desvincularon. */
@Serializable
internal data class LinkedUserDto(
    val id: String,
    val email: String,
    val firstName: String = "",
    val lastName: String? = null,
    val emailVerifiedAt: String? = null,
    val crmLinks: List<CrmLinkDto> = emptyList(),
    val crmLinkBlocks: List<CrmBlockDto> = emptyList(),
)

internal fun LinkedUserDto.toDomain() = LinkedUser(
    id = id,
    email = email,
    name = listOfNotNull(firstName.takeIf { it.isNotBlank() }, lastName?.takeIf { it.isNotBlank() }).joinToString(" "),
    emailVerified = emailVerifiedAt != null,
    links = crmLinks.map {
        CrmLink(
            id = it.id,
            crmClientId = it.crmClientId,
            method = when (it.method) {
                "EMAIL" -> CrmLinkMethod.EMAIL
                "DNI_CODE" -> CrmLinkMethod.DNI_CODE
                "ADMIN" -> CrmLinkMethod.ADMIN
                else -> CrmLinkMethod.OTHER
            },
            clientName = it.clientName,
            createdAt = it.createdAt,
        )
    },
    blocks = crmLinkBlocks.map { CrmBlock(it.id, it.crmClientId, it.clientName, it.createdAt) },
)
