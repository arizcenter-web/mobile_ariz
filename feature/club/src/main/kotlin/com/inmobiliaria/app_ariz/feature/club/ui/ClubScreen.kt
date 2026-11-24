package com.inmobiliaria.app_ariz.feature.club.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.inmobiliaria.app_ariz.core.designsystem.component.ArizPrimaryButton
import com.inmobiliaria.app_ariz.core.designsystem.theme.ArizColors
import com.inmobiliaria.app_ariz.core.ui.component.PanelCard
import com.inmobiliaria.app_ariz.core.ui.component.PanelEmpty
import com.inmobiliaria.app_ariz.core.ui.component.PanelError
import com.inmobiliaria.app_ariz.core.ui.component.PanelLoading
import com.inmobiliaria.app_ariz.core.ui.component.PanelPage
import com.inmobiliaria.app_ariz.core.ui.component.StatusPill
import com.inmobiliaria.app_ariz.feature.club.R
import com.inmobiliaria.app_ariz.feature.club.domain.model.ClubPlan
import com.inmobiliaria.app_ariz.feature.club.domain.model.ClubStatus
import com.inmobiliaria.app_ariz.feature.club.domain.model.MyClubMembership
import com.inmobiliaria.app_ariz.feature.club.ui.form.ClubFormSheet

/**
 * ARIZ Club: las membresías vitalicias y su solicitud. [onLoginRequired] y [onRewardsClick] los resuelve quien arma la
 * app (esta feature no conoce otras pantallas).
 */
@Composable
fun ClubScreen(
    onBackClick: () -> Unit,
    onLoginRequired: () -> Unit,
    onRewardsClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ClubViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    PanelPage(
        eyebrow = stringResource(R.string.club_eyebrow),
        title = stringResource(R.string.club_title),
        subtitle = stringResource(R.string.club_subtitle),
        onBackClick = onBackClick,
        backDescription = stringResource(R.string.club_back),
        modifier = modifier,
    ) {
        ClubContent(
            state = state,
            onRequest = { plan -> if (state.account != null) viewModel.onAction(ClubAction.Request(plan)) else onLoginRequired() },
            onRetry = { viewModel.onAction(ClubAction.Retry) },
            onRewardsClick = onRewardsClick,
        )
    }

    val form = state.form
    val account = state.account
    if (form != null && account != null) {
        ClubFormSheet(
            form = form,
            prefilled = prefilledDraft(form.plan, account.name, account.email),
            projects = state.projects,
            onChange = { change -> viewModel.onAction(ClubAction.FormChanged(change)) },
            onSubmit = { viewModel.onAction(ClubAction.Submit) },
            onDismiss = { viewModel.onAction(ClubAction.DismissForm) },
        )
    }
    state.submittedPlan?.let { plan ->
        AlertDialog(
            onDismissRequest = { viewModel.onAction(ClubAction.SubmittedAcknowledged) },
            title = { Text(stringResource(R.string.club_sent_title)) },
            text = { Text(stringResource(R.string.club_sent_text, plan)) },
            confirmButton = { TextButton(onClick = { viewModel.onAction(ClubAction.SubmittedAcknowledged) }) { Text(stringResource(R.string.club_sent_ok)) } },
        )
    }
}

@Composable
private fun ColumnScope.ClubContent(state: ClubUiState, onRequest: (ClubPlan) -> Unit, onRetry: () -> Unit, onRewardsClick: () -> Unit) {
    val overview = state.overview
    when {
        state.isLoading && overview == null -> PanelLoading()
        overview == null -> PanelError(state.error?.message.orEmpty(), stringResource(R.string.club_retry), onRetry = onRetry)
        overview.plans.isEmpty() -> PanelEmpty(stringResource(R.string.club_empty))
        else -> overview.plans.forEach { plan ->
            PlanCard(plan, overview.openRequestFor(plan.id), onRequest = { onRequest(plan) })
        }
    }
    PanelCard {
        Text(stringResource(R.string.club_rewards_title), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black), color = ArizColors.Brand)
        Text(stringResource(R.string.club_rewards_text), style = MaterialTheme.typography.bodyMedium, color = ArizColors.Muted)
        com.inmobiliaria.app_ariz.core.designsystem.component.ArizSecondaryButton(onClick = onRewardsClick, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.club_rewards_button), color = ArizColors.Brand, fontWeight = FontWeight.SemiBold)
        }
    }
}

/** Tarjeta de un tipo de membresía, con los colores que el equipo definió para él. */
@Composable
private fun PlanCard(plan: ClubPlan, open: MyClubMembership?, onRequest: () -> Unit) {
    val from = planColor(plan.colorFrom, ArizColors.Brand)
    val to = planColor(plan.colorTo, ArizColors.BrandHover)
    val ribbon = planColor(plan.ribbonColor, ArizColors.Accent)
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Brush.linearGradient(listOf(from, to))),
    ) {
        Box(Modifier.fillMaxWidth().height(6.dp).background(ribbon))
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(plan.name, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black), color = Color.White, modifier = Modifier.weight(1f))
                open?.let { StatusPill(statusLabel(it.status), Color.White) }
            }
            Text(plan.tagline, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.85f))
            plan.includes?.let {
                Text(stringResource(R.string.club_includes, it), style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = ribbon)
            }
            plan.benefits.forEach { benefit ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                    Box(Modifier.padding(top = 7.dp).size(7.dp).background(ribbon, CircleShape))
                    Text(benefit, style = MaterialTheme.typography.bodyMedium, color = Color.White)
                }
            }
            Text(plan.acquisition, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = Color.White.copy(alpha = 0.8f))
            ArizPrimaryButton(
                text = stringResource(if (open == null) R.string.club_request else R.string.club_in_process),
                onClick = onRequest,
                modifier = Modifier.fillMaxWidth(),
                enabled = open == null,
            )
        }
    }
}

/** El equipo coordina el pago por WhatsApp, así que para la persona una solicitud abierta está "En proceso". */
@Composable
private fun statusLabel(status: ClubStatus): String = stringResource(
    if (status == ClubStatus.ACTIVE) R.string.club_status_active else R.string.club_status_process,
)
