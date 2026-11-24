package com.inmobiliaria.app_ariz.feature.club.domain.model

import com.inmobiliaria.app_ariz.core.model.project.ProjectCategory

enum class ClubStatus { PENDING, PENDING_PAYMENT, ACTIVE, REJECTED, OTHER }

/** Tipo de membresía de ARIZ Club (Azul, Gold, Black, VIP...) que el equipo administra desde el panel. */
data class ClubPlan(
    val id: String,
    val name: String,
    val tagline: String,
    /** Membresía previa cuyos beneficios se heredan ("Todo lo de X +"). */
    val includes: String?,
    val benefits: List<String>,
    /** Cómo se obtiene: plus por ser cliente, o monto fijo + mensualidades. */
    val acquisition: String,
    val colorFrom: String,
    val colorTo: String,
    val ribbonColor: String,
    /** Duraciones que se pueden elegir al solicitar, en meses. */
    val durationOptions: List<Int>,
    val defaultDurationMonths: Int,
)

/** Solicitud abierta de la persona, para mostrar su estado en la tarjeta del plan. */
data class MyClubMembership(val id: String, val planId: String, val status: ClubStatus) {
    /** Mientras el equipo coordina el pago por WhatsApp, la solicitud figura "En proceso"; solo se reabre si la rechazan. */
    val isOpen: Boolean get() = status != ClubStatus.REJECTED
}

/** Proyecto ARIZ que la persona puede elegir al declarar su compra. */
data class ArizProject(val id: String, val name: String, val category: ProjectCategory)

enum class MaritalStatus(val apiValue: String) {
    SINGLE("SINGLE"),
    MARRIED("MARRIED"),
    COHABITING("COHABITING"),
    DIVORCED("DIVORCED"),
    WIDOWED("WIDOWED"),
}

/** Lo que compró el cliente; decide qué proyectos se ofrecen y si se pide la manzana. */
enum class PurchaseType(val apiValue: String, val category: ProjectCategory) {
    LOT("LOT", ProjectCategory.LOTIZACION),
    APARTMENT("APARTMENT", ProjectCategory.DEPARTAMENTOS),
}

/** Planes y solicitudes propias de la persona. */
data class ClubOverview(val plans: List<ClubPlan>, val mine: List<MyClubMembership>) {
    fun openRequestFor(planId: String): MyClubMembership? = mine.firstOrNull { it.planId == planId && it.isOpen }
}

/** Datos de la persona con sesión para precargar el formulario. */
data class ClubAccount(val name: String, val email: String)

/** Lo que se escribe en el formulario de solicitud. Los números van como texto hasta validarse. */
data class SubscriptionDraft(
    val durationMonths: Int,
    val fullName: String = "",
    val email: String = "",
    val dni: String = "",
    val phone: String = "",
    /** `AAAA-MM-DD`. */
    val birthDate: String = "",
    val maritalStatus: MaritalStatus? = null,
    val address: String = "",
    val region: String = "",
    val province: String = "",
    val district: String = "",
    val isClient: Boolean = false,
    val purchaseType: PurchaseType? = null,
    val purchaseProjectId: String = "",
    val purchaseBlock: String = "",
    val purchaseReference: String = "",
    val purchasePrice: String = "",
    val advisorName: String = "",
    val acceptTerms: Boolean = false,
)
