package com.inmobiliaria.app_ariz.feature.payments.ui.portal

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.inmobiliaria.app_ariz.core.ui.component.PanelError
import com.inmobiliaria.app_ariz.core.ui.component.PanelLoading
import com.inmobiliaria.app_ariz.feature.payments.R
import com.inmobiliaria.app_ariz.feature.payments.domain.model.PortalState

/**
 * "Mis lotes": cuotas por pagar, boletas, recibos, compras y proformas del cliente. No conoce el ViewModel: recibe el
 * estado del portal y envía acciones.
 */
@Composable
internal fun ColumnScope.LotsSection(state: PortalUiState, onAction: (PortalAction) -> Unit) {
    val portal = state.portal
    when {
        state.isLoading && portal == null -> PanelLoading()
        portal == null -> PanelError(state.error?.message.orEmpty(), stringResource(R.string.pay_retry)) { onAction(PortalAction.Retry) }
        portal is PortalState.Unavailable -> PanelError(stringResource(R.string.pay_portal_unavailable), stringResource(R.string.pay_retry)) { onAction(PortalAction.Retry) }
        portal is PortalState.NotLinked -> LinkAccountCard(portal.emailVerified, state.link, onAction)
        portal is PortalState.Ready -> {
            PendingSection(portal, onAction)
            PaidSection(portal.payments, state.downloading, onAction)
            SalesSection(portal.sales)
            QuotesSection(portal.quotes, state.downloading, onAction)
        }
    }
}
