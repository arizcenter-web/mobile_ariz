package com.inmobiliaria.app_ariz.feature.payments.domain.usecase

import com.inmobiliaria.app_ariz.core.common.AppError
import com.inmobiliaria.app_ariz.core.common.AppResult
import com.inmobiliaria.app_ariz.feature.payments.domain.model.PartnerPayment
import com.inmobiliaria.app_ariz.feature.payments.domain.model.PortalDocument
import com.inmobiliaria.app_ariz.feature.payments.domain.model.PortalState
import com.inmobiliaria.app_ariz.feature.payments.domain.model.VoucherTarget
import com.inmobiliaria.app_ariz.feature.payments.domain.repository.PaymentsRepository
import com.inmobiliaria.app_ariz.feature.payments.domain.validation.PaymentsValidator
import javax.inject.Inject

class LoadPortalUseCase @Inject constructor(private val repository: PaymentsRepository) {
    suspend operator fun invoke(): AppResult<PortalState> = repository.loadPortal()
}

class LoadPartnerPaymentsUseCase @Inject constructor(private val repository: PaymentsRepository) {
    suspend operator fun invoke(): AppResult<List<PartnerPayment>> = repository.loadPartners()
}

class SendEmailVerificationUseCase @Inject constructor(private val repository: PaymentsRepository) {
    suspend operator fun invoke(): AppResult<Unit> = repository.sendEmailVerification()
}

/** Pide el código de vinculación con el DNI. Corta antes de molestar al backend si el DNI no tiene 8 dígitos. */
class RequestLinkCodeUseCase @Inject constructor(private val repository: PaymentsRepository) {
    suspend operator fun invoke(dni: String): AppResult<Unit> =
        if (PaymentsValidator.isValidDni(dni)) repository.requestLinkCode(dni)
        else AppResult.Failure(AppError.Validation("El DNI debe tener 8 dígitos"))
}

class ConfirmLinkCodeUseCase @Inject constructor(private val repository: PaymentsRepository) {
    suspend operator fun invoke(code: String): AppResult<Unit> =
        if (PaymentsValidator.isValidLinkCode(code)) repository.confirmLinkCode(code)
        else AppResult.Failure(AppError.Validation("El código tiene 6 dígitos"))
}

/** Envía una boleta o un comprobante. La validación real (contenido del archivo) la hace el servidor. */
class SubmitVoucherUseCase @Inject constructor(private val repository: PaymentsRepository) {
    suspend operator fun invoke(target: VoucherTarget, imageUri: String?, note: String): AppResult<Unit> = when {
        imageUri.isNullOrBlank() -> AppResult.Failure(AppError.Validation("Selecciona la imagen de tu comprobante"))
        !PaymentsValidator.isValidNote(note) ->
            AppResult.Failure(AppError.Validation("El comentario no puede pasar de ${PaymentsValidator.NoteMaxLength} caracteres"))
        else -> repository.submitVoucher(target, imageUri, note.trim().ifEmpty { null })
    }
}

class DownloadPortalDocumentUseCase @Inject constructor(private val repository: PaymentsRepository) {
    suspend operator fun invoke(document: PortalDocument): AppResult<String> = repository.downloadDocument(document)
}
