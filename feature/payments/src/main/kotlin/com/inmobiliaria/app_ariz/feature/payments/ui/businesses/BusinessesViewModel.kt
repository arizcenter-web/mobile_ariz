package com.inmobiliaria.app_ariz.feature.payments.ui.businesses

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inmobiliaria.app_ariz.core.common.AppResult
import com.inmobiliaria.app_ariz.feature.payments.domain.usecase.LoadPartnerPaymentsUseCase
import com.inmobiliaria.app_ariz.feature.payments.domain.usecase.SubmitVoucherUseCase
import com.inmobiliaria.app_ariz.feature.payments.ui.PaymentsMessage
import com.inmobiliaria.app_ariz.feature.payments.ui.voucher.VoucherSubmitter
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BusinessesViewModel @Inject constructor(
    private val loadPartners: LoadPartnerPaymentsUseCase,
    submitVoucher: SubmitVoucherUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(BusinessesUiState())
    val state: StateFlow<BusinessesUiState> = _state.asStateFlow()

    val voucher = VoucherSubmitter(submitVoucher, viewModelScope) {
        _state.update { it.copy(message = PaymentsMessage.VoucherSent) }
        load()
    }

    init {
        load()
    }

    fun onAction(action: BusinessesAction) {
        when (action) {
            BusinessesAction.Retry -> load()
            is BusinessesAction.SendProof -> voucher.open(action.target, action.description)
            BusinessesAction.MessageShown -> _state.update { it.copy(message = null) }
        }
    }

    private fun load() {
        _state.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            when (val result = loadPartners()) {
                is AppResult.Success -> _state.update { it.copy(isLoading = false, partners = result.data) }
                is AppResult.Failure -> _state.update { it.copy(isLoading = false, error = result.error) }
            }
        }
    }
}
