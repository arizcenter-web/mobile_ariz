package com.inmobiliaria.app_ariz.feature.notifications.data.mapper

import com.inmobiliaria.app_ariz.core.common.isoToEpochMillis
import com.inmobiliaria.app_ariz.feature.notifications.data.remote.dto.NoticeDto
import com.inmobiliaria.app_ariz.feature.notifications.domain.model.UserNotice

internal fun NoticeDto.toDomain() = UserNotice(
    id = id,
    type = type,
    title = title,
    body = body,
    link = link,
    isRead = readAt != null,
    createdAtMillis = createdAt.isoToEpochMillis(),
)
