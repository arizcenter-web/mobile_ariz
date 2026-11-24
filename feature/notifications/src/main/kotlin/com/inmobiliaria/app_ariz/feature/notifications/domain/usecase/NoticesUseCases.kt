package com.inmobiliaria.app_ariz.feature.notifications.domain.usecase

import com.inmobiliaria.app_ariz.core.common.AppResult
import com.inmobiliaria.app_ariz.feature.notifications.domain.model.UserNotice
import com.inmobiliaria.app_ariz.feature.notifications.domain.repository.NoticesRepository
import javax.inject.Inject

/** Cuántos avisos se piden de una vez: los más recientes (el backend limita el máximo). */
const val NoticesPageSize = 30

class LoadNoticesUseCase @Inject constructor(private val repository: NoticesRepository) {
    suspend operator fun invoke(): AppResult<List<UserNotice>> = repository.list(NoticesPageSize)
}

class GetUnreadNoticesUseCase @Inject constructor(private val repository: NoticesRepository) {
    suspend operator fun invoke(): AppResult<Int> = repository.unreadCount()
}

class MarkNoticeReadUseCase @Inject constructor(private val repository: NoticesRepository) {
    suspend operator fun invoke(id: String): AppResult<Unit> = repository.markRead(id)
}

class MarkAllNoticesReadUseCase @Inject constructor(private val repository: NoticesRepository) {
    suspend operator fun invoke(): AppResult<Unit> = repository.markAllRead()
}
