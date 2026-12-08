package com.inmobiliaria.app_ariz.feature.projects.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.inmobiliaria.app_ariz.core.designsystem.theme.ArizColors
import com.inmobiliaria.app_ariz.core.model.project.ProjectSummary
import com.inmobiliaria.app_ariz.core.ui.format.formatPrice
import com.inmobiliaria.app_ariz.feature.projects.R

/** Tarjeta compacta de proyecto para la grilla de 2 por fila: portada, nombre, desarrolladora, distrito, etapa y precio. */
@Composable
fun ProjectGridItem(project: ProjectSummary, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(onClick = onClick, modifier = modifier, shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface, shadowElevation = 3.dp) {
        Column {
            Box(Modifier.fillMaxWidth().height(128.dp).background(ArizColors.BrandSoft)) {
                project.coverImageUrl?.let {
                    AsyncImage(model = it, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                }
                if (project.featured) {
                    Row(
                        Modifier.align(Alignment.TopStart).padding(8.dp).background(ArizColors.Accent, RoundedCornerShape(50)).padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Icon(Icons.Outlined.Star, contentDescription = null, modifier = Modifier.size(11.dp), tint = ArizColors.Brand)
                        Text(
                            stringResource(R.string.projects_card_featured),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Black),
                            color = ArizColors.Brand,
                        )
                    }
                }
                Text(
                    stringResource(project.stage.shortLabelRes()),
                    modifier = Modifier.align(Alignment.BottomStart).padding(8.dp).background(ArizColors.Brand, RoundedCornerShape(50)).padding(horizontal = 8.dp, vertical = 3.dp),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                    color = Color.White,
                    maxLines = 1,
                )
            }
            Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    project.name,
                    modifier = Modifier.height(40.dp),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                    color = ArizColors.Brand,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    project.developer.ifBlank { stringResource(R.string.projects_card_developer_fallback) },
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                    color = ArizColors.Accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    Icon(Icons.Outlined.Place, contentDescription = null, modifier = Modifier.size(13.dp), tint = ArizColors.Muted)
                    Text(project.district, style = MaterialTheme.typography.labelSmall, color = ArizColors.Muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Text(
                    stringResource(R.string.projects_card_from, formatPrice(project.cheapestPrice ?: project.priceFrom, project.currency)),
                    modifier = Modifier.padding(top = 2.dp),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                    color = ArizColors.Brand,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
