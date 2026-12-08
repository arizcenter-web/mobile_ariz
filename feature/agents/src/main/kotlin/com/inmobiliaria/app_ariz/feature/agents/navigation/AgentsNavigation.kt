package com.inmobiliaria.app_ariz.feature.agents.navigation

import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.inmobiliaria.app_ariz.feature.agents.ui.profile.AgentProfileScreen
import com.inmobiliaria.app_ariz.feature.agents.ui.directory.AdvisorsScreen
import kotlinx.serialization.Serializable

/** Directorio público de asesores. */
@Serializable
data object AdvisorsRoute

/** Perfil público de un anunciante. `id` es el id (o slug) de su perfil profesional. */
@Serializable
data class AgentProfileRoute(val id: String)

/**
 * Punto de entrada publico de la feature: :app solo conoce esta funcion.
 *
 * @param onPropertyClick abrir una propiedad de su portafolio; `:app` decide cómo navegar.
 * @param onLoginRequired tocar un corazón sin sesión: llevar al usuario a iniciar sesión.
 */
fun NavGraphBuilder.agentsScreen(
    onBackClick: () -> Unit,
    onPropertyClick: (slug: String) -> Unit,
    onLoginRequired: () -> Unit,
    onAdvisorClick: (slug: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    composable<AdvisorsRoute> {
        AdvisorsScreen(onBackClick = onBackClick, onAdvisorClick = onAdvisorClick, modifier = modifier)
    }
    composable<AgentProfileRoute> {
        AgentProfileScreen(
            onBackClick = onBackClick,
            onPropertyClick = onPropertyClick,
            onLoginRequired = onLoginRequired,
            modifier = modifier,
        )
    }
}
