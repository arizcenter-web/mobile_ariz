package com.inmobiliaria.app_ariz.feature.notifications.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class NoticeDto(
    val id: String,
    val type: String = "",
    val title: String = "",
    val body: String = "",
    val link: String? = null,
    val readAt: String? = null,
    val createdAt: String = "",
)

@Serializable
internal data class UnreadCountDto(val count: Int = 0)
