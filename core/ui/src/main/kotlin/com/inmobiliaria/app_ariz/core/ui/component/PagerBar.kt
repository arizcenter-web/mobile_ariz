package com.inmobiliaria.app_ariz.core.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.inmobiliaria.app_ariz.core.designsystem.theme.ArizColors

/** Paginador de las listas: anterior / «Página X de Y» / siguiente. No se dibuja con una sola página. */
@Composable
fun PagerBar(page: Int, totalPages: Int, enabled: Boolean, onPage: (Int) -> Unit, modifier: Modifier = Modifier) {
    if (totalPages <= 1) return
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        PagerButton(Icons.AutoMirrored.Outlined.KeyboardArrowLeft, "Página anterior", enabled && page > 1) { onPage(page - 1) }
        Text(
            "Página $page de $totalPages",
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            color = ArizColors.Brand,
        )
        PagerButton(Icons.AutoMirrored.Outlined.KeyboardArrowRight, "Página siguiente", enabled && page < totalPages) { onPage(page + 1) }
    }
}

@Composable
private fun PagerButton(icon: ImageVector, description: String, enabled: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        color = if (enabled) ArizColors.Brand else ArizColors.Edge,
        modifier = Modifier.size(44.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = description, tint = Color.White)
        }
    }
}
