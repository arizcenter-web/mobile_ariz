package com.inmobiliaria.app_ariz.feature.payments.domain.repository

import com.inmobiliaria.app_ariz.core.common.AppResult
import com.inmobiliaria.app_ariz.feature.payments.domain.model.PartnerPayment
import com.inmobiliaria.app_ariz.feature.payments.domain.model.PortalDocument
import com.inmobiliaria.app_ariz.feature.payments.domain.model.PortalState
import com.inmobiliaria.app_ariz.feature.payments.domain.model.VoucherTarget

/** Pagos del usuario: portal de compras del CRM y comprobantes de las empresas aliadas. Usa la sesión. */
interface PaymentsRepository {
    suspend fun loadPortal(): AppResult<PortalState>

    suspend fun sendEmailVerification(): AppResult<Unit>

    suspend fun requestLinkCode(dni: String): AppResult<Unit>

    suspend fun confirmLinkCode(code: String): AppResult<Unit>

    /** Envía la imagen de [imageUri] como boleta o comprobante de [target]. */
    suspend fun submitVoucher(target: VoucherTarget, imageUri: String, note: String?): AppResult<Unit>

    /** Descarga el PDF y devuelve la ruta del archivo en la caché de la app. */
    suspend fun downloadDocument(document: PortalDocument): AppResult<String>

    suspend fun loadPartners(): AppResult<List<PartnerPayment>>
}
