package com.inmobiliaria.app_ariz.feature.ecosystem.ui.service

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inmobiliaria.app_ariz.core.common.AppResult
import com.inmobiliaria.app_ariz.feature.ecosystem.domain.model.EcosystemServices
import com.inmobiliaria.app_ariz.feature.ecosystem.domain.model.PartnerDraft
import com.inmobiliaria.app_ariz.feature.ecosystem.domain.usecase.CreatePartnerUseCase
import com.inmobiliaria.app_ariz.feature.ecosystem.domain.usecase.LoadServicePartnersUseCase
import com.inmobiliaria.app_ariz.feature.ecosystem.domain.usecase.ObserveAccountUseCase
import com.inmobiliaria.app_ariz.feature.ecosystem.domain.validation.PartnerFormValidator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Nombre del argumento de la ruta (`EcosystemServiceRoute.slug`). */
internal const val SlugArg = "slug"

@HiltViewModel
class ServiceViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observeAccount: ObserveAccountUseCase,
    private val loadPartners: LoadServicePartnersUseCase,
    private val createPartner: CreatePartnerUseCase,
) : ViewModel() {

    private val slug: String = savedStateHandle.get<String>(SlugArg).orEmpty()
    private val _state = MutableStateFlow(ServiceUiState(service = EcosystemServices.bySlug(slug)))
    val state: StateFlow<ServiceUiState> = _state.asStateFlow()

    init {
        // Al iniciar o cerrar sesión se vuelven a pedir las solicitudes propias.
        viewModelScope.launch {
            observeAccount().distinctUntilChanged().collect { account ->
                _state.update { it.copy(account = account) }
                load()
            }
        }
    }

    fun onAction(action: ServiceAction) {
        when (action) {
            ServiceAction.Retry -> load()
            ServiceAction.OpenForm -> openForm()
            is ServiceAction.FormChanged -> updateForm { it.copy(draft = action.change(it.draft), errors = emptyMap(), error = null) }
            ServiceAction.Submit -> submit()
            ServiceAction.DismissForm -> if (_state.value.form?.isSending != true) _state.update { it.copy(form = null) }
            ServiceAction.MessageShown -> _state.update { it.copy(message = null) }
        }
    }

    private fun load() {
        val current = _state.value
        if (current.service?.acceptsPartners != true) {
            _state.update { it.copy(isLoading = false) }
            return
        }
        _state.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            when (val result = loadPartners(slug, signedIn = current.account != null)) {
                is AppResult.Success -> _state.update { it.copy(isLoading = false, partners = result.data.partners, mine = result.data.mine) }
                is AppResult.Failure -> _state.update { it.copy(isLoading = false, error = result.error) }
            }
        }
    }

    /** El formulario arranca con el nombre y el correo de la cuenta como contacto. */
    private fun openForm() {
        val account = _state.value.account ?: return
        _state.update { it.copy(form = PartnerFormState(prefilledDraft(account.name, account.email))) }
    }

    private fun updateForm(change: (PartnerFormState) -> PartnerFormState) = _state.update { it.copy(form = it.form?.let(change)) }

    private fun submit() {
        val form = _state.value.form ?: return
        if (form.isSending) return
        val errors = PartnerFormValidator.validate(form.draft)
        if (errors.isNotEmpty()) {
            updateForm { it.copy(errors = errors) }
            return
        }
        updateForm { it.copy(isSending = true, error = null) }
        viewModelScope.launch {
            when (val result = createPartner(slug, form.draft)) {
                is AppResult.Success -> {
                    _state.update { it.copy(form = null, message = ServiceMessage.PartnerSent) }
                    load()
                }
                is AppResult.Failure -> updateForm { it.copy(isSending = false, error = result.error.message) }
            }
        }
    }
}

internal fun prefilledDraft(name: String, email: String) = PartnerDraft(contactName = name, contactEmail = email)
