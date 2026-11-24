package com.inmobiliaria.app_ariz.feature.notifications.data.repository

import com.inmobiliaria.app_ariz.core.common.AppResult
import com.inmobiliaria.app_ariz.core.common.map
import com.inmobiliaria.app_ariz.core.network.safeApiCall
import com.inmobiliaria.app_ariz.feature.notifications.data.mapper.toDomain
import com.inmobiliaria.app_ariz.feature.notifications.data.remote.api.NoticesApi
import com.inmobiliaria.app_ariz.feature.notifications.domain.model.UserNotice
import com.inmobiliaria.app_ariz.feature.notifications.domain.repository.NoticesRepository
import javax.inject.Inject

internal class NoticesRepositoryImpl @Inject constructor(private val api: NoticesApi) : NoticesRepository {

    override suspend fun list(limit: Int): AppResult<List<UserNotice>> =
        safeApiCall { api.list(limit) }.map { list -> list.map { it.toDomain() } }

    override suspend fun unreadCount(): AppResult<Int> = safeApiCall { api.unreadCount() }.map { it.count }

    override suspend fun markRead(id: String): AppResult<Unit> = safeApiCall { api.markRead(id) }.map { }

    override suspend fun markAllRead(): AppResult<Unit> = safeApiCall { api.markAllRead() }.map { }
}
