package com.inmobiliaria.app_ariz.feature.payments.navigation

import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.inmobiliaria.app_ariz.feature.payments.ui.PaymentsScreen
import kotlinx.serialization.Serializable

/**
 * "Mis pagos". [tab] elige la sección con la que abre: la membresía (y sus empresas) o los lotes. Los avisos de pagos de
 * lotes abren **Mis lotes**; los de membresía y empresas, **Mi membresía**.
 */
@Serializable
data class PaymentsRoute(val tab: PaymentsTab = PaymentsTab.MEMBERSHIP)

/** Punto de entrada público de la feature: :app solo conoce esta función y [PaymentsRoute]. */
fun NavGraphBuilder.paymentsScreen(onBackClick: () -> Unit, modifier: Modifier = Modifier) {
    composable<PaymentsRoute> { entry ->
        PaymentsScreen(initialTab = entry.toRoute<PaymentsRoute>().tab, onBackClick = onBackClick, modifier = modifier)
    }
}
