package com.inmobiliaria.app_ariz.feature.menu.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.inmobiliaria.app_ariz.core.designsystem.theme.ArizColors
import com.inmobiliaria.app_ariz.feature.menu.domain.model.MenuDestination
import com.inmobiliaria.app_ariz.feature.menu.domain.model.MenuSection

private const val Columns = 3

/**
 * Accesos en cuadrícula según el rol de quien usa la app, para incrustar en otra pantalla (la pestaña Cuenta).
 * [onDestinationClick] recibe el acceso elegido y `:app` abre la pantalla. No dibuja fondo ni cabecera: se adapta al de
 * quien lo aloja, que debe ser claro.
 */
@Composable
fun MenuGrid(
    onDestinationClick: (MenuDestination) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MenuViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    Column(modifier, verticalArrangement = Arrangement.spacedBy(20.dp)) {
        state.content.sections.forEach { Section(it, onDestinationClick) }
    }
}

@Composable
private fun Section(section: MenuSection, onClick: (MenuDestination) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = section.kind.label().uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, letterSpacing = 1.4.sp),
            color = ArizColors.Muted,
        )
        // Filas de tres: la última se completa con huecos para que las fichas midan lo mismo.
        section.items.chunked(Columns).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { Tile(it, { onClick(it) }, Modifier.weight(1f)) }
                repeat(Columns - row.size) { Box(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun Tile(destination: MenuDestination, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClick,
        modifier = modifier.aspectRatio(1f),
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, ArizColors.SurfaceMuted),
    ) {
        Column(
            Modifier.padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(Modifier.size(44.dp).background(ArizColors.Brand, CircleShape), contentAlignment = Alignment.Center) {
                Icon(destination.icon(), contentDescription = null, modifier = Modifier.size(24.dp), tint = ArizColors.Accent)
            }
            Text(
                text = destination.label(),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = ArizColors.Ink,
                textAlign = TextAlign.Center,
                maxLines = 2,
            )
        }
    }
}
