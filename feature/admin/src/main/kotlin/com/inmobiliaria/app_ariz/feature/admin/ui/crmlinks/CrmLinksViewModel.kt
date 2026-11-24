package com.inmobiliaria.app_ariz.feature.admin.ui.crmlinks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inmobiliaria.app_ariz.core.common.AppResult
import com.inmobiliaria.app_ariz.feature.admin.domain.CrmLink
import com.inmobiliaria.app_ariz.feature.admin.domain.FindLinkedUserUseCase
import com.inmobiliaria.app_ariz.feature.admin.domain.LinkCrmClientUseCase
import com.inmobiliaria.app_ariz.feature.admin.domain.LinkedUser
import com.inmobiliaria.app_ariz.feature.admin.domain.UnlinkCrmClientUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CrmLinksUiState(
    val email: String = "",
    val isSearching: Boolean = false,
    val user: LinkedUser? = null,
    val error: String? = null,
    val clientId: String = "",
    /** Hay una vinculación o desvinculación en curso. */
    val isBusy: Boolean = false,
    /** Vinculación que se está por quitar (pide confirmación). */
    val unlinking: CrmLink? = null,
    val message: String? = null,
)

@HiltViewModel
class CrmLinksViewModel @Inject constructor(
    private val findUser: FindLinkedUserUseCase,
    private val linkClient: LinkCrmClientUseCase,
    private val unlinkClient: UnlinkCrmClientUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(CrmLinksUiState())
    val state: StateFlow<CrmLinksUiState> = _state.asStateFlow()

    fun onEmailChanged(value: String) = _state.update { it.copy(email = value, error = null) }

    fun onClientIdChanged(value: String) = _state.update { it.copy(clientId = value.filter(Char::isDigit).take(9), error = null) }

    fun search() {
        if (_state.value.isSearching) return
        _state.update { it.copy(isSearching = true, error = null, user = null) }
        viewModelScope.launch { refresh() }
    }

    /** Vuelve a pedir la cuenta para mostrar sus vinculaciones al día. */
    private suspend fun refresh() {
        when (val result = findUser(_state.value.email)) {
            is AppResult.Success -> _state.update { it.copy(isSearching = false, user = result.data) }
            is AppResult.Failure -> _state.update { it.copy(isSearching = false, user = null, error = result.error.message) }
        }
    }

    fun link() {
        val user = _state.value.user ?: return
        if (_state.value.isBusy) return
        _state.update { it.copy(isBusy = true, error = null) }
        viewModelScope.launch {
            when (val result = linkClient(user.id, _state.value.clientId)) {
                is AppResult.Success -> {
                    _state.update { it.copy(isBusy = false, clientId = "", message = "Cuenta vinculada") }
                    refresh()
                }
                is AppResult.Failure -> _state.update { it.copy(isBusy = false, error = result.error.message) }
            }
        }
    }

    fun askUnlink(link: CrmLink) = _state.update { it.copy(unlinking = link) }

    fun cancelUnlink() = _state.update { it.copy(unlinking = null) }

    fun confirmUnlink() {
        val link = _state.value.unlinking ?: return
        if (_state.value.isBusy) return
        _state.update { it.copy(isBusy = true, unlinking = null, error = null) }
        viewModelScope.launch {
            when (val result = unlinkClient(link.id)) {
                is AppResult.Success -> {
                    _state.update { it.copy(isBusy = false, message = "Cuenta desvinculada") }
                    refresh()
                }
                is AppResult.Failure -> _state.update { it.copy(isBusy = false, error = result.error.message) }
            }
        }
    }

    fun messageShown() = _state.update { it.copy(message = null) }
}
