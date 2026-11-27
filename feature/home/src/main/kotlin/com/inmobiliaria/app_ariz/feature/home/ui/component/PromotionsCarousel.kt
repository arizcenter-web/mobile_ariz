package com.inmobiliaria.app_ariz.feature.home.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.inmobiliaria.app_ariz.core.designsystem.theme.ArizColors
import com.inmobiliaria.app_ariz.feature.home.domain.model.Promotion
import kotlinx.coroutines.delay

private const val AutoAdvanceMillis = 5_000L

/** Carrusel de promociones vigentes (`hero-promotions-carousel.tsx`): avanza solo y también se desliza. */
@Composable
internal fun PromotionsCarousel(promotions: List<Promotion>, modifier: Modifier = Modifier) {
    val pager = rememberPagerState { promotions.size }
    // Se reinicia con cada página: tras deslizar a mano, la siguiente espera el tiempo completo.
    LaunchedEffect(pager.settledPage, promotions.size) {
        if (promotions.size > 1) {
            delay(AutoAdvanceMillis)
            pager.animateScrollToPage((pager.settledPage + 1) % promotions.size)
        }
    }
    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        HorizontalPager(state = pager, contentPadding = PaddingValues(horizontal = 16.dp), pageSpacing = 8.dp) { page ->
            AsyncImage(
                model = promotions[page].imageUrl,
                contentDescription = promotions[page].title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(2f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(ArizColors.BrandSoft),
            )
        }
        if (promotions.size > 1) {
            Row(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(promotions.size) { index ->
                    val selected = index == pager.currentPage
                    Box(
                        Modifier
                            .height(8.dp)
                            .width(if (selected) 22.dp else 8.dp)
                            .background(if (selected) ArizColors.Accent else ArizColors.Edge, CircleShape),
                    )
                }
            }
        }
    }
}
