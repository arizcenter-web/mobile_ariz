package com.inmobiliaria.app_ariz.feature.payments.domain.model

/** Programas de membresía ARIZ. [key] es el nombre que usa el backend en sus rutas. */
enum class ArizProgram(val key: String) {
    CLUB("club"),
    BUSINESS("business"),
    IMPULSA("impulsa"),
    ;

    companion object {
        fun fromKey(key: String): ArizProgram? = entries.firstOrNull { it.key == key }
    }
}

enum class MembershipStatus { ACTIVE, PENDING_PAYMENT, REJECTED, EXPIRED, OTHER }

/** Precios de un programa. Business e Impulsa solo se pueden solicitar cuando ambos están definidos. */
data class ProgramOffer(val program: ArizProgram, val enrollmentPrice: Double?, val monthlyPrice: Double?)

/** Membresía de la persona en un programa (a lo más una por programa). */
data class ArizMembership(
    val program: ArizProgram,
    val code: String?,
    val businessName: String?,
    val status: MembershipStatus,
    /** Último día de vigencia (`yyyy-MM-dd`); nulo si todavía no se activó. */
    val expiresAt: String?,
    val rejectionReason: String?,
)

data class ClubPlan(val id: String, val name: String, val price: Double, val currency: String, val durationDays: Int)

data class MembershipOverview(
    val offers: List<ProgramOffer>,
    val memberships: List<ArizMembership>,
    val clubPlans: List<ClubPlan>,
) {
    fun membershipOf(program: ArizProgram): ArizMembership? = memberships.firstOrNull { it.program == program }

    /**
     * Se puede solicitar (o volver a solicitar) cuando no hay membresía o la anterior fue rechazada o venció. Business e
     * Impulsa además necesitan sus precios definidos; Club, al menos un plan disponible.
     */
    fun canRequest(offer: ProgramOffer): Boolean {
        val current = membershipOf(offer.program)
        val open = current == null || current.status == MembershipStatus.REJECTED || current.status == MembershipStatus.EXPIRED
        val available = when (offer.program) {
            ArizProgram.CLUB -> clubPlans.isNotEmpty()
            else -> offer.enrollmentPrice != null && offer.monthlyPrice != null
        }
        return open && available
    }
}
