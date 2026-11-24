package com.inmobiliaria.app_ariz.feature.menu.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inmobiliaria.app_ariz.feature.menu.domain.model.MenuContent
import com.inmobiliaria.app_ariz.feature.menu.domain.usecase.ObserveMenuUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class MenuUiState(val content: MenuContent = MenuContent(isRestoring = true, sections = emptyList()))

@HiltViewModel
class MenuViewModel @Inject constructor(observeMenu: ObserveMenuUseCase) : ViewModel() {

    val state: StateFlow<MenuUiState> = observeMenu()
        .map { MenuUiState(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(StopTimeoutMs), MenuUiState())

    private companion object {
        const val StopTimeoutMs = 5_000L
    }
}
