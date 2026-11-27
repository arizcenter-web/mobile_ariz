package com.inmobiliaria.app_ariz.feature.simulator.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.inmobiliaria.app_ariz.core.designsystem.component.ArizPrimaryButton
import com.inmobiliaria.app_ariz.core.designsystem.component.ArizTextField
import com.inmobiliaria.app_ariz.core.designsystem.theme.ArizColors
import com.inmobiliaria.app_ariz.core.ui.component.PanelPage
import com.inmobiliaria.app_ariz.feature.simulator.R
import com.inmobiliaria.app_ariz.feature.simulator.domain.Quote
import com.inmobiliaria.app_ariz.feature.simulator.domain.QuoteError
import com.inmobiliaria.app_ariz.feature.simulator.domain.QuoteField
import com.inmobiliaria.app_ariz.feature.simulator.domain.QuoteInput
import com.inmobiliaria.app_ariz.feature.simulator.domain.QuoteResult
import com.inmobiliaria.app_ariz.feature.simulator.domain.simulateQuote
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

private val InputSaver = androidx.compose.runtime.saveable.listSaver<QuoteInput, Any>(
    save = { listOf(it.price, it.initial, it.months, it.annualPercent) },
    restore = { QuoteInput(it[0] as String, it[1] as String, it[2] as String, it[3] as String) },
)

internal fun soles(amount: Double): String =
    "S/ " + DecimalFormat("#,##0.00", DecimalFormatSymbols(Locale.US)).format(amount)

/**
 * Simulador de cuotas, público y sin conexión: todo se calcula en el teléfono. No tiene ViewModel porque no hay datos que
 * cargar; lo escrito se conserva al girar la pantalla.
 */
@Composable
fun SimulatorScreen(onBackClick: () -> Unit, modifier: Modifier = Modifier) {
    var input by rememberSaveable(stateSaver = InputSaver) { mutableStateOf(QuoteInput()) }
    val result = remember(input) { simulateQuote(input) }
    val quote = (result as? QuoteResult.Success)?.quote
    val errors = (result as? QuoteResult.Invalid)?.errors.orEmpty()

    PanelPage(
        eyebrow = stringResource(R.string.sim_eyebrow),
        title = stringResource(R.string.sim_title),
        subtitle = stringResource(R.string.sim_subtitle),
        onBackClick = onBackClick,
        backDescription = stringResource(R.string.sim_back),
        modifier = modifier,
    ) {
        AmountField(R.string.sim_price, input.price, errors[QuoteField.PRICE]) { input = input.copy(price = it) }
        AmountField(R.string.sim_initial, input.initial, errors[QuoteField.INITIAL]) { input = input.copy(initial = it) }
        AmountField(R.string.sim_term, input.months, errors[QuoteField.MONTHS], keyboardType = KeyboardType.Number) {
            input = input.copy(months = it)
        }
        AmountField(R.string.sim_interest, input.annualPercent, errors[QuoteField.INTEREST], ImeAction.Done) {
            input = input.copy(annualPercent = it)
        }
        ResultCard(quote)
        CopyButton(input, quote)
        Text(stringResource(R.string.sim_disclaimer), style = MaterialTheme.typography.bodySmall, color = ArizColors.Muted)
    }
}

@Composable
private fun AmountField(
    @StringRes label: Int,
    value: String,
    error: QuoteError?,
    imeAction: ImeAction = ImeAction.Next,
    keyboardType: KeyboardType = KeyboardType.Decimal,
    onValueChange: (String) -> Unit,
) {
    ArizTextField(
        value = value,
        onValueChange = onValueChange,
        label = stringResource(label),
        errorText = error?.let { stringResource(it.message()) },
        keyboardType = keyboardType,
        imeAction = imeAction,
    )
}

@StringRes
private fun QuoteError.message(): Int = when (this) {
    QuoteError.PRICE_REQUIRED -> R.string.sim_error_price
    QuoteError.INITIAL_REQUIRED -> R.string.sim_error_initial
    QuoteError.INITIAL_TOO_HIGH -> R.string.sim_error_initial_high
    QuoteError.MONTHS_INVALID -> R.string.sim_error_months
    QuoteError.INTEREST_OUT_OF_RANGE -> R.string.sim_error_interest
}

@Composable
private fun ResultCard(quote: Quote?) {
    val empty = stringResource(R.string.sim_empty)
    Column(
        Modifier.fillMaxWidth().background(ArizColors.Brand, RoundedCornerShape(18.dp)).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            stringResource(R.string.sim_monthly).uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
            color = Color.White.copy(alpha = 0.75f),
        )
        Text(
            quote?.let { soles(it.monthly) } ?: empty,
            style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Black),
            color = ArizColors.Accent,
        )
        HorizontalDivider(color = Color.White.copy(alpha = 0.15f))
        ResultRow(R.string.sim_financed, quote?.let { soles(it.financed) } ?: empty)
        ResultRow(R.string.sim_installments_total, quote?.let { soles(it.installmentsTotal) } ?: empty)
        ResultRow(R.string.sim_total, quote?.let { soles(it.total) } ?: empty)
    }
}

@Composable
private fun ResultRow(@StringRes label: Int, value: String) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Text(stringResource(label), style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.75f))
        Text(value, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Black), color = Color.White)
    }
}

@Composable
private fun CopyButton(input: QuoteInput, quote: Quote?) {
    val clipboard = LocalClipboardManager.current
    // Se reinicia al cambiar cualquier dato: lo copiado ya no sería lo que se ve.
    var copied by remember(input) { mutableStateOf(false) }
    val summary = quote?.let {
        stringResource(
            R.string.sim_summary,
            soles(it.price),
            soles(it.initial),
            input.months,
            input.annualPercent,
            soles(it.monthly),
            soles(it.total),
        )
    }
    ArizPrimaryButton(
        text = stringResource(if (copied) R.string.sim_copied else R.string.sim_copy),
        onClick = {
            summary?.let {
                clipboard.setText(AnnotatedString(it))
                copied = true
            }
        },
        modifier = Modifier.fillMaxWidth(),
        enabled = summary != null,
    )
}
