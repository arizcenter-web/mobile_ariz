package com.inmobiliaria.app_ariz.feature.ecosystem.domain.model

/**
 * Catálogo de los servicios del ecosistema: el mismo contenido que `ECOSYSTEM_SERVICES` del web. Agregar un servicio
 * es agregar un elemento a [All] (no hay pantallas nuevas).
 */
object EcosystemServices {
    val All: List<EcosystemService> = listOf(
        EcosystemService(
            slug = EcosystemService.ClubSlug,
            name = "ARIZ CLUB",
            description = "Membresías vitalicias con beneficios exclusivos y un club social para quienes confían en Ariz.",
            headline = null,
            accent = 0xFFF2A900,
            imagePath = "/arizclub/club.png",
            acceptsPartners = false,
            details = null,
        ),
        EcosystemService(
            slug = EcosystemService.ArclubSlug,
            name = "ARCLUB",
            description = Arclub.Statement,
            headline = null,
            accent = 0xFFE0B13A,
            imagePath = "/arizclub/arclub.png",
            acceptsPartners = false,
            details = null,
        ),
        EcosystemService(
            slug = "business",
            name = "ARIZ BUSINESS",
            description = "Negocios de construcción, hoteles y ferreterías con precios y promociones para nuestros clientes.",
            headline = "Tu negocio, a la vista de todos los clientes de ARIZ.",
            accent = 0xFF3B8BFF,
            imagePath = "/arizclub/bussines.png",
            acceptsPartners = true,
            details = ServiceDetails(
                model = "Monto fijo por inscripción + mensualidad",
                service = "Publicidad en la web",
                scope = listOf(
                    "Negocios relacionados con construcción, hoteles y ferreterías.",
                    "Precios y promociones exclusivos para nuestros clientes.",
                ),
            ),
        ),
        EcosystemService(
            slug = "impulsa",
            name = "ARIZ IMPULSA",
            description = "Publicidad en la web para negocios y empresas de turismo, restaurantes, hoteles y casas de playa.",
            headline = "Haz crecer tu negocio con la fuerza de ARIZ.",
            accent = 0xFF1FC98A,
            imagePath = "/arizclub/impulsa.png",
            acceptsPartners = true,
            details = ServiceDetails(
                model = "Monto fijo por inscripción + mensualidad",
                service = "Publicidad en la web",
                scope = listOf(
                    "Negocios y empresas de giros como turismo, restaurantes, hoteles y casas de playa.",
                    "Negocios de crecimiento en distintos rubros, previo acuerdo con gerencia.",
                ),
            ),
        ),
        EcosystemService(
            slug = "manager-estate",
            name = "ARIZ MANAGER ESTATE",
            description = "Administración integral de propiedades y alquileres, con mantenimiento incluido.",
            headline = "Tu propiedad, administrada con objetivos.",
            accent = 0xFF9B6BFF,
            imagePath = "/arizclub/manger.png",
            acceptsPartners = false,
            details = ServiceDetails(
                model = "Contrato con pago mensual",
                service = "Administración con objetivos",
                scope = listOf(
                    "Administración integral de propiedades y alquileres.",
                    "Funciones integrales desde cero y mantenimiento.",
                ),
            ),
        ),
        EcosystemService(
            slug = "capital",
            name = "ARIZ CAPITAL",
            description = "Financiamientos hipotecarios, directos y bancarios para tu compra.",
            headline = "El financiamiento que tu compra necesita.",
            accent = 0xFFFF7A3D,
            imagePath = "/arizclub/capital.png",
            acceptsPartners = false,
            details = ServiceDetails(
                model = "Comisiones",
                service = "Venta",
                scope = listOf("Financiamientos hipotecarios.", "Financiamientos directos.", "Financiamientos bancarios."),
            ),
        ),
        EcosystemService(
            slug = "plus",
            name = "ARIZ PLUS",
            description = "Beneficios y servicios premium para una experiencia inmobiliaria superior.",
            headline = "Una experiencia inmobiliaria superior.",
            accent = 0xFFEF476F,
            imagePath = "/arizclub/plus.png",
            acceptsPartners = false,
            details = null,
        ),
    )

    fun bySlug(slug: String): EcosystemService? = All.firstOrNull { it.slug == slug }
}
