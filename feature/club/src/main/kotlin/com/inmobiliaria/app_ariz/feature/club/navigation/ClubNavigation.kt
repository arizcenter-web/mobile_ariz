package com.inmobiliaria.app_ariz.feature.club.navigation

import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.inmobiliaria.app_ariz.feature.club.ui.ClubScreen
import kotlinx.serialization.Serializable

/** ARIZ Club: las membresías vitalicias y su solicitud. */
@Serializable
data object ClubRoute

/**
 * Punto de entrada público de la feature. [onLoginRequired] se llama al pedir una membresía sin sesión y
 * [onRewardsClick] lleva al programa de puntos y canjes; las resuelve `:app`.
 */
fun NavGraphBuilder.clubScreen(
    onBackClick: () -> Unit,
    onLoginRequired: () -> Unit,
    onRewardsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    composable<ClubRoute> {
        ClubScreen(onBackClick = onBackClick, onLoginRequired = onLoginRequired, onRewardsClick = onRewardsClick, modifier = modifier)
    }
}
