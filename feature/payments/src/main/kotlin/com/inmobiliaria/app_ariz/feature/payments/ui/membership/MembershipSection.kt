package com.inmobiliaria.app_ariz.feature.payments.ui.membership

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.inmobiliaria.app_ariz.core.designsystem.component.ArizPrimaryButton
import com.inmobiliaria.app_ariz.core.designsystem.component.ArizSecondaryButton
import com.inmobiliaria.app_ariz.core.designsystem.theme.ArizColors
import com.inmobiliaria.app_ariz.core.ui.component.PanelCard
import com.inmobiliaria.app_ariz.core.ui.component.PanelEmpty
import com.inmobiliaria.app_ariz.core.ui.component.PanelError
import com.inmobiliaria.app_ariz.core.ui.component.PanelLoading
import com.inmobiliaria.app_ariz.core.ui.component.StatusPill
import com.inmobiliaria.app_ariz.feature.payments.R
import com.inmobiliaria.app_ariz.feature.payments.domain.model.ArizMembership
import com.inmobiliaria.app_ariz.feature.payments.domain.model.ArizProgram
import com.inmobiliaria.app_ariz.feature.payments.domain.model.ClubPlan
import com.inmobiliaria.app_ariz.feature.payments.domain.model.MembershipOverview
import com.inmobiliaria.app_ariz.feature.payments.domain.model.MembershipStatus
import com.inmobiliaria.app_ariz.feature.payments.domain.model.ProgramOffer
import com.inmobiliaria.app_ariz.core.common.formatDay
import com.inmobiliaria.app_ariz.feature.payments.ui.formatMoney
import com.inmobiliaria.app_ariz.feature.payments.ui.programLabel

/** "Mis membresías ARIZ": el estado de Club, Business e Impulsa y cómo solicitar cada una con su comprobante. */
@Composable
internal fun ColumnScope.MembershipSection(state: MembershipUiState, onAction: (MembershipAction) -> Unit) {
    val overview = state.overview
    when {
        state.isLoading && overview == null -> PanelLoading()
        overview == null -> PanelError(state.error?.message.orEmpty(), stringResource(R.string.pay_retry)) { onAction(MembershipAction.Retry) }
        else -> {
            // Un programa sin membresía y que no se puede solicitar (p. ej. Club sin planes) no aporta nada: no se dibuja una tarjeta vacía.
            val visible = overview.offers.filter { overview.membershipOf(it.program) != null || overview.canRequest(it) }
            if (visible.isEmpty()) PanelEmpty(stringResource(R.string.pay_memberships_empty)) else visible.forEach { ProgramCard(it, overview, onAction) }
        }
    }
}

@Composable
private fun ProgramCard(offer: ProgramOffer, overview: MembershipOverview, onAction: (MembershipAction) -> Unit) {
    val membership = overview.membershipOf(offer.program)
    PanelCard {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(
                programLabel(offer.program),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = ArizColors.Ink,
                modifier = Modifier.weight(1f),
            )
            membership?.let { StatusPill(statusLabel(it.status), statusColor(it.status)) }
        }
        membership?.let { Details(it) }
        if (offer.program != ArizProgram.CLUB && offer.enrollmentPrice != null && offer.monthlyPrice != null) {
            Text(
                stringResource(R.string.pay_prices, formatMoney(offer.enrollmentPrice), formatMoney(offer.monthlyPrice)),
                style = MaterialTheme.typography.bodySmall,
                color = ArizColors.Muted,
            )
        }
        if (overview.canRequest(offer)) {
            RequestActions(offer, overview.clubPlans, onAction)
        }
    }
}

@Composable
private fun Details(membership: ArizMembership) {
    membership.code?.let {
        Text(stringResource(R.string.pay_member_code, it), style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = ArizColors.Brand)
    }
    membership.businessName?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = ArizColors.Ink) }
    when (membership.status) {
        MembershipStatus.ACTIVE -> membership.expiresAt?.let {
            Text(stringResource(R.string.pay_valid_until, formatDay(it)), style = MaterialTheme.typography.bodyMedium, color = ArizColors.Ink)
        }
        MembershipStatus.PENDING_PAYMENT ->
            Text(stringResource(R.string.pay_proof_in_review), style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = ArizColors.Warning)
        MembershipStatus.REJECTED -> membership.rejectionReason?.let {
            Text(stringResource(R.string.pay_reason, it), style = MaterialTheme.typography.bodySmall, color = ArizColors.Error)
        }
        MembershipStatus.EXPIRED -> membership.expiresAt?.let {
            Text(stringResource(R.string.pay_expired_on, formatDay(it)), style = MaterialTheme.typography.bodySmall, color = ArizColors.Error)
        }
        MembershipStatus.OTHER -> Unit
    }
}

@Composable
private fun RequestActions(offer: ProgramOffer, plans: List<ClubPlan>, onAction: (MembershipAction) -> Unit) {
    if (offer.program == ArizProgram.CLUB) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            plans.forEach { plan ->
                ArizSecondaryButton(onClick = { onAction(MembershipAction.StartClub(plan)) }, modifier = Modifier.fillMaxWidth()) {
                    Text(planLabel(plan), color = ArizColors.Brand, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    } else {
        ArizPrimaryButton(
            text = stringResource(R.string.pay_register_receipt),
            onClick = { onAction(MembershipAction.StartBusiness(offer.program)) },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** `Gold · S/ 120.00 · 365 días` (los planes sin precio se muestran como gratuitos). */
@Composable
internal fun planLabel(plan: ClubPlan): String {
    val price = if (plan.price > 0) formatMoney(plan.price) else stringResource(R.string.pay_free)
    return stringResource(R.string.pay_plan_label, plan.name, price, plan.durationDays)
}

@Composable
private fun statusLabel(status: MembershipStatus): String = stringResource(
    when (status) {
        MembershipStatus.ACTIVE -> R.string.pay_membership_active
        MembershipStatus.PENDING_PAYMENT -> R.string.pay_review_pending
        MembershipStatus.REJECTED -> R.string.pay_review_rejected
        MembershipStatus.EXPIRED -> R.string.pay_membership_expired
        MembershipStatus.OTHER -> R.string.pay_review_other
    },
)

private fun statusColor(status: MembershipStatus): Color = when (status) {
    MembershipStatus.ACTIVE -> ArizColors.Success
    MembershipStatus.PENDING_PAYMENT -> ArizColors.Warning
    MembershipStatus.REJECTED, MembershipStatus.EXPIRED -> ArizColors.Error
    MembershipStatus.OTHER -> ArizColors.Muted
}
