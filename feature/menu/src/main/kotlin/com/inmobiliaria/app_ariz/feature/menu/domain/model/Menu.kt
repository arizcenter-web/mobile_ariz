package com.inmobiliaria.app_ariz.feature.menu.domain.model

/**
 * A dónde puede llevar un acceso del menú. La feature no conoce las demás pantallas: `:app` traduce cada destino
 * a su ruta.
 */
enum class MenuDestination {
    PROPERTIES,
    PROJECTS,
    MAP, ADVISORS,
    CLUB,
    REWARDS,
    INVESTMENTS,
    ECOSYSTEM,
    FAVORITES,
    PAYMENTS,
    NOTICES,
    PANEL_CUSTOMER,
    PANEL_PROFESSIONAL,
    PANEL_ADMIN,
    ADMIN_PARTNER_PAYMENTS,
    INFO,
    SIMULATOR,
}

/** Grupos en los que se ordena el menú. */
enum class MenuSectionKind { EXPLORE, MY_ACCOUNT, MANAGEMENT }

data class MenuSection(val kind: MenuSectionKind, val items: List<MenuDestination>)

/** Lo que muestra el menú: sus accesos. [isRestoring] es el arranque, mientras se valida la sesión. */
data class MenuContent(val isRestoring: Boolean, val sections: List<MenuSection>)
