package com.inmobiliaria.app_ariz.feature.admin.ui.crmlinks

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.inmobiliaria.app_ariz.core.common.formatDay
import com.inmobiliaria.app_ariz.core.designsystem.component.ArizPrimaryButton
import com.inmobiliaria.app_ariz.core.designsystem.component.ArizSecondaryButton
import com.inmobiliaria.app_ariz.core.designsystem.component.ArizTextField
import com.inmobiliaria.app_ariz.core.designsystem.theme.ArizColors
import com.inmobiliaria.app_ariz.core.ui.component.ConfirmDialog
import com.inmobiliaria.app_ariz.core.ui.component.MessageHost
import com.inmobiliaria.app_ariz.core.ui.component.PanelCard
import com.inmobiliaria.app_ariz.core.ui.component.PanelPage
import com.inmobiliaria.app_ariz.core.ui.component.StatusPill
import com.inmobiliaria.app_ariz.feature.admin.R
import com.inmobiliaria.app_ariz.feature.admin.domain.CrmLink
import com.inmobiliaria.app_ariz.feature.admin.domain.CrmLinkMethod
import com.inmobiliaria.app_ariz.feature.admin.domain.LinkedUser

/** Vinculaciones de una cuenta de la web con las fichas de cliente del CRM: buscar por correo, vincular y desvincular. */
@Composable
fun CrmLinksScreen(onBackClick: () -> Unit, modifier: Modifier = Modifier, viewModel: CrmLinksViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    MessageHost(message = state.message, onShown = viewModel::messageShown, modifier = modifier) {
        PanelPage(
            eyebrow = stringResource(R.string.adm_eyebrow),
            title = stringResource(R.string.adm_crm_title),
            subtitle = stringResource(R.string.adm_crm_subtitle),
            onBackClick = onBackClick,
            backDescription = stringResource(R.string.adm_back),
        ) {
            PanelCard {
                ArizTextField(
                    value = state.email,
                    onValueChange = viewModel::onEmailChanged,
                    label = stringResource(R.string.adm_crm_email),
                    modifier = Modifier.fillMaxWidth(),
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Search,
                    onImeAction = viewModel::search,
                    enabled = !state.isSearching,
                )
                ArizPrimaryButton(
                    text = stringResource(R.string.adm_crm_search),
                    onClick = viewModel::search,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = state.email.isNotBlank(),
                    isLoading = state.isSearching,
                )
            }
            state.error?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = ArizColors.Error) }
            state.user?.let { user ->
                UserCard(user)
                LinksSection(user, state, viewModel)
            }
        }
    }

    state.unlinking?.let { link ->
        ConfirmDialog(
            title = stringResource(R.string.adm_crm_unlink_title),
            text = stringResource(R.string.adm_crm_unlink_text, link.clientName ?: link.crmClientId.toString()),
            confirmLabel = stringResource(R.string.adm_crm_unlink_confirm),
            dismissLabel = stringResource(R.string.adm_crm_cancel),
            onConfirm = viewModel::confirmUnlink,
            onDismiss = viewModel::cancelUnlink,
        )
    }
}

@Composable
private fun ColumnScope.UserCard(user: LinkedUser) {
    PanelCard {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(user.name.ifBlank { user.email }, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = ArizColors.Ink)
                Text(user.email, style = MaterialTheme.typography.bodySmall, color = ArizColors.Muted)
            }
            StatusPill(
                stringResource(if (user.emailVerified) R.string.adm_crm_verified else R.string.adm_crm_unverified),
                if (user.emailVerified) ArizColors.Success else ArizColors.Warning,
            )
        }
    }
}

@Composable
private fun ColumnScope.LinksSection(user: LinkedUser, state: CrmLinksUiState, viewModel: CrmLinksViewModel) {
    Text(stringResource(R.string.adm_crm_links), style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black), color = ArizColors.Brand)
    if (user.links.isEmpty()) {
        PanelCard { Text(stringResource(R.string.adm_crm_no_links), style = MaterialTheme.typography.bodyMedium, color = ArizColors.Muted) }
    }
    user.links.forEach { link ->
        PanelCard {
            Text(
                link.clientName ?: stringResource(R.string.adm_crm_no_name),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = ArizColors.Ink,
            )
            Text(
                stringResource(R.string.adm_crm_link_detail, link.crmClientId, methodLabel(link), formatDay(link.createdAt)),
                style = MaterialTheme.typography.bodySmall,
                color = ArizColors.Muted,
            )
            ArizSecondaryButton(onClick = { viewModel.askUnlink(link) }, modifier = Modifier.fillMaxWidth(), enabled = !state.isBusy) {
                Text(stringResource(R.string.adm_crm_unlink), color = ArizColors.Error)
            }
        }
    }

    PanelCard {
        Text(stringResource(R.string.adm_crm_link_new), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = ArizColors.Ink)
        ArizTextField(
            value = state.clientId,
            onValueChange = viewModel::onClientIdChanged,
            label = stringResource(R.string.adm_crm_client_id),
            modifier = Modifier.fillMaxWidth(),
            keyboardType = KeyboardType.Number,
            imeAction = ImeAction.Done,
            enabled = !state.isBusy,
        )
        ArizPrimaryButton(
            text = stringResource(R.string.adm_crm_link_button),
            onClick = viewModel::link,
            modifier = Modifier.fillMaxWidth(),
            enabled = state.clientId.isNotBlank(),
            isLoading = state.isBusy,
        )
    }

    if (user.blocks.isNotEmpty()) {
        Text(stringResource(R.string.adm_crm_blocks), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = ArizColors.Brand)
        Text(stringResource(R.string.adm_crm_blocks_hint), style = MaterialTheme.typography.bodySmall, color = ArizColors.Muted)
        user.blocks.forEach {
            Text(
                stringResource(R.string.adm_crm_block_item, it.clientName ?: it.crmClientId.toString(), formatDay(it.createdAt)),
                style = MaterialTheme.typography.bodyMedium,
                color = ArizColors.Ink,
            )
        }
    }
}

@Composable
private fun methodLabel(link: CrmLink): String = stringResource(
    when (link.method) {
        CrmLinkMethod.EMAIL -> R.string.adm_crm_method_email
        CrmLinkMethod.DNI_CODE -> R.string.adm_crm_method_dni
        CrmLinkMethod.ADMIN -> R.string.adm_crm_method_admin
        CrmLinkMethod.OTHER -> R.string.adm_crm_method_other
    },
)
