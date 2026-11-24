package com.inmobiliaria.app_ariz.feature.notifications.domain.repository

import com.inmobiliaria.app_ariz.core.common.AppResult
import com.inmobiliaria.app_ariz.feature.notifications.domain.model.UserNotice

/** Avisos del usuario con sesión. */
interface NoticesRepository {
    suspend fun list(limit: Int): AppResult<List<UserNotice>>

    suspend fun unreadCount(): AppResult<Int>

    suspend fun markRead(id: String): AppResult<Unit>

    suspend fun markAllRead(): AppResult<Unit>
}
