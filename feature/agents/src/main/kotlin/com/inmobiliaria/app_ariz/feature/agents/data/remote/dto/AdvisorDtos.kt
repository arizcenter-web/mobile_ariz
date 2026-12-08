package com.inmobiliaria.app_ariz.feature.agents.data.remote.dto

import com.inmobiliaria.app_ariz.feature.agents.domain.model.Advisor
import com.inmobiliaria.app_ariz.feature.agents.domain.model.AdvisorPage
import kotlinx.serialization.Serializable

@Serializable
internal data class AdvisorDto(
    val id: String,
    val slug: String,
    val name: String = "",
    val title: String = "",
    val city: String = "",
    val code: String? = null,
    val avatarUrl: String? = null,
    val isArizAgent: Boolean = false,
)

@Serializable
internal data class AdvisorPageDto(val items: List<AdvisorDto> = emptyList(), val total: Int = 0, val hasMore: Boolean = false)

internal fun AdvisorPageDto.toDomain() = AdvisorPage(
    items = items.map { Advisor(it.id, it.slug, it.name, it.title, it.city, it.code, it.avatarUrl, it.isArizAgent) },
    total = total,
    hasMore = hasMore,
)
