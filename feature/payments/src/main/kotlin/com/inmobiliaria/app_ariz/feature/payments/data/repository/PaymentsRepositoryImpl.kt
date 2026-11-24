package com.inmobiliaria.app_ariz.feature.payments.data.repository

import android.content.Context
import com.inmobiliaria.app_ariz.core.common.AppResult
import com.inmobiliaria.app_ariz.core.common.map
import com.inmobiliaria.app_ariz.core.media.MediaRepository
import com.inmobiliaria.app_ariz.core.network.safeApiCall
import com.inmobiliaria.app_ariz.feature.payments.data.mapper.toDomain
import com.inmobiliaria.app_ariz.feature.payments.data.remote.api.PaymentsApi
import com.inmobiliaria.app_ariz.feature.payments.data.remote.dto.LinkCodeRequest
import com.inmobiliaria.app_ariz.feature.payments.data.remote.dto.LinkConfirmRequest
import com.inmobiliaria.app_ariz.feature.payments.domain.model.PartnerPayment
import com.inmobiliaria.app_ariz.feature.payments.domain.model.PortalDocument
import com.inmobiliaria.app_ariz.feature.payments.domain.model.PortalState
import com.inmobiliaria.app_ariz.feature.payments.domain.model.VoucherTarget
import com.inmobiliaria.app_ariz.feature.payments.domain.repository.PaymentsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import javax.inject.Inject

private const val CacheFolder = "payment-files"

internal class PaymentsRepositoryImpl @Inject constructor(
    private val api: PaymentsApi,
    private val media: MediaRepository,
    @ApplicationContext private val context: Context,
) : PaymentsRepository {

    override suspend fun loadPortal(): AppResult<PortalState> = safeApiCall { api.overview() }.map { it.toDomain() }

    override suspend fun sendEmailVerification(): AppResult<Unit> = safeApiCall { api.sendEmailVerification() }.map { }

    override suspend fun requestLinkCode(dni: String): AppResult<Unit> =
        safeApiCall { api.requestLinkCode(LinkCodeRequest(dni)) }.map { }

    override suspend fun confirmLinkCode(code: String): AppResult<Unit> =
        safeApiCall { api.confirmLinkCode(LinkConfirmRequest(code)) }.map { }

    override suspend fun submitVoucher(target: VoucherTarget, imageUri: String, note: String?): AppResult<Unit> {
        val bytes = when (val read = media.readImageForUpload(imageUri)) {
            is AppResult.Failure -> return read
            is AppResult.Success -> read.data
        }
        val file = MultipartBody.Part.createFormData("file", "comprobante.jpg", bytes.toRequestBody("image/jpeg".toMediaType()))
        val noteBody = note?.toRequestBody("text/plain".toMediaType())
        return safeApiCall { api.uploadVoucher(target.path(), file, noteBody) }.map { }
    }

    override suspend fun downloadDocument(document: PortalDocument): AppResult<String> = safeApiCall {
        withContext(Dispatchers.IO) {
            val (path, name) = document.pathAndName()
            val dir = File(context.cacheDir, CacheFolder).apply { mkdirs() }
            val file = File(dir, name)
            api.document(path).byteStream().use { input -> file.outputStream().use { input.copyTo(it) } }
            file.absolutePath
        }
    }

    override suspend fun loadPartners(): AppResult<List<PartnerPayment>> =
        safeApiCall { api.partners() }.map { list -> list.map { it.toDomain() } }
}

private fun VoucherTarget.path(): String = when (this) {
    is VoucherTarget.Payment -> "portal/payments/$id/voucher"
    is VoucherTarget.Installment -> "portal/installments/$id/voucher"
    is VoucherTarget.Partner -> "partner-payments/$id/proofs"
}

private fun PortalDocument.pathAndName(): Pair<String, String> = when (this) {
    is PortalDocument.Receipt -> "portal/payments/$paymentId/receipt" to "Recibo-$paymentId.pdf"
    is PortalDocument.Quote -> "portal/quotes/$quoteId/pdf" to "Proforma-$quoteId.pdf"
}
