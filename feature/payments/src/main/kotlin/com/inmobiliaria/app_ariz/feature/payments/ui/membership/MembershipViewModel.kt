package com.inmobiliaria.app_ariz.feature.payments.ui.membership

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inmobiliaria.app_ariz.core.common.AppResult
import com.inmobiliaria.app_ariz.feature.payments.domain.model.ArizProgram
import com.inmobiliaria.app_ariz.feature.payments.domain.usecase.LoadMembershipsUseCase
import com.inmobiliaria.app_ariz.feature.payments.domain.usecase.RequestBusinessMembershipUseCase
import com.inmobiliaria.app_ariz.feature.payments.domain.usecase.RequestClubMembershipUseCase
import com.inmobiliaria.app_ariz.feature.payments.ui.PaymentsMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val BusinessNameLimit = 150

@HiltViewModel
class MembershipViewModel @Inject constructor(
    private val loadMemberships: LoadMembershipsUseCase,
    private val requestBusiness: RequestBusinessMembershipUseCase,
    private val requestClub: RequestClubMembershipUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(MembershipUiState())
    val state: StateFlow<MembershipUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun onAction(action: MembershipAction) {
        when (action) {
            MembershipAction.Retry -> load()
            is MembershipAction.StartBusiness -> _state.update { it.copy(request = RequestDraft(action.program)) }
            is MembershipAction.StartClub -> _state.update { it.copy(request = RequestDraft(ArizProgram.CLUB, plan = action.plan)) }
            is MembershipAction.BusinessNameChanged -> updateRequest { it.copy(businessName = action.value.take(BusinessNameLimit), error = null) }
            is MembershipAction.ImageChosen -> updateRequest { it.copy(imageUri = action.uri, error = null) }
            MembershipAction.Send -> send()
            MembershipAction.Dismiss -> if (_state.value.request?.isSending != true) _state.update { it.copy(request = null) }
            MembershipAction.MessageShown -> _state.update { it.copy(message = null) }
        }
    }

    private fun load() {
        _state.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            when (val result = loadMemberships()) {
                is AppResult.Success -> _state.update { it.copy(isLoading = false, overview = result.data) }
                is AppResult.Failure -> _state.update { it.copy(isLoading = false, error = result.error) }
            }
        }
    }

    private fun updateRequest(change: (RequestDraft) -> RequestDraft) = _state.update { state ->
        state.copy(request = state.request?.let(change))
    }

    private fun send() {
        val draft = _state.value.request ?: return
        if (draft.isSending) return
        updateRequest { it.copy(isSending = true, error = null) }
        viewModelScope.launch {
            val result = if (draft.program == ArizProgram.CLUB) {
                draft.plan?.let { requestClub(it, draft.imageUri) } ?: return@launch
            } else {
                requestBusiness(draft.program, draft.businessName, draft.imageUri)
            }
            when (result) {
                is AppResult.Success -> {
                    _state.update { it.copy(request = null, message = PaymentsMessage.RequestSent) }
                    load()
                }
                is AppResult.Failure -> updateRequest { it.copy(isSending = false, error = result.error.message) }
            }
        }
    }
}
