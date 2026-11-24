package com.inmobiliaria.app_ariz.feature.notifications.navigation

import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.inmobiliaria.app_ariz.feature.notifications.ui.list.NoticesScreen
import kotlinx.serialization.Serializable

/** Lista de avisos del usuario (la campana). */
@Serializable
data object NoticesRoute

/**
 * Punto de entrada público de la feature. [onOpenNotice] recibe el tipo y el enlace del aviso tocado: `:app` los
 * traduce a la pantalla correspondiente.
 */
fun NavGraphBuilder.noticesScreen(
    onBackClick: () -> Unit,
    onOpenNotice: (type: String, link: String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    composable<NoticesRoute> { NoticesScreen(onBackClick = onBackClick, onOpenNotice = onOpenNotice, modifier = modifier) }
}
