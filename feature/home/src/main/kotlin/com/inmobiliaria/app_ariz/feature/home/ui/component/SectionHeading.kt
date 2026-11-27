package com.inmobiliaria.app_ariz.feature.home.ui.component

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import com.inmobiliaria.app_ariz.core.designsystem.theme.ArizColors

/** Cabecera de las secciones editoriales del inicio: antetítulo dorado, título y descripción. */
@Composable
internal fun SectionHeading(
    @StringRes eyebrow: Int,
    @StringRes title: Int,
    @StringRes description: Int,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            stringResource(eyebrow),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, letterSpacing = 1.8.sp),
            color = ArizColors.Accent,
        )
        Text(stringResource(title), style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black), color = ArizColors.Heading)
        Text(stringResource(description), style = MaterialTheme.typography.bodyMedium, color = ArizColors.BodyMuted)
    }
}
