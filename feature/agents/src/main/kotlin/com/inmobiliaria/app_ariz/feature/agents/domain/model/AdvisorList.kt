package com.inmobiliaria.app_ariz.feature.agents.domain.model

/** Un asesor del directorio público (`GET /agents`). */
data class Advisor(
    val id: String,
    val slug: String,
    val name: String,
    val title: String,
    val city: String,
    val code: String?,
    val avatarUrl: String?,
    val isAriz: Boolean,
) {
    val initials: String
        get() = name.trim().split(Regex("\\s+")).take(2).mapNotNull { it.firstOrNull()?.uppercase() }.joinToString("")
}

/** Una página del directorio: el servidor entrega primero los agentes ARIZ y después los externos. */
data class AdvisorPage(val items: List<Advisor>, val total: Int, val hasMore: Boolean)

/** Asesores por página del directorio. */
const val AdvisorsPageSize = 10
