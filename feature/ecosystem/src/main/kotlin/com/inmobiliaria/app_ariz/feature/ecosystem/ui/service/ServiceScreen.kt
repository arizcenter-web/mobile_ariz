package com.inmobiliaria.app_ariz.feature.ecosystem.ui.service

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.inmobiliaria.app_ariz.core.ui.component.MessageHost
import com.inmobiliaria.app_ariz.core.ui.component.PanelEmpty
import com.inmobiliaria.app_ariz.core.ui.component.PanelPage
import com.inmobiliaria.app_ariz.feature.ecosystem.R
import com.inmobiliaria.app_ariz.feature.ecosystem.ui.form.PartnerFormSheet

/**
 * Página de un servicio del ecosistema: cómo funciona y, en Business e Impulsa, las empresas aliadas y el alta de un
 * negocio. [onLoginRequired] y las demás salidas las resuelve quien arma la app (esta feature no conoce otras pantallas).
 */
@Composable
fun ServiceScreen(
    onBackClick: () -> Unit,
    onContactClick: () -> Unit,
    onLoginRequired: () -> Unit,
    onSendProofClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ServiceViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val service = state.service
    val sentText = if (state.message == ServiceMessage.PartnerSent) stringResource(R.string.eco_msg_sent) else null

    MessageHost(message = sentText, onShown = { viewModel.onAction(ServiceAction.MessageShown) }, modifier = modifier) {
        PanelPage(
            eyebrow = stringResource(R.string.eco_eyebrow),
            title = service?.name ?: stringResource(R.string.eco_title),
            subtitle = service?.headline,
            onBackClick = onBackClick,
            backDescription = stringResource(R.string.eco_back),
        ) {
            if (service == null) {
                PanelEmpty(stringResource(R.string.eco_not_found))
            } else {
                ServiceContent(
                    state = state,
                    onAction = viewModel::onAction,
                    onContactClick = onContactClick,
                    onLoginRequired = onLoginRequired,
                    onSendProofClick = onSendProofClick,
                )
            }
        }
    }

    val form = state.form
    val account = state.account
    if (form != null && account != null) {
        PartnerFormSheet(
            form = form,
            prefilled = prefilledDraft(account.name, account.email),
            serviceName = state.service?.name.orEmpty(),
            onChange = { change -> viewModel.onAction(ServiceAction.FormChanged(change)) },
            onSubmit = { viewModel.onAction(ServiceAction.Submit) },
            onDismiss = { viewModel.onAction(ServiceAction.DismissForm) },
        )
    }
}

@Composable
private fun ColumnScope.ServiceContent(
    state: ServiceUiState,
    onAction: (ServiceAction) -> Unit,
    onContactClick: () -> Unit,
    onLoginRequired: () -> Unit,
    onSendProofClick: () -> Unit,
) {
    val service = state.service ?: return
    ServiceIntro(service)
    if (service.acceptsPartners) {
        PartnersShowcase(service.name, state, onRetry = { onAction(ServiceAction.Retry) })
        SubscribePanel(
            service = service,
            state = state,
            onSubscribe = { if (state.account != null) onAction(ServiceAction.OpenForm) else onLoginRequired() },
            onSendProof = onSendProofClick,
        )
    }
    ContactButton(onContactClick)
}
