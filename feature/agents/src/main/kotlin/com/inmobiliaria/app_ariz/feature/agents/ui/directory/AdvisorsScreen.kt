package com.inmobiliaria.app_ariz.feature.agents.ui.directory

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.inmobiliaria.app_ariz.core.designsystem.component.ArizAlert
import com.inmobiliaria.app_ariz.core.designsystem.component.ArizPrimaryButton
import com.inmobiliaria.app_ariz.core.designsystem.component.ArizTextField
import com.inmobiliaria.app_ariz.core.designsystem.theme.ArizColors
import com.inmobiliaria.app_ariz.core.ui.component.PanelEmpty
import com.inmobiliaria.app_ariz.core.ui.component.PanelPage
import com.inmobiliaria.app_ariz.feature.agents.R
import com.inmobiliaria.app_ariz.feature.agents.domain.model.Advisor
import com.inmobiliaria.app_ariz.core.ui.component.PagerBar

/** Directorio de asesores (`/asesores` del web): búsqueda, agentes ARIZ y asesores externos. */
@Composable
fun AdvisorsScreen(
    onBackClick: () -> Unit,
    onAdvisorClick: (slug: String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AdvisorsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    PanelPage(
        eyebrow = stringResource(R.string.agents_directory_eyebrow),
        title = stringResource(R.string.agents_directory_title),
        subtitle = stringResource(R.string.agents_directory_subtitle),
        onBackClick = onBackClick,
        modifier = modifier,
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ArizTextField(
                value = state.search,
                onValueChange = viewModel::onSearchChange,
                label = stringResource(R.string.agents_directory_name),
                modifier = Modifier.weight(1f),
                onImeAction = viewModel::search,
            )
            ArizTextField(
                value = state.department,
                onValueChange = viewModel::onDepartmentChange,
                label = stringResource(R.string.agents_directory_department),
                modifier = Modifier.weight(1f),
                onImeAction = viewModel::search,
            )
        }
        ArizPrimaryButton(
            text = stringResource(R.string.agents_directory_search),
            onClick = viewModel::search,
            modifier = Modifier.fillMaxWidth(),
            isLoading = state.isLoading,
        )

        state.error?.let { ArizAlert(message = it.message) }
        if (!state.isLoading && state.error == null) {
            Text(
                pluralStringResource(R.plurals.agents_directory_results, state.total, state.total),
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                color = ArizColors.Muted,
            )
            if (state.items.isEmpty()) PanelEmpty(stringResource(R.string.agents_directory_empty))
        }

        Group(stringResource(R.string.agents_directory_ariz), state.items.filter { it.isAriz }, onAdvisorClick)
        Group(stringResource(R.string.agents_directory_external), state.items.filterNot { it.isAriz }, onAdvisorClick)

        PagerBar(state.page, state.totalPages, enabled = !state.isLoading, onPage = viewModel::goToPage)
    }
}

/** Dos asesores por fila. */
@Composable
private fun Group(title: String, advisors: List<Advisor>, onAdvisorClick: (String) -> Unit) {
    if (advisors.isEmpty()) return
    Text(title, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black), color = ArizColors.Brand)
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        advisors.chunked(2).forEach { row ->
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { advisor ->
                    AdvisorCard(advisor, Modifier.weight(1f).fillMaxHeight()) { onAdvisorClick(advisor.slug) }
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun AdvisorCard(advisor: Advisor, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 3.dp,
    ) {
        Column(
            Modifier.padding(horizontal = 10.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Box(
                Modifier.size(76.dp).border(2.dp, ArizColors.Accent, CircleShape).padding(3.dp).clip(CircleShape).background(ArizColors.BrandSoft),
                contentAlignment = Alignment.Center,
            ) {
                Text(advisor.initials, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black), color = ArizColors.Brand)
                advisor.avatarUrl?.let {
                    AsyncImage(model = it, contentDescription = advisor.name, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                advisor.name,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                color = ArizColors.Brand,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                advisor.title,
                style = MaterialTheme.typography.bodySmall,
                color = ArizColors.Muted,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (advisor.city.isNotBlank()) {
                Text(advisor.city, style = MaterialTheme.typography.labelSmall, color = ArizColors.Muted, textAlign = TextAlign.Center, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Spacer(Modifier.weight(1f))
            advisor.code?.let {
                Surface(shape = RoundedCornerShape(50), color = ArizColors.BrandSoft) {
                    Text(
                        stringResource(R.string.agents_directory_code, it),
                        Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = ArizColors.Brand,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}
