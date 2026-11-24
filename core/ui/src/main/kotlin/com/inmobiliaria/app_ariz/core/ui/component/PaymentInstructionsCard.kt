package com.inmobiliaria.app_ariz.core.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.inmobiliaria.app_ariz.core.common.PaymentInstructions
import com.inmobiliaria.app_ariz.core.designsystem.theme.ArizColors

/**
 * "Datos para realizar el pago" (Yape/Plin y cuenta de ARIZ), igual que en el web. Si no se configuró ningún medio de
 * pago, pide contactar a ARIZ para confirmarlo en vez de mostrar datos vacíos.
 */
@Composable
fun PaymentInstructionsCard(
    title: String,
    notConfigured: String,
    modifier: Modifier = Modifier,
    instructions: PaymentInstructions = PaymentInstructions.Current,
) {
    Column(
        modifier = modifier.fillMaxWidth().background(ArizColors.Canvas, RoundedCornerShape(14.dp)).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = ArizColors.Ink)
        if (!instructions.isConfigured) {
            Text(notConfigured, style = MaterialTheme.typography.bodyMedium, color = ArizColors.Muted)
            return@Column
        }
        instructions.lines().forEach { (label, value) ->
            Text("$label: $value", style = MaterialTheme.typography.bodyMedium, color = ArizColors.Ink)
        }
    }
}

/** Las líneas con dato, en el orden en que se muestran: (etiqueta, valor). */
internal fun PaymentInstructions.lines(): List<Pair<String, String>> = listOf(
    "Yape / Plin" to yapePlinNumber,
    (bankName.ifBlank { "Cuenta" }) to bankAccount,
    "CCI" to bankCci,
    "Titular" to accountHolder,
).filter { it.second.isNotBlank() }
