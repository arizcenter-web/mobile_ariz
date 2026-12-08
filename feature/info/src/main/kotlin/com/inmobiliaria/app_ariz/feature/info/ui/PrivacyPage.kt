package com.inmobiliaria.app_ariz.feature.info.ui

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.inmobiliaria.app_ariz.core.designsystem.theme.ArizColors
import com.inmobiliaria.app_ariz.feature.info.R

/** Política de privacidad (`politica-de-privacidad/page.tsx`). */
@Composable
internal fun PrivacyPage(onBackClick: () -> Unit, modifier: Modifier = Modifier) {
    val sections = listOf(
        R.string.info_privacy_1_title to listOf(R.string.info_privacy_1_p1),
        R.string.info_privacy_2_title to listOf(R.string.info_privacy_2_p1, R.string.info_privacy_2_p2, R.string.info_privacy_2_p3, R.string.info_privacy_2_p4, R.string.info_privacy_2_p5),
        R.string.info_privacy_3_title to listOf(R.string.info_privacy_3_p1),
        R.string.info_privacy_4_title to listOf(R.string.info_privacy_4_p1),
        R.string.info_privacy_5_title to listOf(R.string.info_privacy_5_p1),
        R.string.info_privacy_6_title to listOf(R.string.info_privacy_6_p1),
        R.string.info_privacy_7_title to listOf(R.string.info_privacy_7_p1),
    )
    val uriHandler = LocalUriHandler.current
    val deletionMail = "mailto:" + stringResource(R.string.info_privacy_email) +
        "?subject=" + Uri.encode(stringResource(R.string.info_privacy_delete_subject))
    InfoPageLayout(
        eyebrow = stringResource(R.string.info_privacy_eyebrow),
        title = stringResource(R.string.info_privacy_title),
        subtitle = stringResource(R.string.info_privacy_updated),
        onBackClick = onBackClick,
        modifier = modifier,
    ) {
        InfoCard {
            sections.forEach { (title, paragraphs) ->
                Column(modifier = Modifier.padding(top = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(title),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                        color = ArizColors.Brand,
                    )
                    paragraphs.forEach { BodyText(stringResource(it)) }
                }
            }
            BrandButton(stringResource(R.string.info_privacy_delete_action), onClick = { uriHandler.openUri(deletionMail) })
        }
    }
}
