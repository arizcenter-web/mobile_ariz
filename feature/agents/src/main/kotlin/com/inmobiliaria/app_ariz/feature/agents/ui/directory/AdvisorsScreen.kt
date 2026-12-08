package com.inmobiliaria.app_ariz.feature.agents.ui.directory

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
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
        ArizTextField(
            value = state.search,
            onValueChange = viewModel::onSearchChange,
            label = stringResource(R.string.agents_directory_name),
            modifier = Modifier.fillMaxWidth(),
            onImeAction = viewModel::search,
        )
        ArizTextField(
            value = state.department,
            onValueChange = viewModel::onDepartmentChange,
            label = stringResource(R.string.agents_directory_department),
            modifier = Modifier.fillMaxWidth(),
            onImeAction = viewModel::search,
        )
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

        if (state.hasMore) {
            TextButton(onClick = viewModel::loadMore, enabled = !state.isLoading, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.agents_directory_more), fontWeight = FontWeight.Bold, color = ArizColors.Brand)
            }
        }
    }
}

@Composable
private fun Group(title: String, advisors: List<Advisor>, onAdvisorClick: (String) -> Unit) {
    if (advisors.isEmpty()) return
    Text(title, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black), color = ArizColors.Brand)
    advisors.forEach { advisor -> AdvisorCard(advisor) { onAdvisorClick(advisor.slug) } }
}

@Composable
private fun AdvisorCard(advisor: Advisor, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ArizColors.Edge),
        shadowElevation = 1.dp,
    ) {
        Column(
            Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                Modifier.size(96.dp).border(3.dp, ArizColors.Accent, CircleShape).padding(4.dp).clip(CircleShape).background(ArizColors.BrandSoft),
                contentAlignment = Alignment.Center,
            ) {
                Text(advisor.initials, style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black), color = ArizColors.Brand)
                advisor.avatarUrl?.let {
                    AsyncImage(model = it, contentDescription = advisor.name, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                }
            }
            Text(advisor.name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black), color = ArizColors.Brand)
            Text(advisor.title, style = MaterialTheme.typography.bodyMedium, color = ArizColors.Muted)
            advisor.code?.let {
                Surface(shape = RoundedCornerShape(50), color = ArizColors.BrandSoft) {
                    Text(
                        stringResource(R.string.agents_directory_code, it),
                        Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = ArizColors.Brand,
                    )
                }
            }
            if (advisor.city.isNotBlank()) Text(advisor.city, style = MaterialTheme.typography.bodySmall, color = ArizColors.Muted)
        }
    }
}
