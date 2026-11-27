package com.inmobiliaria.app_ariz.feature.home.ui.component

import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inmobiliaria.app_ariz.core.common.ArizContact
import com.inmobiliaria.app_ariz.core.designsystem.theme.ArizColors
import com.inmobiliaria.app_ariz.feature.home.R

private val WhatsAppGreen = Color(0xFF25D366)

private class IconLabel(val icon: ImageVector, @StringRes val label: Int)

private val TrustItems = listOf(
    IconLabel(Icons.Outlined.CheckCircle, R.string.home_invest_trust_legal),
    IconLabel(Icons.AutoMirrored.Outlined.Chat, R.string.home_invest_trust_advice),
    IconLabel(Icons.Outlined.ShowChart, R.string.home_invest_trust_value),
)

private class InvestCard(val icon: ImageVector, @StringRes val title: Int, @StringRes val description: Int, @StringRes val metric: Int)

private val InvestCards = listOf(
    InvestCard(Icons.Outlined.ShowChart, R.string.home_invest_card_1_title, R.string.home_invest_card_1_text, R.string.home_invest_card_1_metric),
    InvestCard(Icons.Outlined.AutoAwesome, R.string.home_invest_card_2_title, R.string.home_invest_card_2_text, R.string.home_invest_card_2_metric),
)

private val Pillars = listOf(
    IconLabel(Icons.Outlined.Home, R.string.home_growth_pillar_live),
    IconLabel(Icons.Outlined.ShowChart, R.string.home_growth_pillar_invest),
    IconLabel(Icons.Outlined.Apartment, R.string.home_growth_pillar_build),
    IconLabel(Icons.Outlined.AutoAwesome, R.string.home_growth_pillar_grow),
)

/** "Oportunidades de inversión inmobiliaria" (`investment-entry-section.tsx`). */
@Composable
internal fun InvestmentEntrySection(onInvestClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        SectionHeading(R.string.home_invest_eyebrow, R.string.home_invest_title, R.string.home_invest_description)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TrustItems.forEach { item ->
                Column(
                    Modifier.weight(1f).background(Color.White, RoundedCornerShape(8.dp)).padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(item.icon, contentDescription = null, modifier = Modifier.size(20.dp), tint = ArizColors.Accent)
                    Text(
                        stringResource(item.label),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                        color = ArizColors.Brand,
                    )
                }
            }
        }
        InvestCards.forEach { InvestmentCard(it, onInvestClick) }
    }
}

@Composable
private fun InvestmentCard(card: InvestCard, onClick: () -> Unit) {
    val shape = RoundedCornerShape(8.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .background(Color.White, shape)
            .border(1.dp, ArizColors.Edge, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Icon(card.icon, contentDescription = null, modifier = Modifier.size(28.dp), tint = ArizColors.Accent)
            Spacer(Modifier.weight(1f))
            Text(stringResource(card.metric), style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black), color = ArizColors.Brand)
        }
        Text(stringResource(card.title), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black), color = ArizColors.Brand)
        Text(stringResource(card.description), style = MaterialTheme.typography.bodyMedium, color = ArizColors.BodyMuted)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(stringResource(R.string.home_invest_card_action), style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black), color = ArizColors.Brand)
            Icon(Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp), tint = ArizColors.Brand)
        }
    }
}

/** "Haz crecer tu inversión con Ariz Proyectos" (`investment-growth-banner.tsx`). */
@Composable
internal fun GrowthBanner(onInvestClick: () -> Unit, modifier: Modifier = Modifier) {
    val uriHandler = LocalUriHandler.current
    val whatsappMessage = stringResource(R.string.home_growth_whatsapp_message)
    Box(modifier.fillMaxWidth().background(ArizColors.Brand)) {
        Image(
            painterResource(R.drawable.home_growth_banner),
            contentDescription = null,
            modifier = Modifier.matchParentSize(),
            contentScale = ContentScale.Crop,
        )
        // Velo azul para que el texto se lea sobre la foto.
        Box(Modifier.matchParentSize().background(Brush.verticalGradient(listOf(ArizColors.Brand.copy(alpha = 0.94f), ArizColors.Brand.copy(alpha = 0.72f)))))
        Column(Modifier.padding(horizontal = 16.dp, vertical = 32.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                stringResource(R.string.home_growth_eyebrow),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, letterSpacing = 1.8.sp),
                color = ArizColors.Accent,
            )
            Text(stringResource(R.string.home_growth_title), style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black), color = Color.White)
            Text(stringResource(R.string.home_growth_description), style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.86f))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BannerButton(R.string.home_growth_whatsapp, WhatsAppGreen, Color.White, Modifier.weight(1f)) {
                    uriHandler.openUri(ArizContact.whatsappUrl(whatsappMessage))
                }
                BannerButton(R.string.home_growth_advice, ArizColors.Accent, ArizColors.Brand, Modifier.weight(1f), onInvestClick)
            }
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Pillars.forEach { Pillar(it, onInvestClick) }
            }
            Text(
                stringResource(R.string.home_growth_claim),
                modifier = Modifier.align(Alignment.End),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                color = ArizColors.Accent,
            )
        }
    }
}

@Composable
private fun BannerButton(@StringRes label: Int, container: Color, content: Color, modifier: Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier.height(44.dp),
        shape = RoundedCornerShape(6.dp),
        colors = ButtonDefaults.buttonColors(containerColor = container, contentColor = content),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 6.dp),
    ) {
        Text(stringResource(label), style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black), maxLines = 1)
    }
}

@Composable
private fun Pillar(pillar: IconLabel, onClick: () -> Unit) {
    Column(
        Modifier.width(72.dp).clickable(role = Role.Button, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(Modifier.size(48.dp).border(1.dp, ArizColors.Accent, CircleShape), contentAlignment = Alignment.Center) {
            Icon(pillar.icon, contentDescription = null, modifier = Modifier.size(20.dp), tint = ArizColors.Accent)
        }
        Text(stringResource(pillar.label), style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black), color = Color.White)
    }
}
