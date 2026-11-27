package com.inmobiliaria.app_ariz.feature.home.ui.component

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.inmobiliaria.app_ariz.core.designsystem.component.ArizPrimaryButton
import com.inmobiliaria.app_ariz.core.designsystem.component.ArizSecondaryButton
import com.inmobiliaria.app_ariz.core.designsystem.theme.ArizColors
import com.inmobiliaria.app_ariz.feature.home.R

private class AccountFeature(val icon: ImageVector, @StringRes val title: Int, @StringRes val description: Int)

private val Features = listOf(
    AccountFeature(Icons.Outlined.Tune, R.string.home_account_search_title, R.string.home_account_search_text),
    AccountFeature(Icons.Outlined.FavoriteBorder, R.string.home_account_favorites_title, R.string.home_account_favorites_text),
    AccountFeature(Icons.Outlined.NotificationsNone, R.string.home_account_alerts_title, R.string.home_account_alerts_text),
    AccountFeature(Icons.AutoMirrored.Outlined.Chat, R.string.home_account_contact_title, R.string.home_account_contact_text),
)

/**
 * "Encuentra tu próximo espacio sin perder ninguna oportunidad" (`account-cta-section.tsx`). Con sesión iniciada no se
 * ofrece crear una cuenta.
 */
@Composable
internal fun AccountCtaSection(
    isSignedIn: Boolean,
    onRegisterClick: () -> Unit,
    onAboutClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier.fillMaxWidth().background(ArizColors.BrandSoft).padding(horizontal = 16.dp, vertical = 36.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        SectionHeading(R.string.home_account_eyebrow, R.string.home_account_title, R.string.home_account_description)
        Features.forEach { Feature(it) }
        if (!isSignedIn) {
            ArizPrimaryButton(
                text = stringResource(R.string.home_account_register),
                onClick = onRegisterClick,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        ArizSecondaryButton(onClick = onAboutClick, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.home_account_about), color = ArizColors.Brand, fontWeight = FontWeight.Black)
        }
    }
}

@Composable
private fun Feature(feature: AccountFeature) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.size(40.dp).background(Color.White, RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) {
            Icon(feature.icon, contentDescription = null, modifier = Modifier.size(20.dp), tint = ArizColors.Brand)
        }
        Column(Modifier.weight(1f)) {
            Text(stringResource(feature.title), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black), color = ArizColors.Brand)
            Text(stringResource(feature.description), style = MaterialTheme.typography.bodySmall, color = ArizColors.BodyMuted)
        }
    }
}
