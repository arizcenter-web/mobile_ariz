package com.inmobiliaria.app_ariz.feature.notifications.ui.bell

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inmobiliaria.app_ariz.core.common.AppResult
import com.inmobiliaria.app_ariz.feature.notifications.domain.usecase.GetUnreadNoticesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NoticesBellViewModel @Inject constructor(
    private val getUnread: GetUnreadNoticesUseCase,
) : ViewModel() {

    private val _unread = MutableStateFlow(0)
    val unread: StateFlow<Int> = _unread.asStateFlow()

    /** Pide el conteo de avisos sin leer. Si falla, se conserva el último valor: la campana no debe molestar. */
    fun refresh() {
        viewModelScope.launch {
            (getUnread() as? AppResult.Success)?.let { _unread.value = it.data }
        }
    }
}
