package com.inmobiliaria.app_ariz.feature.notifications.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inmobiliaria.app_ariz.core.common.AppResult
import com.inmobiliaria.app_ariz.feature.notifications.domain.usecase.LoadNoticesUseCase
import com.inmobiliaria.app_ariz.feature.notifications.domain.usecase.MarkAllNoticesReadUseCase
import com.inmobiliaria.app_ariz.feature.notifications.domain.usecase.MarkNoticeReadUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NoticesViewModel @Inject constructor(
    private val loadNotices: LoadNoticesUseCase,
    private val markRead: MarkNoticeReadUseCase,
    private val markAllRead: MarkAllNoticesReadUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(NoticesUiState())
    val state: StateFlow<NoticesUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun onAction(action: NoticesAction) {
        when (action) {
            NoticesAction.Retry -> load()
            is NoticesAction.Open -> open(action.notice.id)
            NoticesAction.MarkAllRead -> readAll()
        }
    }

    private fun load() {
        _state.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            when (val result = loadNotices()) {
                is AppResult.Success -> _state.update { it.copy(isLoading = false, notices = result.data) }
                is AppResult.Failure -> _state.update { it.copy(isLoading = false, error = result.error) }
            }
        }
    }

    /** Marca el aviso como leído al instante en pantalla; si el backend falla, el siguiente refresco lo corrige. */
    private fun open(id: String) {
        _state.update { state -> state.copy(notices = state.notices.map { if (it.id == id) it.copy(isRead = true) else it }) }
        viewModelScope.launch { markRead(id) }
    }

    private fun readAll() {
        _state.update { state -> state.copy(notices = state.notices.map { it.copy(isRead = true) }) }
        viewModelScope.launch { markAllRead() }
    }
}
