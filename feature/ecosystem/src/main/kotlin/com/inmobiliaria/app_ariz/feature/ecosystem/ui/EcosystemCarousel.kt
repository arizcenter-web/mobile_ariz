package com.inmobiliaria.app_ariz.feature.ecosystem.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.inmobiliaria.app_ariz.core.designsystem.theme.ArizColors
import com.inmobiliaria.app_ariz.feature.ecosystem.R
import com.inmobiliaria.app_ariz.feature.ecosystem.domain.model.EcosystemService
import com.inmobiliaria.app_ariz.feature.ecosystem.domain.model.EcosystemServices

/**
 * "Un mundo de oportunidades ARIZ": los servicios en una fila deslizable, para incrustar en el inicio
 * (`ecosystem-section.tsx`). [onServiceClick] recibe el servicio tocado y `:app` abre su pantalla.
 */
@Composable
fun EcosystemCarousel(onServiceClick: (EcosystemService) -> Unit, modifier: Modifier = Modifier) {
    val cardWidth = LocalConfiguration.current.screenWidthDp.dp - 96.dp
    val listState = rememberLazyListState()
    Column(modifier.fillMaxWidth().background(Color.White).padding(vertical = 28.dp)) {
        Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                stringResource(R.string.eco_carousel_title),
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                color = ArizColors.Brand,
            )
            Text(stringResource(R.string.eco_carousel_subtitle), style = MaterialTheme.typography.bodySmall, color = ArizColors.Muted)
        }
        LazyRow(
            state = listState,
            modifier = Modifier.padding(top = 16.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            flingBehavior = rememberSnapFlingBehavior(lazyListState = listState),
        ) {
            items(EcosystemServices.All, key = { it.slug }) { service ->
                CarouselCard(service, { onServiceClick(service) }, Modifier.width(cardWidth))
            }
        }
    }
}

@Composable
private fun CarouselCard(service: EcosystemService, onClick: () -> Unit, modifier: Modifier) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.dp,
    ) {
        Column {
            ServiceImage(service, Modifier.fillMaxWidth().height(180.dp))
            Box(Modifier.fillMaxWidth().height(4.dp).background(Color(service.accent)))
            Column(Modifier.height(140.dp).padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(service.name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black), color = ArizColors.Brand)
                Text(
                    service.description,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodySmall,
                    color = ArizColors.Muted,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(stringResource(R.string.eco_carousel_more), style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black), color = ArizColors.Brand)
            }
        }
    }
}
