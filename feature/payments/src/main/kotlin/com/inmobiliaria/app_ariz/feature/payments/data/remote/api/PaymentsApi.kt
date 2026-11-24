package com.inmobiliaria.app_ariz.feature.payments.data.remote.api

import com.inmobiliaria.app_ariz.feature.payments.data.remote.dto.LinkCodeRequest
import com.inmobiliaria.app_ariz.feature.payments.data.remote.dto.LinkConfirmRequest
import com.inmobiliaria.app_ariz.feature.payments.data.remote.dto.PartnerPaymentDto
import com.inmobiliaria.app_ariz.feature.payments.data.remote.dto.PortalOverviewDto
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Streaming
import retrofit2.http.Url

/** Endpoints de pagos del usuario con sesión: el portal del CRM (rutas `portal`) y las empresas aliadas (`partner-payments`). */
internal interface PaymentsApi {

    @GET("portal/overview")
    suspend fun overview(): PortalOverviewDto

    /** Envía al correo de la cuenta el enlace para verificarlo (se confirma en el navegador). */
    @POST("auth/email-verification/send")
    suspend fun sendEmailVerification(): ResponseBody

    @POST("portal/link/request-code")
    suspend fun requestLinkCode(@Body body: LinkCodeRequest): ResponseBody

    @POST("portal/link/confirm")
    suspend fun confirmLinkCode(@Body body: LinkConfirmRequest): ResponseBody

    /** Boleta de un pago, de la siguiente cuota o comprobante de una empresa: solo cambia la ruta ([path]). */
    @Multipart
    @POST
    suspend fun uploadVoucher(
        @Url path: String,
        @Part file: MultipartBody.Part,
        @Part("note") note: RequestBody?,
    ): ResponseBody

    @Streaming
    @GET
    suspend fun document(@Url path: String): ResponseBody

    @GET("partner-payments/mine")
    suspend fun partners(): List<PartnerPaymentDto>
}
