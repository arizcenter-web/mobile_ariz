package com.inmobiliaria.app_ariz.feature.home.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inmobiliaria.app_ariz.core.common.AppResult
import com.inmobiliaria.app_ariz.core.session.SessionManager
import com.inmobiliaria.app_ariz.core.session.SessionState
import com.inmobiliaria.app_ariz.feature.home.domain.model.WelcomePrompt
import com.inmobiliaria.app_ariz.feature.home.domain.model.nextWelcomePrompt
import com.inmobiliaria.app_ariz.feature.home.domain.repository.PromotionsRepository
import com.inmobiliaria.app_ariz.feature.home.domain.usecase.GetHomeFeedUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getHomeFeed: GetHomeFeedUseCase,
    private val sessionManager: SessionManager,
    private val promotions: PromotionsRepository,
) : ViewModel() {

    /** Avisos ya cerrados. Solo en memoria: cada vez que se abre la app vuelven a salir. */
    private val closedPrompts = mutableSetOf<WelcomePrompt>()

    private val _state = MutableStateFlow(HomeUiState(welcome = nextWelcomePrompt(closedPrompts)))
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    init {
        load()
        loadPromotions()
        viewModelScope.launch {
            sessionManager.state.collect { session -> _state.update { it.copy(isSignedIn = session is SessionState.SignedIn) } }
        }
    }

    fun onAction(action: HomeAction) {
        when (action) {
            HomeAction.Retry -> {
                load()
                loadPromotions()
            }
            HomeAction.WelcomeClosed -> closeWelcome()
        }
    }

    private fun closeWelcome() {
        _state.value.welcome?.let(closedPrompts::add)
        _state.update { it.copy(welcome = nextWelcomePrompt(closedPrompts)) }
    }

    /** Si fallan no se avisa: como en el web, sin promociones el inicio queda igual que siempre. */
    private fun loadPromotions() {
        viewModelScope.launch {
            val result = promotions.current()
            if (result is AppResult.Success) _state.update { it.copy(promotions = result.data) }
        }
    }

    private fun load() {
        if (_state.value.feed != null && !_state.value.isLoading && _state.value.error == null) return
        _state.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            when (val result = getHomeFeed()) {
                is AppResult.Success -> _state.update { it.copy(isLoading = false, feed = result.data) }
                is AppResult.Failure -> _state.update { it.copy(isLoading = false, error = result.error) }
            }
        }
    }
}
