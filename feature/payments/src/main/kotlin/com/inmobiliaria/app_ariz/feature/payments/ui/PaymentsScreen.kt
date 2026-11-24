package com.inmobiliaria.app_ariz.feature.payments.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.inmobiliaria.app_ariz.core.designsystem.component.ArizPrimaryButton
import com.inmobiliaria.app_ariz.core.designsystem.component.ArizSecondaryButton
import com.inmobiliaria.app_ariz.core.ui.component.MessageHost
import com.inmobiliaria.app_ariz.core.ui.component.PanelPage
import com.inmobiliaria.app_ariz.feature.payments.R
import com.inmobiliaria.app_ariz.feature.payments.navigation.PaymentsTab
import com.inmobiliaria.app_ariz.feature.payments.ui.businesses.BusinessesAction
import com.inmobiliaria.app_ariz.feature.payments.ui.businesses.BusinessesSection
import com.inmobiliaria.app_ariz.feature.payments.ui.businesses.BusinessesViewModel
import com.inmobiliaria.app_ariz.feature.payments.ui.membership.MembershipAction
import com.inmobiliaria.app_ariz.feature.payments.ui.membership.MembershipSection
import com.inmobiliaria.app_ariz.feature.payments.ui.membership.MembershipViewModel
import com.inmobiliaria.app_ariz.feature.payments.ui.membership.RequestSheet
import com.inmobiliaria.app_ariz.feature.payments.ui.portal.LotsSection
import com.inmobiliaria.app_ariz.feature.payments.ui.portal.PortalAction
import com.inmobiliaria.app_ariz.feature.payments.ui.portal.PortalViewModel
import com.inmobiliaria.app_ariz.feature.payments.ui.voucher.VoucherDraft
import com.inmobiliaria.app_ariz.feature.payments.ui.voucher.VoucherSheet
import com.inmobiliaria.app_ariz.feature.payments.ui.voucher.VoucherSubmitter

/**
 * "Mis pagos" con dos secciones: **Mi membresía** (Club, Business e Impulsa, y los comprobantes de tus empresas) y
 * **Mis lotes** (cuotas, boletas, recibos, compras y proformas). Cada una tiene su ViewModel; esta pantalla solo las
 * junta, muestra el aviso que toque y las hojas de envío.
 */
@Composable
fun PaymentsScreen(
    initialTab: PaymentsTab,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    lots: PortalViewModel = hiltViewModel(),
    membership: MembershipViewModel = hiltViewModel(),
    businesses: BusinessesViewModel = hiltViewModel(),
) {
    var tab by rememberSaveable { mutableStateOf(initialTab) }
    val lotsState by lots.state.collectAsStateWithLifecycle()
    val membershipState by membership.state.collectAsStateWithLifecycle()
    val businessesState by businesses.state.collectAsStateWithLifecycle()
    val lotsDraft by lots.voucher.draft.collectAsStateWithLifecycle()
    val businessesDraft by businesses.voucher.draft.collectAsStateWithLifecycle()

    val context = LocalContext.current
    LaunchedEffect(Unit) { lots.filesToOpen.collect { openPdf(context, it) } }

    val message = lotsState.message ?: membershipState.message ?: businessesState.message
    MessageHost(
        message = message.text(),
        onShown = {
            lots.onAction(PortalAction.MessageShown)
            membership.onAction(MembershipAction.MessageShown)
            businesses.onAction(BusinessesAction.MessageShown)
        },
        modifier = modifier,
    ) {
        PanelPage(
            eyebrow = stringResource(R.string.pay_eyebrow),
            title = stringResource(R.string.pay_title),
            subtitle = stringResource(R.string.pay_subtitle),
            onBackClick = onBackClick,
            backDescription = stringResource(R.string.pay_back),
        ) {
            TabSwitch(selected = tab, onSelect = { tab = it })
            when (tab) {
                PaymentsTab.MEMBERSHIP -> {
                    MembershipSection(membershipState, membership::onAction)
                    BusinessesSection(businessesState, businesses::onAction)
                }
                PaymentsTab.LOTS -> LotsSection(lotsState, lots::onAction)
            }
        }
    }

    membershipState.request?.let { RequestSheet(it, membership::onAction) }
    VoucherSheetFor(lotsDraft, lots.voucher)
    VoucherSheetFor(businessesDraft, businesses.voucher)
}

@Composable
private fun VoucherSheetFor(draft: VoucherDraft?, submitter: VoucherSubmitter) {
    draft?.let {
        VoucherSheet(
            draft = it,
            onImage = submitter::onImage,
            onNote = submitter::onNote,
            onSend = submitter::send,
            onDismiss = submitter::dismiss,
        )
    }
}

/** Selector de sección: la elegida va en azul y la otra en blanco. */
@Composable
private fun TabSwitch(selected: PaymentsTab, onSelect: (PaymentsTab) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        PaymentsTab.entries.forEach { tab ->
            val label = stringResource(if (tab == PaymentsTab.MEMBERSHIP) R.string.pay_tab_membership else R.string.pay_tab_lots)
            val modifier = Modifier.weight(1f)
            if (tab == selected) {
                ArizPrimaryButton(text = label, onClick = { onSelect(tab) }, modifier = modifier)
            } else {
                ArizSecondaryButton(onClick = { onSelect(tab) }, modifier = modifier) { Text(label) }
            }
        }
    }
}
