package com.inmobiliaria.app_ariz.feature.projects.ui.plan

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.inmobiliaria.app_ariz.core.designsystem.theme.ArizColors
import com.inmobiliaria.app_ariz.core.model.common.Currency
import com.inmobiliaria.app_ariz.core.ui.format.formatPrice
import com.inmobiliaria.app_ariz.feature.projects.R
import com.inmobiliaria.app_ariz.feature.projects.domain.model.LotStatus
import com.inmobiliaria.app_ariz.feature.projects.domain.model.PaymentMode
import com.inmobiliaria.app_ariz.feature.projects.domain.model.PublicPlanLot
import com.inmobiliaria.app_ariz.feature.projects.domain.model.budgetAmount
import com.inmobiliaria.app_ariz.feature.projects.domain.model.findBudgetLots
import kotlin.math.roundToInt

private const val PageSize = 10

internal val PublicPlanLot.color: Color
    get() = appearance?.color?.toColorOrNull() ?: statusColor(status.name)

private fun String.toColorOrNull(): Color? =
    takeIf { it.length == 7 && it.startsWith("#") }?.drop(1)?.toLongOrNull(16)?.let { Color(0xFF000000 or it) }

@Composable
internal fun PublicPlanLot.statusText(): String = appearance?.label ?: statusLabel(status.name)

/** Los estados presentes en el plano, con su color y cuántos lotes hay en cada uno. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun LotLegend(lots: List<PublicPlanLot>, modifier: Modifier = Modifier) {
    val groups = lots.map { it.statusText() to it.color }.groupingBy { it }.eachCount()
    FlowRow(modifier, horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        groups.forEach { (state, count) ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(Modifier.size(10.dp).background(state.second, CircleShape))
                Text("${state.first} ($count)", style = MaterialTheme.typography.labelMedium, color = ArizColors.Ink)
            }
        }
    }
}

@Composable
private fun Panel(content: @Composable () -> Unit) {
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, ArizColors.Edge)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { content() }
    }
}

/** Cantidades por estado y avance de ventas. */
@Composable
internal fun SalesProgress(lots: List<PublicPlanLot>) {
    if (lots.isEmpty()) return
    val sold = lots.count { it.status == LotStatus.SOLD }.toFloat() / lots.size
    Panel {
        LotLegend(lots)
        Row {
            Text(stringResource(R.string.projects_sales_progress), Modifier.weight(1f), color = ArizColors.Muted)
            Text("${(sold * 100).roundToInt()}%", fontWeight = FontWeight.Black, color = ArizColors.Brand)
        }
        LinearProgressIndicator(progress = { sold }, modifier = Modifier.fillMaxWidth(), color = ArizColors.Brand, trackColor = ArizColors.BrandSoft)
    }
}

/** "Un lote a tu medida": opciones según el presupuesto al contado o la cuota mensual. */
@Composable
internal fun LotBudgetFinder(lots: List<PublicPlanLot>, currency: Currency, onSelect: (PublicPlanLot) -> Unit) {
    var financed by rememberSaveable { mutableStateOf(false) }
    var amount by rememberSaveable { mutableStateOf("") }
    var shown by rememberSaveable { mutableStateOf(PageSize) }
    val mode = if (financed) PaymentMode.FINANCED else PaymentMode.CASH
    val budget = amount.toDoubleOrNull()
    val result = findBudgetLots(lots, mode, budget)
    fun reset(change: () -> Unit) {
        change()
        shown = PageSize
    }

    Panel {
        Text(stringResource(R.string.projects_finder_eyebrow), style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black), color = ArizColors.AccentHover)
        Text(stringResource(R.string.projects_finder_title), style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black), color = ArizColors.Brand)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = !financed, onClick = { reset { financed = false; amount = "" } }, label = { Text(stringResource(R.string.projects_finder_cash)) })
            FilterChip(selected = financed, onClick = { reset { financed = true; amount = "" } }, label = { Text(stringResource(R.string.projects_finder_financed)) })
        }
        OutlinedTextField(
            value = amount,
            onValueChange = { value -> reset { amount = value.filter { it.isDigit() || it == '.' }.take(12) } },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(if (financed) R.string.projects_finder_monthly else R.string.projects_finder_total)) },
            prefix = { Text(if (currency == Currency.PEN) "S/ " else "$ ") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        )
        result.cheapest?.let { lot ->
            TextButton(onClick = { onSelect(lot) }) {
                Text(
                    stringResource(
                        if (financed) R.string.projects_finder_cheapest_monthly else R.string.projects_finder_cheapest,
                        formatPrice(lot.budgetAmount(mode), currency),
                    ),
                    fontWeight = FontWeight.Bold,
                    color = ArizColors.Brand,
                )
            }
        }
        val entries = result.matches + result.nearby
        if (entries.isEmpty()) Text(stringResource(R.string.projects_finder_empty), color = ArizColors.Muted)
        entries.take(shown).forEach { lot ->
            val nearby = lot in result.nearby
            Surface(onClick = { onSelect(lot) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp), color = ArizColors.SurfaceMuted) {
                Row(Modifier.padding(10.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(R.string.projects_finder_lot, lot.code, lot.block), fontWeight = FontWeight.Bold, color = ArizColors.Brand)
                        Text(
                            if (nearby) {
                                stringResource(R.string.projects_finder_over, formatPrice(lot.budgetAmount(mode) - (budget ?: 0.0), currency))
                            } else {
                                "${lot.areaM2.toInt()} m²"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = ArizColors.Muted,
                        )
                    }
                    Text(formatPrice(lot.budgetAmount(mode), currency), fontWeight = FontWeight.Black, color = ArizColors.Ink)
                }
            }
        }
        if (entries.size > shown) {
            TextButton(onClick = { shown += PageSize }) { Text(stringResource(R.string.projects_finder_more, entries.size - shown), color = ArizColors.Brand) }
        }
    }
}
