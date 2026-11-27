package com.inmobiliaria.app_ariz.feature.simulator.navigation

import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.inmobiliaria.app_ariz.feature.simulator.ui.SimulatorScreen
import kotlinx.serialization.Serializable

@Serializable
data object SimulatorRoute

/** Punto de entrada público de la feature. */
fun NavGraphBuilder.simulatorScreen(onBackClick: () -> Unit, modifier: Modifier = Modifier) {
    composable<SimulatorRoute> { SimulatorScreen(onBackClick = onBackClick, modifier = modifier) }
}
