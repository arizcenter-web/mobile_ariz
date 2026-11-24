package com.inmobiliaria.app_ariz.feature.payments.ui.voucher

import com.inmobiliaria.app_ariz.core.common.AppResult
import com.inmobiliaria.app_ariz.feature.payments.domain.model.VoucherTarget
import com.inmobiliaria.app_ariz.feature.payments.domain.usecase.SubmitVoucherUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Lo que el usuario va preparando para enviar: a qué pago, la imagen elegida y un comentario. */
data class VoucherDraft(
    val target: VoucherTarget,
    /** Texto que recuerda de qué es el envío (concepto, empresa...). */
    val description: String,
    val imageUri: String? = null,
    val note: String = "",
    val isSending: Boolean = false,
    val error: String? = null,
) {
    /** Hay algo que se perdería al salir: una imagen elegida o un comentario escrito. */
    val isDirty: Boolean get() = imageUri != null || note.isNotBlank()
}

/**
 * Estado y lógica del envío de una boleta o comprobante. Lo comparten las pantallas de pagos del portal y de
 * empresas aliadas: cada ViewModel crea una instancia con su propio alcance y recarga sus datos en [onSent].
 */
class VoucherSubmitter(
    private val submitVoucher: SubmitVoucherUseCase,
    private val scope: CoroutineScope,
    private val onSent: () -> Unit,
) {
    private val _draft = MutableStateFlow<VoucherDraft?>(null)
    val draft: StateFlow<VoucherDraft?> = _draft.asStateFlow()

    fun open(target: VoucherTarget, description: String) {
        _draft.value = VoucherDraft(target, description)
    }

    fun onImage(uri: String) = _draft.update { it?.copy(imageUri = uri, error = null) }

    fun onNote(value: String) = _draft.update { it?.copy(note = value, error = null) }

    fun dismiss() {
        if (_draft.value?.isSending == true) return
        _draft.value = null
    }

    fun send() {
        val current = _draft.value ?: return
        if (current.isSending) return
        _draft.update { it?.copy(isSending = true, error = null) }
        scope.launch {
            when (val result = submitVoucher(current.target, current.imageUri, current.note)) {
                is AppResult.Success -> {
                    _draft.value = null
                    onSent()
                }
                is AppResult.Failure -> _draft.update { it?.copy(isSending = false, error = result.error.message) }
            }
        }
    }
}
