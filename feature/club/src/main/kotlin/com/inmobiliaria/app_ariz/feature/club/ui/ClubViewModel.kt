package com.inmobiliaria.app_ariz.feature.club.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inmobiliaria.app_ariz.core.common.AppResult
import com.inmobiliaria.app_ariz.core.common.todayLima
import com.inmobiliaria.app_ariz.feature.club.domain.model.ClubPlan
import com.inmobiliaria.app_ariz.feature.club.domain.model.SubscriptionDraft
import com.inmobiliaria.app_ariz.feature.club.domain.usecase.LoadArizProjectsUseCase
import com.inmobiliaria.app_ariz.feature.club.domain.usecase.LoadClubUseCase
import com.inmobiliaria.app_ariz.feature.club.domain.usecase.ObserveClubAccountUseCase
import com.inmobiliaria.app_ariz.feature.club.domain.usecase.RequestClubUseCase
import com.inmobiliaria.app_ariz.feature.club.domain.validation.ClubFormValidator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** El formulario arranca con el nombre y el correo de la cuenta y la duración por defecto del plan. */
internal fun prefilledDraft(plan: ClubPlan, name: String, email: String) =
    SubscriptionDraft(durationMonths = plan.defaultDurationMonths, fullName = name, email = email)

@HiltViewModel
class ClubViewModel @Inject constructor(
    observeAccount: ObserveClubAccountUseCase,
    private val loadClub: LoadClubUseCase,
    private val loadProjects: LoadArizProjectsUseCase,
    private val requestClub: RequestClubUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(ClubUiState())
    val state: StateFlow<ClubUiState> = _state.asStateFlow()

    init {
        // Al iniciar o cerrar sesión se vuelven a pedir las solicitudes propias.
        viewModelScope.launch {
            observeAccount().distinctUntilChanged().collect { account ->
                _state.update { it.copy(account = account) }
                load()
            }
        }
    }

    fun onAction(action: ClubAction) {
        when (action) {
            ClubAction.Retry -> load()
            is ClubAction.Request -> openForm(action.plan)
            is ClubAction.FormChanged -> updateForm { it.copy(draft = action.change(it.draft), errors = emptyMap(), error = null) }
            ClubAction.Submit -> submit()
            ClubAction.DismissForm -> if (_state.value.form?.isSending != true) _state.update { it.copy(form = null) }
            ClubAction.SubmittedAcknowledged -> _state.update { it.copy(submittedPlan = null) }
        }
    }

    private fun load() {
        _state.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            when (val result = loadClub(signedIn = _state.value.account != null)) {
                is AppResult.Success -> _state.update { it.copy(isLoading = false, overview = result.data) }
                is AppResult.Failure -> _state.update { it.copy(isLoading = false, error = result.error) }
            }
        }
    }

    private fun openForm(plan: ClubPlan) {
        val account = _state.value.account ?: return
        _state.update { it.copy(form = ClubFormState(plan, prefilledDraft(plan, account.name, account.email))) }
        if (_state.value.projects.isEmpty()) {
            viewModelScope.launch {
                // Sin proyectos solo se pierde la opción de declarar la compra como cliente: el resto del formulario sirve.
                (loadProjects() as? AppResult.Success)?.let { result -> _state.update { it.copy(projects = result.data) } }
            }
        }
    }

    private fun updateForm(change: (ClubFormState) -> ClubFormState) = _state.update { it.copy(form = it.form?.let(change)) }

    private fun submit() {
        val form = _state.value.form ?: return
        if (form.isSending) return
        val errors = ClubFormValidator.validate(form.draft, todayLima())
        if (errors.isNotEmpty()) {
            updateForm { it.copy(errors = errors) }
            return
        }
        updateForm { it.copy(isSending = true, error = null) }
        viewModelScope.launch {
            when (val result = requestClub(form.plan, form.draft)) {
                is AppResult.Success -> {
                    _state.update { it.copy(form = null, submittedPlan = form.plan.name) }
                    load()
                }
                is AppResult.Failure -> updateForm { it.copy(isSending = false, error = result.error.message) }
            }
        }
    }
}
