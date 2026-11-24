package com.inmobiliaria.app_ariz.navigation

/** Pantalla de la app a la que lleva un aviso. */
internal enum class NoticeTarget { LOT_PAYMENTS, MEMBERSHIP_PAYMENTS, CUSTOMER_PANEL, PROFESSIONAL_PANEL }

/**
 * Traduce el enlace del web de un aviso (`/panel/client/payments`...) a una pantalla de la app. Los avisos de empresas
 * aliadas (`PARTNER_*`) y de ARIZ Club (`CLUB_*`) apuntan a "Mi membresía" en el web, que en la app es la sección Mi membresía de Mis pagos. Devuelve `null` si el
 * enlace no tiene pantalla equivalente: el aviso se queda en la lista.
 */
internal fun noticeTarget(type: String, link: String?): NoticeTarget? = when {
    link == null -> null
    link.startsWith("/panel/client/payments") -> NoticeTarget.LOT_PAYMENTS
    link.startsWith("/panel/client/membership") ->
        if (type.startsWith("PARTNER") || type.startsWith("CLUB")) NoticeTarget.MEMBERSHIP_PAYMENTS else NoticeTarget.CUSTOMER_PANEL
    link.startsWith("/panel/owner/subscription") -> NoticeTarget.PROFESSIONAL_PANEL
    else -> null
}
