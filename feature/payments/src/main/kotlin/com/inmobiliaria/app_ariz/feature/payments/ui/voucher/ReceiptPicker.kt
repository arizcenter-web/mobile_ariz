package com.inmobiliaria.app_ariz.feature.payments.ui.voucher

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.inmobiliaria.app_ariz.core.designsystem.component.ArizSecondaryButton
import com.inmobiliaria.app_ariz.core.designsystem.theme.ArizColors
import com.inmobiliaria.app_ariz.feature.payments.R

/**
 * Elegir la imagen de un comprobante desde la galería y ver cómo quedó. Lo usan las hojas de envío de boletas y de
 * solicitud de membresía.
 */
@Composable
internal fun ReceiptPicker(imageUri: String?, onPick: (String) -> Unit, enabled: Boolean, modifier: Modifier = Modifier) {
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onPick(uri.toString())
    }
    val pick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }

    Column(modifier, verticalArrangement = Arrangement.spacedBy(14.dp)) {
        if (imageUri == null) {
            ArizSecondaryButton(onClick = pick, modifier = Modifier.fillMaxWidth().height(96.dp), enabled = enabled) {
                Text(stringResource(R.string.pay_voucher_pick), color = ArizColors.Brand, fontWeight = FontWeight.SemiBold)
            }
        } else {
            AsyncImage(
                model = imageUri,
                contentDescription = stringResource(R.string.pay_voucher_preview),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.dp, ArizColors.Edge, RoundedCornerShape(14.dp)),
            )
            ArizSecondaryButton(onClick = pick, modifier = Modifier.fillMaxWidth(), enabled = enabled) {
                Text(stringResource(R.string.pay_voucher_change))
            }
        }
        Text(stringResource(R.string.pay_voucher_hint), style = MaterialTheme.typography.bodySmall, color = ArizColors.Muted)
    }
}
