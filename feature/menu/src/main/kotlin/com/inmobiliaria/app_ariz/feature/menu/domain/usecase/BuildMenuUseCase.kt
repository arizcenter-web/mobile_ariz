package com.inmobiliaria.app_ariz.feature.menu.domain.usecase

import com.inmobiliaria.app_ariz.core.model.Role
import com.inmobiliaria.app_ariz.feature.menu.domain.model.MenuDestination
import com.inmobiliaria.app_ariz.feature.menu.domain.model.MenuSection
import com.inmobiliaria.app_ariz.feature.menu.domain.model.MenuSectionKind
import javax.inject.Inject

/**
 * Arma el menú según quién usa la app. [role] es `null` cuando no hay sesión.
 *
 * - Todos: lo público (propiedades, proyectos, mapa, club, inversiones, ecosistema, información).
 * - Con sesión: favoritos y avisos.
 * - Cliente: sus pagos (membresía y lotes) y su panel. Profesional: su panel. Administrador: su panel y la bandeja de
 *   pagos de aliadas.
 */
class BuildMenuUseCase @Inject constructor() {
    operator fun invoke(role: Role?): List<MenuSection> {
        val explore = MenuSection(
            MenuSectionKind.EXPLORE,
            listOf(
                MenuDestination.PROPERTIES,
                MenuDestination.PROJECTS,
                MenuDestination.MAP,
                MenuDestination.ADVISORS,
                MenuDestination.CLUB,
                MenuDestination.REWARDS,
                MenuDestination.INVESTMENTS,
                MenuDestination.ECOSYSTEM,
                MenuDestination.INFO,
                MenuDestination.SIMULATOR,
            ),
        )
        if (role == null) {
            return listOf(explore)
        }
        val mine = buildList {
            add(MenuDestination.FAVORITES)
            if (role == Role.USER) add(MenuDestination.PAYMENTS)
            add(MenuDestination.NOTICES)
        }
        val management = when (role) {
            Role.USER -> listOf(MenuDestination.PANEL_CUSTOMER)
            Role.REAL_ESTATE -> listOf(MenuDestination.PANEL_PROFESSIONAL)
            Role.ADMIN -> listOf(MenuDestination.PANEL_ADMIN, MenuDestination.ADMIN_PARTNER_PAYMENTS)
        }
        return listOf(explore, MenuSection(MenuSectionKind.MY_ACCOUNT, mine), MenuSection(MenuSectionKind.MANAGEMENT, management))
    }
}
