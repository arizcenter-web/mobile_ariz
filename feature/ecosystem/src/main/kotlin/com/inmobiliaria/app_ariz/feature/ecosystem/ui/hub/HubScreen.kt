package com.inmobiliaria.app_ariz.feature.ecosystem.ui.hub

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.inmobiliaria.app_ariz.core.designsystem.theme.ArizColors
import com.inmobiliaria.app_ariz.core.ui.component.PanelPage
import com.inmobiliaria.app_ariz.feature.ecosystem.R
import com.inmobiliaria.app_ariz.feature.ecosystem.domain.model.EcosystemService
import com.inmobiliaria.app_ariz.feature.ecosystem.domain.model.EcosystemServices
import com.inmobiliaria.app_ariz.feature.ecosystem.ui.ServiceImage

/** Ecosistema ARIZ: los servicios que ofrece la empresa. [onServiceClick] abre el que se toque. */
@Composable
fun HubScreen(onBackClick: () -> Unit, onServiceClick: (EcosystemService) -> Unit, modifier: Modifier = Modifier) {
    PanelPage(
        eyebrow = stringResource(R.string.eco_eyebrow),
        title = stringResource(R.string.eco_hub_title),
        subtitle = stringResource(R.string.eco_hub_subtitle),
        onBackClick = onBackClick,
        backDescription = stringResource(R.string.eco_back),
        modifier = modifier,
    ) {
        EcosystemServices.All.forEach { ServiceCard(it) { onServiceClick(it) } }
    }
}

@Composable
private fun ServiceCard(service: EcosystemService, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.dp,
    ) {
        Column {
            ServiceImage(service, Modifier.fillMaxWidth().height(120.dp))
            Row(Modifier.height(IntrinsicSize.Min)) {
                Box(Modifier.width(6.dp).fillMaxHeight().background(Color(service.accent)))
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(service.name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black), color = ArizColors.Brand)
                    Text(service.description, style = MaterialTheme.typography.bodyMedium, color = ArizColors.Muted)
                }
            }
        }
    }
}
