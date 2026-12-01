package com.inmobiliaria.app_ariz.feature.ecosystem.domain.model

/** Cómo funciona un servicio del ecosistema, según la propuesta comercial de ARIZ. */
data class ServiceDetails(
    /** Cómo se paga o se contrata (monto fijo, comisiones, contrato mensual...). */
    val model: String,
    /** Qué recibe quien se une. */
    val service: String,
    /** A quién o a qué negocios alcanza. */
    val scope: List<String>,
)

/** Un servicio del ecosistema ARIZ (los mismos del web). */
data class EcosystemService(
    val slug: String,
    val name: String,
    val description: String,
    /** Frase corta que acompaña el nombre en la página del servicio. */
    val headline: String?,
    /** Color de acento propio del servicio (ARGB). */
    val accent: Long,
    /** Foto del servicio en el sitio web (`/arizclub/...`). */
    val imagePath: String,
    /** Lista públicamente a las empresas que se suscriben (Business e Impulsa). */
    val acceptsPartners: Boolean,
    /** Sin definir todavía: la página muestra "Muy pronto" en lugar de inventar información. */
    val details: ServiceDetails?,
) {
    /** ARIZ Club tiene su propia pantalla (Ariz Club); el resto usa la página de servicio. */
    val isClub: Boolean get() = slug == ClubSlug

    companion object {
        const val ClubSlug = "club"

        /** ARCLUB (el club social de Tumbes) también tiene su propia página. */
        const val ArclubSlug = "arclub"
    }
}

enum class PartnerStatus { PENDING, ACTIVE, INACTIVE, REJECTED }

/** Lo que se muestra públicamente de una empresa aliada (sin RUC ni datos internos). */
data class PublicPartner(
    val id: String,
    val businessName: String,
    val category: String,
    val description: String,
    val offer: String?,
    val whatsapp: String,
    val website: String?,
    val logoUrl: String?,
    val isFeatured: Boolean,
)

/** Solicitud propia de la persona, para mostrarle su estado en la página del servicio. */
data class MyPartner(
    val id: String,
    val serviceSlug: String,
    val businessName: String,
    val status: PartnerStatus,
    /** Último día de vigencia (`yyyy-MM-dd`); nulo si todavía no se activó. */
    val paidUntil: String?,
)

/** Empresas públicas del servicio y las solicitudes de la persona en él. */
data class ServicePartners(val partners: List<PublicPartner>, val mine: List<MyPartner>)

/** Datos de la persona con sesión, para precargar el contacto de su empresa. */
data class Account(val name: String, val email: String)

/** Lo que se escribe en el formulario de "Suscribir mi negocio". */
data class PartnerDraft(
    val businessName: String = "",
    val ruc: String = "",
    val category: String = "",
    val description: String = "",
    val offer: String = "",
    val whatsapp: String = "",
    val website: String = "",
    val socialLink: String = "",
    /** Imagen elegida de la galería; se sube al enviar. */
    val logoUri: String? = null,
    val contactName: String = "",
    val contactEmail: String = "",
    val acceptTerms: Boolean = false,
)
