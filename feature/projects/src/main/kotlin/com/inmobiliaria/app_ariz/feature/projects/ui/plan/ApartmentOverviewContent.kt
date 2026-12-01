package com.inmobiliaria.app_ariz.feature.projects.ui.plan

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.OpenWith
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.FilledIconToggleButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.inmobiliaria.app_ariz.core.designsystem.theme.ArizColors
import com.inmobiliaria.app_ariz.core.model.common.Currency
import com.inmobiliaria.app_ariz.core.ui.format.formatPrice
import com.inmobiliaria.app_ariz.feature.projects.R
import com.inmobiliaria.app_ariz.feature.projects.domain.model.ApartmentOverview
import com.inmobiliaria.app_ariz.feature.projects.domain.model.ApartmentStatus
import com.inmobiliaria.app_ariz.feature.projects.domain.model.OverviewApartment
import com.inmobiliaria.app_ariz.feature.projects.domain.model.PlanFrame

internal val ApartmentStatus.color: Color
    get() = when (this) {
        ApartmentStatus.AVAILABLE -> Color(0xFF16A34A)
        ApartmentStatus.RESERVED -> Color(0xFFD4A017)
        ApartmentStatus.SOLD -> Color(0xFFDC2626)
        ApartmentStatus.PENDING -> Color(0xFF7C3AED)
        ApartmentStatus.PROMOTION -> Color(0xFFF59E0B)
        ApartmentStatus.SECOND_STAGE -> Color(0xFF0EA5E9)
    }

@Composable
private fun ApartmentStatus.label(): String = stringResource(
    when (this) {
        ApartmentStatus.AVAILABLE -> R.string.projects_lot_available
        ApartmentStatus.RESERVED -> R.string.projects_apt_reserved
        ApartmentStatus.SOLD -> R.string.projects_lot_sold
        ApartmentStatus.PENDING -> R.string.projects_apt_pending
        ApartmentStatus.PROMOTION -> R.string.projects_apt_promotion
        ApartmentStatus.SECOND_STAGE -> R.string.projects_apt_second_stage
    },
)

@Composable
private fun priceLabel(price: Double, currency: Currency): String =
    if (price > 0) formatPrice(price, currency) else stringResource(R.string.projects_apt_ask_price)

private fun area(value: Double): String = if (value % 1.0 == 0.0) value.toInt().toString() else "%.2f".format(value)

/** Plano general de departamentos (`crm-apartment-viewer.tsx`): filtros, dibujo, estados, lista y ficha. */
@Composable
internal fun ApartmentOverviewContent(overview: ApartmentOverview, currency: Currency) {
    var manzana by rememberSaveable { mutableStateOf<String?>(null) }
    var block by rememberSaveable { mutableStateOf<String?>(null) }
    var floor by rememberSaveable { mutableStateOf(overview.floors.first()) }
    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
    var pan by rememberSaveable { mutableStateOf(false) }
    // Vista movida a mano; `null` = la que encuadra el filtro elegido.
    var moved by remember { mutableStateOf<PlanFrame?>(null) }

    val units = overview.inGroup(manzana, block).filter { it.floor == floor }
    val frame = moved ?: overview.fittedFrame(manzana, block)
    fun choose(change: () -> Unit) {
        change()
        selectedId = null
        moved = null
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Chips(
            title = stringResource(R.string.projects_apt_manzana),
            options = listOf<String?>(null) + overview.manzanaNames,
            selected = manzana,
            label = { it ?: stringResource(R.string.projects_apt_all_feminine) },
            onSelect = { choose { manzana = it; block = null } },
        )
        Chips(
            title = stringResource(R.string.projects_apt_block),
            options = listOf<String?>(null) + overview.blockNames(manzana),
            selected = block,
            label = { it ?: stringResource(R.string.projects_plan_all) },
            onSelect = { choose { block = it } },
        )
        Chips(
            title = stringResource(R.string.projects_apt_floor),
            options = overview.floors,
            selected = floor,
            label = { it.toString() },
            onSelect = { choose { floor = it } },
        )

        Surface(shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, ArizColors.Edge), color = MaterialTheme.colorScheme.surface) {
            Column {
                Row(Modifier.padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    FilledIconToggleButton(
                        checked = pan,
                        onCheckedChange = { pan = it },
                        colors = IconButtonDefaults.filledIconToggleButtonColors(
                            containerColor = Color.Transparent,
                            contentColor = ArizColors.Brand,
                            checkedContainerColor = ArizColors.Brand,
                            checkedContentColor = Color.White,
                        ),
                    ) {
                        Icon(Icons.Outlined.OpenWith, stringResource(R.string.projects_apt_move))
                    }
                    IconButton(onClick = { moved = overview.zoom(frame, 0.8f) }) {
                        Icon(Icons.Outlined.Add, stringResource(R.string.projects_apt_zoom_in), tint = ArizColors.Brand)
                    }
                    IconButton(onClick = { moved = overview.zoom(frame, 1.25f) }) {
                        Icon(Icons.Outlined.Remove, stringResource(R.string.projects_apt_zoom_out), tint = ArizColors.Brand)
                    }
                    IconButton(onClick = { moved = null }) {
                        Icon(Icons.Outlined.Refresh, stringResource(R.string.projects_apt_reset), tint = ArizColors.Brand)
                    }
                }
                ApartmentPlanCanvas(
                    overview = overview,
                    units = units,
                    frame = frame,
                    selectedId = selectedId,
                    panEnabled = pan,
                    description = stringResource(R.string.projects_apt_plan_description),
                    onFrameChange = { moved = it },
                    onSelect = { selectedId = it },
                )
                Legend()
            }
        }

        units.firstOrNull { it.id == selectedId }?.let { ApartmentSheet(it, currency) { selectedId = null } }

        Text(
            stringResource(R.string.projects_apt_totals, overview.manzanaNames.size, overview.apartments.size),
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = ArizColors.Brand,
        )
        if (units.isEmpty()) Text(stringResource(R.string.projects_apt_empty), color = ArizColors.Muted)
        units.forEach { UnitRow(it, currency, selected = it.id == selectedId) { selectedId = it.id } }
    }
}

@Composable
private fun <T> Chips(title: String, options: List<T>, selected: T, label: @Composable (T) -> String, onSelect: (T) -> Unit) {
    Column {
        Text(title, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = ArizColors.Muted)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEach { option ->
                FilterChip(selected = option == selected, onClick = { onSelect(option) }, label = { Text(label(option)) })
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Legend() {
    FlowRow(
        Modifier.fillMaxWidth().padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        ApartmentStatus.entries.forEach { status ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(Modifier.size(10.dp).background(status.color, CircleShape))
                Text(status.label(), style = MaterialTheme.typography.labelSmall, color = ArizColors.Muted)
            }
        }
    }
}

@Composable
private fun UnitRow(unit: OverviewApartment, currency: Currency, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) ArizColors.BrandSoft else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (selected) ArizColors.Brand else ArizColors.Edge),
    ) {
        Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.projects_apt_name, unit.code), fontWeight = FontWeight.Black, color = ArizColors.Brand)
                Text(
                    stringResource(R.string.projects_apt_place, unit.manzana, unit.block, area(unit.areaM2)),
                    style = MaterialTheme.typography.bodySmall,
                    color = ArizColors.Muted,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(priceLabel(unit.price, currency), fontWeight = FontWeight.Bold, color = ArizColors.Ink)
                Text(unit.status.label(), style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = unit.status.color)
            }
        }
    }
}

@Composable
private fun ApartmentSheet(unit: OverviewApartment, currency: Currency, onClose: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ArizColors.Brand),
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.projects_apt_name_long, unit.code),
                    Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                    color = ArizColors.Brand,
                )
                TextButton(onClick = onClose) { Text(stringResource(R.string.projects_apt_close), color = ArizColors.Brand) }
            }
            Text(unit.address, style = MaterialTheme.typography.bodySmall, color = ArizColors.Muted)
            Fact(stringResource(R.string.projects_apt_manzana), unit.manzana)
            Fact(stringResource(R.string.projects_apt_block), unit.block)
            Fact(stringResource(R.string.projects_apt_floor), unit.floor.toString())
            Fact(stringResource(R.string.projects_apt_area), stringResource(R.string.projects_apt_area_value, area(unit.areaM2)))
            Fact(stringResource(R.string.projects_apt_price), priceLabel(unit.price, currency))
            Fact(stringResource(R.string.projects_apt_status), unit.status.label())
        }
    }
}

@Composable
private fun Fact(label: String, value: String) {
    Row {
        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, color = ArizColors.Muted)
        Text(value, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = ArizColors.Ink)
    }
}
