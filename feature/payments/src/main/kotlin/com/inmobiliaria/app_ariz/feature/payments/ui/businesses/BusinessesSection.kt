package com.inmobiliaria.app_ariz.feature.payments.ui.businesses

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.inmobiliaria.app_ariz.core.designsystem.component.ArizPrimaryButton
import com.inmobiliaria.app_ariz.core.designsystem.component.ArizSecondaryButton
import com.inmobiliaria.app_ariz.core.designsystem.theme.ArizColors
import com.inmobiliaria.app_ariz.core.ui.component.PanelCard
import com.inmobiliaria.app_ariz.core.ui.component.PanelError
import com.inmobiliaria.app_ariz.core.ui.component.PanelLoading
import com.inmobiliaria.app_ariz.core.ui.component.StatusPill
import com.inmobiliaria.app_ariz.feature.payments.R
import com.inmobiliaria.app_ariz.feature.payments.domain.model.PartnerPayment
import com.inmobiliaria.app_ariz.feature.payments.domain.model.PartnerStatus
import com.inmobiliaria.app_ariz.feature.payments.domain.model.ReviewStatus
import com.inmobiliaria.app_ariz.feature.payments.domain.model.VoucherTarget
import com.inmobiliaria.app_ariz.core.common.formatDay
import com.inmobiliaria.app_ariz.feature.payments.ui.partnerStatusColor
import com.inmobiliaria.app_ariz.feature.payments.ui.partnerStatusLabel
import com.inmobiliaria.app_ariz.feature.payments.ui.reviewColor
import com.inmobiliaria.app_ariz.feature.payments.ui.reviewLabel
import com.inmobiliaria.app_ariz.feature.payments.ui.serviceLabel
import com.inmobiliaria.app_ariz.core.common.todayLima

/**
 * "Mis empresas": vigencia de cada empresa aliada y envío del comprobante de su inscripción o mensualidad. No muestra
 * nada si la persona no tiene empresas.
 */
@Composable
internal fun ColumnScope.BusinessesSection(state: BusinessesUiState, onAction: (BusinessesAction) -> Unit) {
    when {
        state.isLoading && state.partners.isEmpty() -> PanelLoading()
        state.error != null && state.partners.isEmpty() ->
            PanelError(state.error.message, stringResource(R.string.pay_retry)) { onAction(BusinessesAction.Retry) }
        state.partners.isEmpty() -> Unit
        else -> {
            Text(
                stringResource(R.string.pay_businesses_title),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                color = ArizColors.Brand,
            )
            Text(stringResource(R.string.pay_businesses_subtitle), style = MaterialTheme.typography.bodySmall, color = ArizColors.Muted)
            state.partners.forEach { PartnerCard(it, onAction) }
        }
    }
}

@Composable
private fun PartnerCard(partner: PartnerPayment, onAction: (BusinessesAction) -> Unit) {
    val service = serviceLabel(partner.serviceSlug)
    PanelCard {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(partner.businessName, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = ArizColors.Ink)
                Text(service, style = MaterialTheme.typography.bodySmall, color = ArizColors.Muted)
            }
            StatusPill(partnerStatusLabel(partner.status), partnerStatusColor(partner.status))
        }
        Text(validityText(partner), style = MaterialTheme.typography.bodyMedium, color = ArizColors.Ink)

        partner.proof?.let { proof ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    stringResource(R.string.pay_last_proof, formatDay(proof.createdAt)),
                    style = MaterialTheme.typography.bodySmall,
                    color = ArizColors.Muted,
                )
                StatusPill(reviewLabel(proof.status), reviewColor(proof.status))
            }
            if (proof.status == ReviewStatus.REJECTED) {
                proof.rejectionReason?.let { Text(stringResource(R.string.pay_reason, it), style = MaterialTheme.typography.bodySmall, color = ArizColors.Error) }
            }
        }

        if (partner.canSubmit) {
            val rejected = partner.proof?.status == ReviewStatus.REJECTED
            val label = stringResource(
                when {
                    rejected -> R.string.pay_send_another_proof
                    partner.status == PartnerStatus.PENDING -> R.string.pay_send_enrollment
                    else -> R.string.pay_send_monthly
                },
            )
            val onClick = { onAction(BusinessesAction.SendProof(VoucherTarget.Partner(partner.id), "${partner.businessName} · $service")) }
            if (rejected) {
                ArizSecondaryButton(onClick = onClick, modifier = Modifier.fillMaxWidth()) { Text(label) }
            } else {
                ArizPrimaryButton(text = label, onClick = onClick, modifier = Modifier.fillMaxWidth())
            }
        } else {
            Text(stringResource(R.string.pay_proof_in_review), style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = ArizColors.Warning)
        }
    }
}

/** "Vigente hasta…", "Venció el…" o, mientras no se aprueba el primer pago, que aún no está activa. */
@Composable
private fun validityText(partner: PartnerPayment): String {
    val until = partner.paidUntil
    if (partner.status == PartnerStatus.PENDING || until == null) return stringResource(R.string.pay_not_active)
    val expired = until < todayLima()
    return stringResource(if (expired) R.string.pay_expired_on else R.string.pay_valid_until, formatDay(until))
}
