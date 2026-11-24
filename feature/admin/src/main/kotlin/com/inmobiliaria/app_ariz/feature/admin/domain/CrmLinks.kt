package com.inmobiliaria.app_ariz.feature.admin.domain

import com.inmobiliaria.app_ariz.core.common.AppError
import com.inmobiliaria.app_ariz.core.common.AppResult
import javax.inject.Inject

/** Cómo se vinculó la cuenta con la ficha del CRM. */
enum class CrmLinkMethod { EMAIL, DNI_CODE, ADMIN, OTHER }

/** Ficha del CRM a la que está vinculada una cuenta de la web. [clientName] es nulo si el CRM no respondió. */
data class CrmLink(val id: String, val crmClientId: Int, val method: CrmLinkMethod, val clientName: String?, val createdAt: String)

/** Ficha que un administrador desvinculó: no se vuelve a enlazar sola. */
data class CrmBlock(val id: String, val crmClientId: Int, val clientName: String?, val createdAt: String)

/** Cuenta de la web con sus vinculaciones al CRM. */
data class LinkedUser(
    val id: String,
    val email: String,
    val name: String,
    val emailVerified: Boolean,
    val links: List<CrmLink>,
    val blocks: List<CrmBlock>,
)

/** Reglas puras de los datos que escribe el administrador. */
object CrmLinkRules {
    private val Email = Regex("""^[^\s@]+@[^\s@]+\.[^\s@]+$""")

    fun isValidEmail(value: String): Boolean = Email.matches(value.trim())

    /** El identificador de una ficha del CRM es un entero positivo. */
    fun parseClientId(value: String): Int? = value.trim().toIntOrNull()?.takeIf { it > 0 }
}

class FindLinkedUserUseCase @Inject constructor(private val repository: AdminRepository) {
    suspend operator fun invoke(email: String): AppResult<LinkedUser> =
        if (CrmLinkRules.isValidEmail(email)) repository.findLinkedUser(email.trim().lowercase())
        else AppResult.Failure(AppError.Validation("Escribe un correo válido"))
}

class LinkCrmClientUseCase @Inject constructor(private val repository: AdminRepository) {
    suspend operator fun invoke(userId: String, clientId: String): AppResult<Unit> {
        val id = CrmLinkRules.parseClientId(clientId) ?: return AppResult.Failure(AppError.Validation("El número de ficha debe ser un entero mayor que 0"))
        return repository.linkCrmClient(userId, id)
    }
}

class UnlinkCrmClientUseCase @Inject constructor(private val repository: AdminRepository) {
    suspend operator fun invoke(linkId: String): AppResult<Unit> = repository.unlinkCrmClient(linkId)
}
