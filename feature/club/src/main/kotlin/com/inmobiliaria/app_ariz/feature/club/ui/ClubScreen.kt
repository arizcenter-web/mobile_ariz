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
import androidx.compose.foundation.border
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.sp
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

/** Tarjeta de un tipo de membresía, como una tarjeta premium con los colores que el equipo definió para ella. */
@Composable
private fun PlanCard(plan: ClubPlan, open: MyClubMembership?, onRequest: () -> Unit) {
    val from = planColor(plan.colorFrom, ArizColors.Brand)
    val to = planColor(plan.colorTo, ArizColors.BrandHover)
    val ribbon = planColor(plan.ribbonColor, ArizColors.Accent)
    val shape = RoundedCornerShape(26.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .shadow(14.dp, shape, ambientColor = from, spotColor = from)
            .clip(shape)
            .background(Brush.linearGradient(listOf(from, to)))
            .drawBehind {
                // Brillo diagonal y dos círculos tenues: el acabado de una tarjeta de metal.
                drawRect(Brush.linearGradient(0f to Color.White.copy(alpha = 0.14f), 0.45f to Color.Transparent, start = Offset.Zero, end = Offset(size.width, size.height)))
                drawCircle(Color.White.copy(alpha = 0.07f), radius = size.width * 0.55f, center = Offset(size.width * 1.0f, -size.width * 0.05f))
                drawCircle(Color.White.copy(alpha = 0.05f), radius = size.width * 0.4f, center = Offset(size.width * 0.05f, size.height * 1.05f))
            }
            .border(1.dp, ribbon.copy(alpha = 0.55f), shape),
    ) {
        Box(Modifier.fillMaxWidth().height(5.dp).background(Brush.horizontalGradient(listOf(ribbon.copy(alpha = 0f), ribbon, ribbon.copy(alpha = 0f)))))
        Column(Modifier.padding(horizontal = 22.dp, vertical = 22.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.club_card_brand),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, letterSpacing = 3.sp),
                    color = ribbon,
                )
                open?.let { StatusPill(statusLabel(it.status), Color.White) }
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    plan.name,
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black, letterSpacing = 0.5.sp),
                    color = Color.White,
                )
                Text(plan.tagline, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.85f))
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(Brush.horizontalGradient(listOf(ribbon, ribbon.copy(alpha = 0f)))))
            plan.includes?.let {
                Text(
                    stringResource(R.string.club_includes, it),
                    modifier = Modifier.border(1.dp, ribbon, RoundedCornerShape(50)).padding(horizontal = 12.dp, vertical = 5.dp),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = ribbon,
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                plan.benefits.forEach { benefit ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
                        Box(Modifier.padding(top = 1.dp).size(20.dp).background(ribbon.copy(alpha = 0.2f), CircleShape), contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.Check, contentDescription = null, modifier = Modifier.size(13.dp), tint = ribbon)
                        }
                        Text(benefit, style = MaterialTheme.typography.bodyMedium, color = Color.White)
                    }
                }
            }
            Text(
                plan.acquisition,
                modifier = Modifier.fillMaxWidth().background(Color.Black.copy(alpha = 0.18f), RoundedCornerShape(14.dp)).padding(14.dp),
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = Color.White.copy(alpha = 0.9f),
            )
            Button(
                onClick = onRequest,
                enabled = open == null,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ribbon,
                    contentColor = from,
                    disabledContainerColor = Color.White.copy(alpha = 0.18f),
                    disabledContentColor = Color.White.copy(alpha = 0.85f),
                ),
            ) {
                Text(
                    stringResource(if (open == null) R.string.club_request else R.string.club_in_process),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                )
            }
        }
    }
}

/** El equipo coordina el pago por WhatsApp, así que para la persona una solicitud abierta está "En proceso". */
@Composable
private fun statusLabel(status: ClubStatus): String = stringResource(
    if (status == ClubStatus.ACTIVE) R.string.club_status_active else R.string.club_status_process,
)
