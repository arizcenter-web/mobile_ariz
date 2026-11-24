package com.inmobiliaria.app_ariz.feature.notifications.ui.list

import com.inmobiliaria.app_ariz.core.common.AppError
import com.inmobiliaria.app_ariz.feature.notifications.domain.model.UserNotice

data class NoticesUiState(
    val isLoading: Boolean = true,
    val error: AppError? = null,
    val notices: List<UserNotice> = emptyList(),
) {
    val unread: Int get() = notices.count { !it.isRead }
}

sealed interface NoticesAction {
    data object Retry : NoticesAction
    data class Open(val notice: UserNotice) : NoticesAction
    data object MarkAllRead : NoticesAction
}
