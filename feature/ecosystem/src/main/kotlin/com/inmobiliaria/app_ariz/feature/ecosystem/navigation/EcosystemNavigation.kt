package com.inmobiliaria.app_ariz.feature.ecosystem.navigation

import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.inmobiliaria.app_ariz.feature.ecosystem.domain.model.EcosystemService
import com.inmobiliaria.app_ariz.feature.ecosystem.ui.arclub.ArclubScreen
import com.inmobiliaria.app_ariz.feature.ecosystem.ui.hub.HubScreen
import com.inmobiliaria.app_ariz.feature.ecosystem.ui.service.ServiceScreen
import kotlinx.serialization.Serializable

/** Ecosistema ARIZ: el listado de servicios. */
@Serializable
data object EcosystemRoute

/** ARCLUB, el club social: tiene su propia página. */
@Serializable
internal data object ArclubRoute

/** Página de un servicio (`slug`: `business`, `impulsa`, `capital`...). */
@Serializable
internal data class EcosystemServiceRoute(val slug: String)

/** Abre la página de un servicio desde fuera de la feature (ARIZ Club no la usa: tiene su propia pantalla). */
fun NavController.navigateToEcosystemService(slug: String) {
    if (slug == EcosystemService.ArclubSlug) navigate(ArclubRoute) else navigate(EcosystemServiceRoute(slug))
}

/**
 * Punto de entrada público de la feature. Las salidas a otras pantallas las resuelve `:app`:
 * [onClubClick] (ARIZ Club tiene su propia pantalla), [onContactClick], [onLoginRequired] y [onSendProofClick]
 * (enviar el comprobante de pago de una empresa).
 */
fun NavGraphBuilder.ecosystemScreen(
    navController: NavController,
    onClubClick: () -> Unit,
    onContactClick: () -> Unit,
    onLoginRequired: () -> Unit,
    onSendProofClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    composable<EcosystemRoute> {
        HubScreen(
            onBackClick = { navController.popBackStack() },
            onServiceClick = { service -> if (service.isClub) onClubClick() else navController.navigateToEcosystemService(service.slug) },
            modifier = modifier,
        )
    }
    composable<ArclubRoute> {
        ArclubScreen(onBackClick = { navController.popBackStack() }, modifier = modifier)
    }
    composable<EcosystemServiceRoute> {
        ServiceScreen(
            onBackClick = { navController.popBackStack() },
            onContactClick = onContactClick,
            onLoginRequired = onLoginRequired,
            onSendProofClick = onSendProofClick,
            modifier = modifier,
        )
    }
}
