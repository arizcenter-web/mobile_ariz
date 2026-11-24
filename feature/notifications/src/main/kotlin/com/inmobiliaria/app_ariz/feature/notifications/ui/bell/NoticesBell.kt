package com.inmobiliaria.app_ariz.feature.notifications.ui.bell

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.inmobiliaria.app_ariz.core.designsystem.theme.ArizColors
import com.inmobiliaria.app_ariz.feature.notifications.R

private const val MaxShown = 9

/** Texto de la insignia: el número, o `9+` cuando hay más. */
internal fun badgeText(unread: Int): String = if (unread > MaxShown) "$MaxShown+" else unread.toString()

/**
 * Campana con la cantidad de avisos sin leer. Se actualiza cada vez que la pantalla vuelve a primer plano.
 * Solo debe mostrarse con la sesión iniciada: sin ella, el backend responde 401 y la app pediría iniciar sesión.
 */
@Composable
fun NoticesBell(onClick: () -> Unit, modifier: Modifier = Modifier, tint: Color = Color.White, viewModel: NoticesBellViewModel = hiltViewModel()) {
    val unread by viewModel.unread.collectAsStateWithLifecycle()
    LifecycleResumeEffect(Unit) {
        viewModel.refresh()
        onPauseOrDispose {}
    }
    IconButton(onClick = onClick, modifier = modifier) {
        BadgedBox(
            badge = {
                if (unread > 0) Badge(containerColor = ArizColors.Accent, contentColor = ArizColors.Brand) { Text(badgeText(unread)) }
            },
        ) {
            Icon(Icons.Outlined.Notifications, contentDescription = stringResource(R.string.ntf_title), tint = tint)
        }
    }
}
