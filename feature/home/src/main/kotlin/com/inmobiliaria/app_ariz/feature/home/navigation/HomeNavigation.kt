package com.inmobiliaria.app_ariz.feature.home.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.inmobiliaria.app_ariz.feature.home.ui.HomeScreen
import kotlinx.serialization.Serializable

@Serializable
data object HomeRoute

/**
 * Lugares a los que el inicio puede llevar al usuario. Home no conoce las demás features: solo
 * pide ir a un destino y `:app` decide a qué pantalla corresponde.
 */
enum class HomeDestination { SEARCH, PROJECTS, SELL, CLUB, INVESTMENTS, BUILD, SIMULATOR, REGISTER, SERVICES, PUBLISH, JOIN_REWARDS }

/**
 * Punto de entrada publico de la feature: :app solo conoce esta funcion. [ecosystemSection] es la fila de servicios
 * ARIZ, que pertenece a otra feature y por eso la dibuja quien arma la app. [canShowWelcome] es `false` mientras la
 * animación de entrada sigue en pantalla: los avisos de bienvenida esperan a que termine.
 */
fun NavGraphBuilder.homeScreen(
    onDestinationClick: (HomeDestination) -> Unit,
    onPropertyClick: (slug: String) -> Unit,
    onProjectClick: (slug: String) -> Unit,
    onLoginRequired: () -> Unit,
    ecosystemSection: @Composable () -> Unit,
    canShowWelcome: () -> Boolean,
    modifier: Modifier = Modifier,
) {
    composable<HomeRoute> {
        HomeScreen(
            onDestinationClick = onDestinationClick,
            onPropertyClick = onPropertyClick,
            onProjectClick = onProjectClick,
            onLoginRequired = onLoginRequired,
            ecosystemSection = ecosystemSection,
            canShowWelcome = canShowWelcome,
            modifier = modifier,
        )
    }
}
