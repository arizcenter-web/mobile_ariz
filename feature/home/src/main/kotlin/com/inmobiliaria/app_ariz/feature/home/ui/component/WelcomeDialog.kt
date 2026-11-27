package com.inmobiliaria.app_ariz.feature.home.ui.component

import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.inmobiliaria.app_ariz.core.designsystem.theme.ArizColors
import com.inmobiliaria.app_ariz.feature.home.R
import com.inmobiliaria.app_ariz.feature.home.domain.model.WelcomePrompt

/** La misma foto que usa el aviso del web. */
private const val PropertyImageUrl =
    "https://media.istockphoto.com/id/2245391090/es/foto/familia-jugando-con-caja-de-mudanza-en-casa-nueva.webp" +
        "?a=1&b=1&s=612x612&w=0&k=20&c=0_177hCGXeWN4-DkBhr25PtKDopvuxbm4-Dmvw6JW5w="

/** Aviso de bienvenida. Cerrarlo por cualquier vía lo da por visto. */
@Composable
internal fun WelcomeDialog(prompt: WelcomePrompt, onAccept: () -> Unit, onDismiss: () -> Unit) {
    val rewards = prompt == WelcomePrompt.REWARDS
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(16.dp), color = if (rewards) ArizColors.Brand else Color.White) {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Box {
                    val imageModifier = Modifier.fillMaxWidth().height(200.dp)
                    if (rewards) {
                        Image(
                            painterResource(R.drawable.home_welcome_rewards),
                            contentDescription = null,
                            modifier = imageModifier,
                            contentScale = ContentScale.Crop,
                        )
                    } else {
                        // Sin conexión queda el fondo azul suave en vez de un hueco blanco.
                        AsyncImage(
                            PropertyImageUrl,
                            contentDescription = null,
                            modifier = imageModifier.background(ArizColors.BrandSoft),
                            contentScale = ContentScale.Crop,
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.align(Alignment.TopEnd).padding(8.dp).size(36.dp).background(Color.White, CircleShape),
                    ) {
                        Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.home_welcome_close), tint = ArizColors.Brand)
                    }
                }
                Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (rewards) RewardsText() else PropertyText()
                    AcceptButton(
                        label = if (rewards) R.string.home_welcome_rewards_accept else R.string.home_welcome_property_accept,
                        container = if (rewards) ArizColors.Accent else ArizColors.Brand,
                        content = if (rewards) ArizColors.Brand else Color.White,
                        onClick = onAccept,
                    )
                    TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            stringResource(if (rewards) R.string.home_welcome_rewards_later else R.string.home_welcome_property_later),
                            color = if (rewards) Color.White else ArizColors.Muted,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PropertyText() {
    Text(stringResource(R.string.home_welcome_property_title), style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black), color = ArizColors.Ink)
    Text(stringResource(R.string.home_welcome_property_highlight), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black), color = ArizColors.Accent)
    Text(stringResource(R.string.home_welcome_property_text), style = MaterialTheme.typography.bodyMedium, color = ArizColors.Muted)
}

@Composable
private fun RewardsText() {
    Text(
        stringResource(R.string.home_welcome_rewards_eyebrow),
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, letterSpacing = 1.8.sp),
        color = ArizColors.Accent,
    )
    Text(stringResource(R.string.home_welcome_rewards_title), style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black), color = Color.White)
    Text(stringResource(R.string.home_welcome_rewards_text), style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.85f))
}

@Composable
private fun AcceptButton(@StringRes label: Int, container: Color, content: Color, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(48.dp),
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.buttonColors(containerColor = container, contentColor = content),
    ) {
        Text(stringResource(label), fontWeight = FontWeight.Black)
    }
}
