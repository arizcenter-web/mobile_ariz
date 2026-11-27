package com.inmobiliaria.app_ariz.feature.home.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.inmobiliaria.app_ariz.core.designsystem.theme.ArizColors
import com.inmobiliaria.app_ariz.feature.home.R

/** Estrellas de cada testimonio, en el mismo orden que los arreglos de `strings.xml` (los del web). */
private val Ratings = listOf(5, 5, 5, 5, 5, 5, 4, 4, 5, 5)
private const val MaxStars = 5
private val StarColor = Color(0xFFF5B800)

/** "Lo que dicen nuestros clientes" (`testimonials-section.tsx`): tarjetas deslizables. */
@Composable
internal fun TestimonialsSection(modifier: Modifier = Modifier) {
    val names = stringArrayResource(R.array.home_testimonial_names)
    val roles = stringArrayResource(R.array.home_testimonial_roles)
    val quotes = stringArrayResource(R.array.home_testimonial_quotes)
    val cardWidth = LocalConfiguration.current.screenWidthDp.dp - 56.dp
    val listState = rememberLazyListState()

    Column(modifier.fillMaxWidth().background(Color.White).padding(vertical = 36.dp)) {
        SectionHeading(
            R.string.home_testimonials_eyebrow,
            R.string.home_testimonials_title,
            R.string.home_testimonials_description,
            Modifier.padding(horizontal = 16.dp),
        )
        LazyRow(
            state = listState,
            modifier = Modifier.padding(top = 20.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            flingBehavior = rememberSnapFlingBehavior(lazyListState = listState),
        ) {
            items(names.size) { index ->
                TestimonialCard(names[index], roles[index], quotes[index], Ratings[index], Modifier.width(cardWidth))
            }
        }
    }
}

@Composable
private fun TestimonialCard(name: String, role: String, quote: String, rating: Int, modifier: Modifier) {
    val shape = RoundedCornerShape(10.dp)
    Column(
        modifier.height(230.dp).background(Color.White, shape).border(1.dp, ArizColors.Edge, shape).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.size(48.dp).background(ArizColors.Brand, CircleShape), contentAlignment = Alignment.Center) {
                Text(name.take(1), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black), color = ArizColors.Accent)
            }
            Column {
                Text(name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = ArizColors.Brand)
                Text(role, style = MaterialTheme.typography.bodySmall, color = ArizColors.Muted)
            }
        }
        val ratingLabel = stringResource(R.string.home_testimonials_rating, rating, MaxStars)
        Row(Modifier.semantics { contentDescription = ratingLabel }) {
            repeat(MaxStars) { star ->
                Icon(Icons.Filled.Star, contentDescription = null, modifier = Modifier.size(18.dp), tint = if (star < rating) StarColor else ArizColors.Edge)
            }
        }
        Text("“$quote”", style = MaterialTheme.typography.bodyMedium, color = ArizColors.BodyMuted)
    }
}
