package com.inmobiliaria.app_ariz.feature.notifications.ui.list

import android.text.format.DateUtils
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.clickable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.inmobiliaria.app_ariz.core.designsystem.component.ArizSecondaryButton
import com.inmobiliaria.app_ariz.core.designsystem.theme.ArizColors
import com.inmobiliaria.app_ariz.core.ui.component.PanelCard
import com.inmobiliaria.app_ariz.core.ui.component.PanelEmpty
import com.inmobiliaria.app_ariz.core.ui.component.PanelError
import com.inmobiliaria.app_ariz.core.ui.component.PanelLoading
import com.inmobiliaria.app_ariz.core.ui.component.PanelPage
import com.inmobiliaria.app_ariz.feature.notifications.R
import com.inmobiliaria.app_ariz.feature.notifications.domain.model.UserNotice

/**
 * Lista de avisos. Al tocar uno se marca como leído y se pide a quien navega ([onOpenNotice]) que abra la pantalla a
 * la que apunta (la feature no conoce las demás pantallas).
 */
@Composable
fun NoticesScreen(
    onBackClick: () -> Unit,
    onOpenNotice: (type: String, link: String?) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: NoticesViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    PanelPage(
        eyebrow = stringResource(R.string.ntf_eyebrow),
        title = stringResource(R.string.ntf_title),
        onBackClick = onBackClick,
        backDescription = stringResource(R.string.ntf_back),
        modifier = modifier,
    ) {
        NoticesContent(
            state = state,
            onAction = { action ->
                viewModel.onAction(action)
                if (action is NoticesAction.Open) onOpenNotice(action.notice.type, action.notice.link)
            },
        )
    }
}

@Composable
internal fun ColumnScope.NoticesContent(state: NoticesUiState, onAction: (NoticesAction) -> Unit) {
    when {
        state.isLoading && state.notices.isEmpty() -> PanelLoading()
        state.error != null && state.notices.isEmpty() ->
            PanelError(state.error.message, stringResource(R.string.ntf_retry)) { onAction(NoticesAction.Retry) }
        state.notices.isEmpty() -> PanelEmpty(stringResource(R.string.ntf_empty), stringResource(R.string.ntf_empty_hint))
        else -> {
            if (state.unread > 0) {
                ArizSecondaryButton(onClick = { onAction(NoticesAction.MarkAllRead) }, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.ntf_mark_all))
                }
            }
            state.notices.forEach { NoticeCard(it) { onAction(NoticesAction.Open(it)) } }
        }
    }
}

@Composable
private fun NoticeCard(notice: UserNotice, onClick: () -> Unit) {
    PanelCard(Modifier.clickable(onClick = onClick)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
            if (!notice.isRead) {
                Column(Modifier.size(10.dp).background(ArizColors.Accent, CircleShape)) {}
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    notice.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = if (notice.isRead) FontWeight.SemiBold else FontWeight.Black),
                    color = ArizColors.Ink,
                )
                Text(notice.body, style = MaterialTheme.typography.bodyMedium, color = ArizColors.Muted)
                notice.createdAtMillis?.let {
                    Text(
                        DateUtils.getRelativeTimeSpanString(it, System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS).toString(),
                        style = MaterialTheme.typography.labelSmall,
                        color = ArizColors.Muted,
                    )
                }
            }
        }
    }
}
