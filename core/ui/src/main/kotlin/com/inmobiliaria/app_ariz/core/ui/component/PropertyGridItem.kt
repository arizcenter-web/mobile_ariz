package com.inmobiliaria.app_ariz.core.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.inmobiliaria.app_ariz.core.designsystem.theme.ArizColors
import com.inmobiliaria.app_ariz.core.model.property.ListingOperation
import com.inmobiliaria.app_ariz.core.model.property.PropertySummary
import com.inmobiliaria.app_ariz.core.ui.format.formatArea
import com.inmobiliaria.app_ariz.core.ui.format.formatPrice

/** Tarjeta compacta de propiedad para la grilla de 2 por fila: foto arriba, precio, título, lugar y características. */
@Composable
fun PropertyGridItem(
    property: PropertySummary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isFavorite: Boolean = false,
    onFavoriteClick: (() -> Unit)? = null,
) {
    Surface(onClick = onClick, modifier = modifier, shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface, shadowElevation = 3.dp) {
        Column {
            Box(Modifier.fillMaxWidth().height(128.dp).background(ArizColors.BrandSoft)) {
                property.coverImageUrl?.let {
                    AsyncImage(model = it, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                }
                Text(
                    when (property.operation) {
                        ListingOperation.RENT -> "ALQUILER"
                        ListingOperation.SALE -> "VENTA"
                        ListingOperation.OTHER -> "INVERSIÓN"
                    },
                    modifier = Modifier.align(Alignment.TopStart).padding(8.dp).background(ArizColors.Brand, RoundedCornerShape(50)).padding(horizontal = 8.dp, vertical = 3.dp),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Black),
                    color = Color.White,
                )
                if (onFavoriteClick != null) {
                    FavoriteHeart(
                        isFavorite = isFavorite,
                        onClick = onFavoriteClick,
                        contentDescription = if (isFavorite) "Quitar de favoritos" else "Guardar en favoritos",
                        modifier = Modifier.align(Alignment.TopEnd).padding(6.dp),
                    )
                }
            }
            Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    buildString {
                        append(formatPrice(property.price, property.currency))
                        if (property.operation == ListingOperation.RENT) append(" / mes")
                    },
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                    color = ArizColors.Brand,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    property.title,
                    modifier = Modifier.height(36.dp),
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold, lineHeight = 18.sp),
                    color = ArizColors.Ink,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    Icon(Icons.Outlined.Place, contentDescription = null, modifier = Modifier.size(13.dp), tint = ArizColors.Accent)
                    Text(property.district, style = MaterialTheme.typography.labelSmall, color = ArizColors.Muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                val specs = listOf(
                    formatArea(property.areaM2),
                    if (property.bedrooms > 0) "${property.bedrooms} dorm." else "",
                    if (property.bathrooms > 0) "${property.bathrooms} baños" else "",
                ).filter { it.isNotEmpty() }
                Text(
                    specs.joinToString(" · "),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.SemiBold),
                    color = ArizColors.Brand.copy(alpha = 0.75f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
