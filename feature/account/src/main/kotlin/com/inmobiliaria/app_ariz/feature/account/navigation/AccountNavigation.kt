package com.inmobiliaria.app_ariz.feature.account.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.inmobiliaria.app_ariz.feature.account.ui.account.AccountScreen
import kotlinx.serialization.Serializable

@Serializable
data object AccountRoute

/**
 * Pestaña "Cuenta": perfil, accesos del menú y cerrar sesión.
 *
 * @param onLoginClick la feature no conoce `feature:auth`; quien la registra decide a dónde ir.
 * @param menu cuadrícula de accesos (otra feature); la dibuja quien arma la app, sobre fondo claro.
 * @param bell campana de avisos (otra feature); solo se dibuja con la sesión iniciada.
 */
fun NavGraphBuilder.accountScreen(
    onLoginClick: () -> Unit,
    menu: @Composable () -> Unit,
    bell: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    composable<AccountRoute> {
        AccountScreen(onLoginClick = onLoginClick, menu = menu, bell = bell, modifier = modifier)
    }
}
