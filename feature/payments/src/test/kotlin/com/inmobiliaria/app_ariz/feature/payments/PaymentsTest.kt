package com.inmobiliaria.app_ariz.feature.payments

import com.inmobiliaria.app_ariz.core.common.AppError
import com.inmobiliaria.app_ariz.core.common.AppResult
import com.inmobiliaria.app_ariz.feature.payments.domain.model.PartnerPayment
import com.inmobiliaria.app_ariz.feature.payments.domain.model.PortalDocument
import com.inmobiliaria.app_ariz.feature.payments.domain.model.PortalState
import com.inmobiliaria.app_ariz.feature.payments.domain.model.VoucherTarget
import com.inmobiliaria.app_ariz.feature.payments.domain.repository.PaymentsRepository
import com.inmobiliaria.app_ariz.feature.payments.domain.usecase.ConfirmLinkCodeUseCase
import com.inmobiliaria.app_ariz.feature.payments.domain.usecase.RequestLinkCodeUseCase
import com.inmobiliaria.app_ariz.feature.payments.domain.usecase.SubmitVoucherUseCase
import com.inmobiliaria.app_ariz.feature.payments.domain.validation.PaymentsValidator
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Repositorio de mentira que solo cuenta cuántas veces se le pidió enviar algo. */
private class FakeRepository : PaymentsRepository {
    var submitted = 0
    var linkRequested = 0
    var linkConfirmed = 0

    override suspend fun loadPortal(): AppResult<PortalState> = AppResult.Success(PortalState.Unavailable)
    override suspend fun sendEmailVerification(): AppResult<Unit> = AppResult.Success(Unit)
    override suspend fun requestLinkCode(dni: String): AppResult<Unit> = AppResult.Success(Unit).also { linkRequested++ }
    override suspend fun confirmLinkCode(code: String): AppResult<Unit> = AppResult.Success(Unit).also { linkConfirmed++ }
    override suspend fun submitVoucher(target: VoucherTarget, imageUri: String, note: String?): AppResult<Unit> =
        AppResult.Success(Unit).also { submitted++ }
    override suspend fun downloadDocument(document: PortalDocument): AppResult<String> = AppResult.Success("")
    override suspend fun loadPartners(): AppResult<List<PartnerPayment>> = AppResult.Success(emptyList())
}

class PaymentsTest {

    @Test
    fun `el DNI son 8 digitos y el codigo 6`() {
        assertTrue(PaymentsValidator.isValidDni("12345678"))
        assertFalse(PaymentsValidator.isValidDni("1234567"))
        assertFalse(PaymentsValidator.isValidDni("1234567a"))
        assertTrue(PaymentsValidator.isValidLinkCode("123456"))
        assertFalse(PaymentsValidator.isValidLinkCode("12345"))
    }

    @Test
    fun `un DNI invalido no llega al backend`() = runBlocking {
        val repository = FakeRepository()
        val result = RequestLinkCodeUseCase(repository)("123")
        assertTrue(result is AppResult.Failure)
        assertEquals(0, repository.linkRequested)
    }

    @Test
    fun `un codigo invalido no llega al backend`() = runBlocking {
        val repository = FakeRepository()
        assertTrue(ConfirmLinkCodeUseCase(repository)("12") is AppResult.Failure)
        assertEquals(0, repository.linkConfirmed)
    }

    @Test
    fun `no se envia un comprobante sin imagen`() = runBlocking {
        val repository = FakeRepository()
        val result = SubmitVoucherUseCase(repository)(VoucherTarget.Payment(1), imageUri = null, note = "")
        assertEquals(AppError.Validation("Selecciona la imagen de tu comprobante"), (result as AppResult.Failure).error)
        assertEquals(0, repository.submitted)
    }

    @Test
    fun `no se envia un comentario demasiado largo`() = runBlocking {
        val repository = FakeRepository()
        val result = SubmitVoucherUseCase(repository)(VoucherTarget.Payment(1), "content://foto", "x".repeat(501))
        assertTrue(result is AppResult.Failure)
        assertEquals(0, repository.submitted)
    }

    @Test
    fun `con imagen y comentario valido se envia`() = runBlocking {
        val repository = FakeRepository()
        val result = SubmitVoucherUseCase(repository)(VoucherTarget.Partner("p1"), "content://foto", " pago de enero ")
        assertTrue(result is AppResult.Success)
        assertEquals(1, repository.submitted)
    }
}
