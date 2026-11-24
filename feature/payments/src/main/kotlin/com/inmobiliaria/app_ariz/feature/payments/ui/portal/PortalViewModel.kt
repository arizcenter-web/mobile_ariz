package com.inmobiliaria.app_ariz.feature.payments.ui.portal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inmobiliaria.app_ariz.core.common.AppResult
import com.inmobiliaria.app_ariz.feature.payments.domain.model.PortalDocument
import com.inmobiliaria.app_ariz.feature.payments.domain.usecase.ConfirmLinkCodeUseCase
import com.inmobiliaria.app_ariz.feature.payments.domain.usecase.DownloadPortalDocumentUseCase
import com.inmobiliaria.app_ariz.feature.payments.domain.usecase.LoadPortalUseCase
import com.inmobiliaria.app_ariz.feature.payments.domain.usecase.RequestLinkCodeUseCase
import com.inmobiliaria.app_ariz.feature.payments.domain.usecase.SendEmailVerificationUseCase
import com.inmobiliaria.app_ariz.feature.payments.domain.usecase.SubmitVoucherUseCase
import com.inmobiliaria.app_ariz.feature.payments.ui.PaymentsMessage
import com.inmobiliaria.app_ariz.feature.payments.ui.voucher.VoucherSubmitter
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PortalViewModel @Inject constructor(
    private val loadPortal: LoadPortalUseCase,
    private val requestLinkCode: RequestLinkCodeUseCase,
    private val confirmLinkCode: ConfirmLinkCodeUseCase,
    private val sendVerification: SendEmailVerificationUseCase,
    private val downloadDocument: DownloadPortalDocumentUseCase,
    submitVoucher: SubmitVoucherUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(PortalUiState())
    val state: StateFlow<PortalUiState> = _state.asStateFlow()

    val voucher = VoucherSubmitter(submitVoucher, viewModelScope) {
        _state.update { it.copy(message = PaymentsMessage.VoucherSent) }
        load()
    }

    private val openFile = Channel<String>(Channel.BUFFERED)

    /** Ruta de un PDF ya descargado, para que la pantalla lo abra una sola vez. */
    val filesToOpen: Flow<String> = openFile.receiveAsFlow()

    init {
        load()
    }

    fun onAction(action: PortalAction) {
        when (action) {
            PortalAction.Retry -> load()
            is PortalAction.DniChanged -> updateLink { it.copy(dni = action.value.filter(Char::isDigit).take(8), error = null) }
            is PortalAction.CodeChanged -> updateLink { it.copy(code = action.value.filter(Char::isDigit).take(6), error = null) }
            PortalAction.SendVerification -> sendVerificationEmail()
            PortalAction.RequestCode -> requestCode()
            PortalAction.ConfirmCode -> confirm()
            PortalAction.ChangeDni -> updateLink { it.copy(step = LinkStep.DNI, code = "", error = null) }
            is PortalAction.SendVoucher -> voucher.open(action.target, action.description)
            is PortalAction.OpenDocument -> download(action.document)
            PortalAction.MessageShown -> _state.update { it.copy(message = null) }
        }
    }

    private fun load() {
        _state.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            when (val result = loadPortal()) {
                is AppResult.Success -> _state.update { it.copy(isLoading = false, portal = result.data) }
                is AppResult.Failure -> _state.update { it.copy(isLoading = false, error = result.error) }
            }
        }
    }

    private fun updateLink(change: (LinkUiState) -> LinkUiState) = _state.update { it.copy(link = change(it.link)) }

    private fun sendVerificationEmail() {
        if (_state.value.link.isSendingVerification) return
        updateLink { it.copy(isSendingVerification = true) }
        viewModelScope.launch {
            val message = when (val result = sendVerification()) {
                is AppResult.Success -> PaymentsMessage.VerificationSent
                is AppResult.Failure -> PaymentsMessage.Failure(result.error.message)
            }
            _state.update { it.copy(link = it.link.copy(isSendingVerification = false), message = message) }
        }
    }

    private fun requestCode() {
        val link = _state.value.link
        if (link.isBusy) return
        updateLink { it.copy(isBusy = true, error = null) }
        viewModelScope.launch {
            when (val result = requestLinkCode(link.dni)) {
                is AppResult.Success -> {
                    updateLink { it.copy(isBusy = false, step = LinkStep.CODE) }
                    _state.update { it.copy(message = PaymentsMessage.LinkCodeSent) }
                }
                is AppResult.Failure -> updateLink { it.copy(isBusy = false, error = result.error.message) }
            }
        }
    }

    private fun confirm() {
        val link = _state.value.link
        if (link.isBusy) return
        updateLink { it.copy(isBusy = true, error = null) }
        viewModelScope.launch {
            when (val result = confirmLinkCode(link.code)) {
                is AppResult.Success -> {
                    _state.update { it.copy(link = LinkUiState(), message = PaymentsMessage.Linked) }
                    load()
                }
                is AppResult.Failure -> updateLink { it.copy(isBusy = false, error = result.error.message) }
            }
        }
    }

    private fun download(document: PortalDocument) {
        if (_state.value.downloading != null) return
        _state.update { it.copy(downloading = document) }
        viewModelScope.launch {
            when (val result = downloadDocument(document)) {
                is AppResult.Success -> {
                    _state.update { it.copy(downloading = null) }
                    openFile.send(result.data)
                }
                is AppResult.Failure -> _state.update { it.copy(downloading = null, message = PaymentsMessage.Failure(result.error.message)) }
            }
        }
    }
}
