package com.inmobiliaria.app_ariz.feature.ecosystem.ui.service

import android.content.Context
import android.content.Intent
import android.net.Uri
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.inmobiliaria.app_ariz.core.common.formatDay
import com.inmobiliaria.app_ariz.core.common.todayLima
import com.inmobiliaria.app_ariz.core.designsystem.component.ArizPrimaryButton
import com.inmobiliaria.app_ariz.core.designsystem.component.ArizSecondaryButton
import com.inmobiliaria.app_ariz.core.designsystem.theme.ArizColors
import com.inmobiliaria.app_ariz.core.ui.component.PanelCard
import com.inmobiliaria.app_ariz.core.ui.component.PanelError
import com.inmobiliaria.app_ariz.core.ui.component.PanelLoading
import com.inmobiliaria.app_ariz.core.ui.component.StatusPill
import com.inmobiliaria.app_ariz.feature.ecosystem.R
import com.inmobiliaria.app_ariz.feature.ecosystem.domain.model.EcosystemService
import com.inmobiliaria.app_ariz.feature.ecosystem.domain.model.MyPartner
import com.inmobiliaria.app_ariz.feature.ecosystem.domain.model.PartnerStatus
import com.inmobiliaria.app_ariz.feature.ecosystem.domain.model.PublicPartner
import com.inmobiliaria.app_ariz.feature.ecosystem.ui.ServiceImage

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black), color = ArizColors.Brand)
}

/** Descripción del servicio y su ficha: modalidad, servicio y alcance (o "Muy pronto" si aún no está definido). */
@Composable
internal fun ColumnScope.ServiceIntro(service: EcosystemService) {
    val accent = Color(service.accent)
    ServiceImage(service, Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(18.dp)))
    Box(Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)).background(accent))
    Text(service.description, style = MaterialTheme.typography.bodyLarge, color = ArizColors.Ink)

    val details = service.details
    if (details == null) {
        PanelCard {
            Text(stringResource(R.string.eco_soon_title), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black), color = ArizColors.Brand)
            Text(stringResource(R.string.eco_soon_text, service.name), style = MaterialTheme.typography.bodyMedium, color = ArizColors.Muted)
        }
        return
    }
    PanelCard {
        Fact(stringResource(R.string.eco_fact_model), details.model)
        Fact(stringResource(R.string.eco_fact_service), details.service)
    }
    PanelCard {
        Text(stringResource(R.string.eco_scope).uppercase(), style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black), color = ArizColors.Muted)
        details.scope.forEach { item ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                Box(Modifier.padding(top = 6.dp).size(8.dp).background(accent, CircleShape))
                Text(item, style = MaterialTheme.typography.bodyMedium, color = ArizColors.Ink)
            }
        }
    }
}

@Composable
private fun Fact(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label.uppercase(), style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black), color = ArizColors.Muted)
        Text(value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black), color = ArizColors.Brand)
    }
}

/** Las empresas aliadas visibles del servicio. */
@Composable
internal fun ColumnScope.PartnersShowcase(serviceName: String, state: ServiceUiState, onRetry: () -> Unit) {
    SectionTitle(stringResource(R.string.eco_partners_title, serviceName))
    when {
        state.isLoading && state.partners.isEmpty() -> PanelLoading()
        state.error != null && state.partners.isEmpty() -> PanelError(state.error.message, stringResource(R.string.eco_retry), onRetry = onRetry)
        state.partners.isEmpty() -> PanelCard { Text(stringResource(R.string.eco_partners_empty), style = MaterialTheme.typography.bodyMedium, color = ArizColors.Muted) }
        else -> state.partners.forEach { PartnerCard(it) }
    }
}

@Composable
private fun PartnerCard(partner: PublicPartner) {
    val context = LocalContext.current
    PanelCard {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            partner.logoUrl?.let {
                AsyncImage(
                    model = it,
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(56.dp).clip(RoundedCornerShape(12.dp)).background(ArizColors.SurfaceMuted),
                )
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(partner.businessName, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = ArizColors.Ink)
                Text(partner.category, style = MaterialTheme.typography.bodySmall, color = ArizColors.Muted)
            }
            if (partner.isFeatured) StatusPill(stringResource(R.string.eco_featured), ArizColors.Warning)
        }
        Text(partner.description, style = MaterialTheme.typography.bodyMedium, color = ArizColors.Ink)
        partner.offer?.let {
            Text(stringResource(R.string.eco_offer, it), style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = ArizColors.Success)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ArizPrimaryButton(
                text = stringResource(R.string.eco_whatsapp),
                onClick = { context.openLink("https://wa.me/51${partner.whatsapp}") },
                modifier = Modifier.weight(1f),
            )
            partner.website?.let {
                ArizSecondaryButton(onClick = { context.openLink(it) }, modifier = Modifier.weight(1f)) { Text(stringResource(R.string.eco_website)) }
            }
        }
    }
}

/** Invitación a suscribir un negocio, con el estado de los que la persona ya inscribió. */
@Composable
internal fun ColumnScope.SubscribePanel(
    service: EcosystemService,
    state: ServiceUiState,
    onSubscribe: () -> Unit,
    onSendProof: () -> Unit,
) {
    PanelCard {
        Text(stringResource(R.string.eco_subscribe_title), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black), color = ArizColors.Brand)
        Text(stringResource(R.string.eco_subscribe_text, service.name), style = MaterialTheme.typography.bodyMedium, color = ArizColors.Muted)
        ArizPrimaryButton(text = stringResource(R.string.eco_subscribe_button), onClick = onSubscribe, modifier = Modifier.fillMaxWidth())
    }
    if (state.mine.isNotEmpty()) {
        SectionTitle(stringResource(R.string.eco_mine_title))
        state.mine.forEach { MyPartnerCard(it, onSendProof) }
    }
}

@Composable
private fun MyPartnerCard(partner: MyPartner, onSendProof: () -> Unit) {
    val until = partner.paidUntil
    val expired = partner.status == PartnerStatus.ACTIVE && until != null && until < todayLima()
    PanelCard {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(partner.businessName, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = ArizColors.Ink, modifier = Modifier.weight(1f))
            StatusPill(statusLabel(partner.status, expired), statusColor(partner.status, expired))
        }
        when {
            partner.status == PartnerStatus.ACTIVE && until != null ->
                Text(
                    stringResource(if (expired) R.string.eco_expired_on else R.string.eco_active_until, formatDay(until)),
                    style = MaterialTheme.typography.bodySmall,
                    color = ArizColors.Muted,
                )
            partner.status == PartnerStatus.PENDING -> {
                Text(stringResource(R.string.eco_pending_hint), style = MaterialTheme.typography.bodySmall, color = ArizColors.Muted)
                ArizSecondaryButton(onClick = onSendProof, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.eco_send_proof)) }
            }
        }
    }
}

@Composable
private fun statusLabel(status: PartnerStatus, expired: Boolean): String = stringResource(
    when {
        expired -> R.string.eco_status_expired
        status == PartnerStatus.PENDING -> R.string.eco_status_pending
        status == PartnerStatus.ACTIVE -> R.string.eco_status_active
        status == PartnerStatus.INACTIVE -> R.string.eco_status_inactive
        else -> R.string.eco_status_rejected
    },
)

private fun statusColor(status: PartnerStatus, expired: Boolean): Color = when {
    expired -> ArizColors.Error
    status == PartnerStatus.PENDING -> ArizColors.Warning
    status == PartnerStatus.ACTIVE -> ArizColors.Success
    status == PartnerStatus.INACTIVE -> ArizColors.Muted
    else -> ArizColors.Error
}

@Composable
internal fun ColumnScope.ContactButton(onClick: () -> Unit) {
    ArizSecondaryButton(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Text(stringResource(R.string.eco_contact), color = ArizColors.Brand, fontWeight = FontWeight.SemiBold)
    }
}

/** Abre un enlace en el navegador o en la app que corresponda (WhatsApp, redes). */
private fun Context.openLink(url: String) {
    runCatching { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
}
