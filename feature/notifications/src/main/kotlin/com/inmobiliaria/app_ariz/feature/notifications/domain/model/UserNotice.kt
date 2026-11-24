package com.inmobiliaria.app_ariz.feature.notifications.domain.model

/** Aviso dentro de la app (la "campana"): pago aprobado, comprobante rechazado, membresía activa... */
data class UserNotice(
    val id: String,
    /** Clave del evento (`PAYMENT_APPROVED`, `PARTNER_PAYMENT_REJECTED`...): decide a dónde lleva el aviso. */
    val type: String,
    val title: String,
    val body: String,
    /** Ruta del web a la que apunta el aviso (`/panel/client/payments`); la app la traduce a su pantalla. */
    val link: String?,
    val isRead: Boolean,
    val createdAtMillis: Long?,
)
