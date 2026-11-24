package com.inmobiliaria.app_ariz.feature.ecosystem.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import com.inmobiliaria.app_ariz.feature.ecosystem.BuildConfig
import com.inmobiliaria.app_ariz.feature.ecosystem.domain.model.EcosystemService

/** Dirección de la foto del servicio en el sitio web. */
internal fun EcosystemService.imageUrl(host: String = BuildConfig.WEB_HOST): String = "https://$host$imagePath"

/**
 * Foto del servicio sobre su color de acento: si la imagen no carga (sin conexión o dominio sin configurar), queda la
 * franja de color en vez de un hueco.
 */
@Composable
internal fun ServiceImage(service: EcosystemService, modifier: Modifier = Modifier) {
    Box(modifier.background(Color(service.accent))) {
        AsyncImage(
            model = service.imageUrl(),
            contentDescription = service.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize(),
        )
    }
}
