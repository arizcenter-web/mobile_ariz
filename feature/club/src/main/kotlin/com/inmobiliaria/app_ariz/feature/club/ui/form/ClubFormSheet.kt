package com.inmobiliaria.app_ariz.feature.club.ui.form

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.inmobiliaria.app_ariz.core.designsystem.component.ArizDropdownField
import com.inmobiliaria.app_ariz.core.designsystem.component.ArizPrimaryButton
import com.inmobiliaria.app_ariz.core.designsystem.component.ArizSecondaryButton
import com.inmobiliaria.app_ariz.core.designsystem.component.ArizTextField
import com.inmobiliaria.app_ariz.core.designsystem.theme.ArizColors
import com.inmobiliaria.app_ariz.core.ui.component.rememberLeaveGuard
import com.inmobiliaria.app_ariz.feature.club.R
import com.inmobiliaria.app_ariz.feature.club.domain.model.ArizProject
import com.inmobiliaria.app_ariz.feature.club.domain.model.MaritalStatus
import com.inmobiliaria.app_ariz.feature.club.domain.model.PurchaseType
import com.inmobiliaria.app_ariz.feature.club.domain.model.SubscriptionDraft
import com.inmobiliaria.app_ariz.feature.club.domain.validation.ClubField
import com.inmobiliaria.app_ariz.feature.club.domain.validation.ClubFieldError
import com.inmobiliaria.app_ariz.feature.club.domain.validation.ClubFormValidator
import com.inmobiliaria.app_ariz.feature.club.ui.ClubFormState
import com.inmobiliaria.app_ariz.feature.club.ui.durationLabel
import com.inmobiliaria.app_ariz.feature.club.ui.maritalLabel
import com.inmobiliaria.app_ariz.feature.club.ui.purchaseTypeLabel

/**
 * Hoja para solicitar una membresía de ARIZ Club, con las mismas secciones y reglas del web: duración, datos
 * personales, ubicación y, si la persona es cliente de ARIZ, los datos de su compra. Salir con datos escritos (botón,
 * gesto o fondo) pregunta antes de descartar.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ClubFormSheet(
    form: ClubFormState,
    prefilled: SubscriptionDraft,
    projects: List<ArizProject>,
    onChange: ((SubscriptionDraft) -> SubscriptionDraft) -> Unit,
    onSubmit: () -> Unit,
    onDismiss: () -> Unit,
) {
    val draft = form.draft
    val busy = form.isSending
    val requestClose = rememberLeaveGuard(
        dirty = form.isDirty(prefilled) && !busy,
        onLeave = onDismiss,
        title = stringResource(R.string.club_leave_title),
        text = stringResource(R.string.club_leave_text),
        confirmLabel = stringResource(R.string.club_leave_confirm),
        dismissLabel = stringResource(R.string.club_leave_stay),
    )

    @Composable
    fun textField(
        label: String,
        value: String,
        target: ClubField?,
        keyboard: KeyboardType = KeyboardType.Text,
        placeholder: String? = null,
        multiline: Boolean = false,
        update: (SubscriptionDraft, String) -> SubscriptionDraft,
    ) = ArizTextField(
        value = value,
        onValueChange = { text -> onChange { update(it, text) } },
        label = label,
        modifier = Modifier.fillMaxWidth(),
        placeholder = placeholder,
        errorText = target?.let { form.errors[it] }?.let { errorText(it) },
        enabled = !busy,
        keyboardType = keyboard,
        imeAction = if (multiline) ImeAction.Default else ImeAction.Next,
        singleLine = !multiline,
        minLines = if (multiline) 2 else 1,
    )

    ModalBottomSheet(
        onDismissRequest = requestClose,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                stringResource(R.string.club_form_title, form.plan.name),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = ArizColors.Ink,
            )

            if (form.plan.durationOptions.size > 1) {
                SectionTitle(stringResource(R.string.club_sec_duration))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    form.plan.durationOptions.forEach { months ->
                        FilterChip(
                            selected = draft.durationMonths == months,
                            onClick = { onChange { it.copy(durationMonths = months) } },
                            label = { Text(durationLabel(months)) },
                            enabled = !busy,
                        )
                    }
                }
            }

            SectionTitle(stringResource(R.string.club_sec_personal))
            textField(stringResource(R.string.club_f_full_name), draft.fullName, ClubField.FULL_NAME) { d, v -> d.copy(fullName = v.take(200)) }
            textField(stringResource(R.string.club_f_email), draft.email, ClubField.EMAIL, KeyboardType.Email) { d, v -> d.copy(email = v.take(120)) }
            textField(stringResource(R.string.club_f_dni), draft.dni, ClubField.DNI, KeyboardType.Number) { d, v -> d.copy(dni = v.filter(Char::isDigit).take(8)) }
            textField(stringResource(R.string.club_f_phone), draft.phone, ClubField.PHONE, KeyboardType.Phone) { d, v -> d.copy(phone = v.filter(Char::isDigit).take(9)) }
            textField(stringResource(R.string.club_f_birth), draft.birthDate, ClubField.BIRTH_DATE, KeyboardType.Number, placeholder = stringResource(R.string.club_f_birth_hint)) { d, v ->
                d.copy(birthDate = v.filter { it.isDigit() || it == '-' }.take(10))
            }
            DropdownWithError(
                error = form.errors[ClubField.MARITAL_STATUS],
            ) {
                ArizDropdownField(
                    label = stringResource(R.string.club_f_marital),
                    selected = draft.maritalStatus,
                    options = listOf<MaritalStatus?>(null) + MaritalStatus.entries,
                    optionLabel = { maritalLabel(it) },
                    onSelected = { value -> onChange { it.copy(maritalStatus = value) } },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !busy,
                )
            }

            SectionTitle(stringResource(R.string.club_sec_location))
            textField(stringResource(R.string.club_f_address), draft.address, ClubField.ADDRESS, multiline = true) { d, v -> d.copy(address = v.take(ClubFormValidator.AddressMax)) }
            textField(stringResource(R.string.club_f_region), draft.region, ClubField.REGION) { d, v -> d.copy(region = v.take(100)) }
            textField(stringResource(R.string.club_f_province), draft.province, ClubField.PROVINCE) { d, v -> d.copy(province = v.take(100)) }
            textField(stringResource(R.string.club_f_district), draft.district, ClubField.DISTRICT) { d, v -> d.copy(district = v.take(100)) }

            SectionTitle(stringResource(R.string.club_sec_client))
            CheckRow(stringResource(R.string.club_f_is_client), draft.isClient, !busy) { checked -> onChange { it.copy(isClient = checked) } }
            if (draft.isClient) {
                PurchaseFields(form, projects, busy, onChange)
            }
            textField(stringResource(R.string.club_f_advisor), draft.advisorName, null) { d, v -> d.copy(advisorName = v.take(150)) }

            CheckRow(stringResource(R.string.club_f_terms), draft.acceptTerms, !busy) { checked -> onChange { it.copy(acceptTerms = checked) } }
            form.errors[ClubField.TERMS]?.let { Text(errorText(it), style = MaterialTheme.typography.bodySmall, color = ArizColors.Error) }
            form.error?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = ArizColors.Error) }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ArizSecondaryButton(onClick = requestClose, modifier = Modifier.weight(1f), enabled = !busy) { Text(stringResource(R.string.club_cancel)) }
                ArizPrimaryButton(text = stringResource(R.string.club_form_send), onClick = onSubmit, modifier = Modifier.weight(1f), isLoading = busy)
            }
        }
    }
}

/** Datos de la compra del cliente: qué compró, en qué proyecto, y (en lotes) la manzana. */
@Composable
private fun PurchaseFields(form: ClubFormState, projects: List<ArizProject>, busy: Boolean, onChange: ((SubscriptionDraft) -> SubscriptionDraft) -> Unit) {
    val draft = form.draft
    // Cada tipo tiene sus propios proyectos: se muestran solo los de su categoría.
    val options = projects.filter { it.category == draft.purchaseType?.category }
    DropdownWithError(error = form.errors[ClubField.PURCHASE_TYPE]) {
        ArizDropdownField(
            label = stringResource(R.string.club_f_purchase_type),
            selected = draft.purchaseType,
            options = listOf<PurchaseType?>(null) + PurchaseType.entries,
            optionLabel = { purchaseTypeLabel(it) },
            // Cambiar el tipo descarta el proyecto y la manzana elegidos.
            onSelected = { type -> onChange { it.copy(purchaseType = type, purchaseProjectId = "", purchaseBlock = "") } },
            modifier = Modifier.fillMaxWidth(),
            enabled = !busy,
        )
    }
    DropdownWithError(error = form.errors[ClubField.PURCHASE_PROJECT]) {
        ArizDropdownField(
            label = stringResource(R.string.club_f_project),
            selected = options.firstOrNull { it.id == draft.purchaseProjectId },
            options = listOf<ArizProject?>(null) + options,
            optionLabel = { it?.name ?: stringResource(R.string.club_select) },
            onSelected = { project -> onChange { it.copy(purchaseProjectId = project?.id.orEmpty()) } },
            modifier = Modifier.fillMaxWidth(),
            enabled = !busy && draft.purchaseType != null,
        )
    }
    if (draft.purchaseType == PurchaseType.LOT) {
        ArizTextField(
            value = draft.purchaseBlock,
            onValueChange = { text -> onChange { it.copy(purchaseBlock = text.take(20)) } },
            label = stringResource(R.string.club_f_block),
            modifier = Modifier.fillMaxWidth(),
            errorText = form.errors[ClubField.PURCHASE_BLOCK]?.let { errorText(it) },
            enabled = !busy,
        )
    }
    ArizTextField(
        value = draft.purchaseReference,
        onValueChange = { text -> onChange { it.copy(purchaseReference = text.take(50)) } },
        label = stringResource(if (draft.purchaseType == PurchaseType.LOT) R.string.club_f_lot_number else R.string.club_f_unit_number),
        modifier = Modifier.fillMaxWidth(),
        errorText = form.errors[ClubField.PURCHASE_REFERENCE]?.let { errorText(it) },
        enabled = !busy,
    )
    ArizTextField(
        value = draft.purchasePrice,
        onValueChange = { text -> onChange { it.copy(purchasePrice = text.filter { c -> c.isDigit() || c == '.' }.take(12)) } },
        label = stringResource(R.string.club_f_price),
        modifier = Modifier.fillMaxWidth(),
        errorText = form.errors[ClubField.PURCHASE_PRICE]?.let { errorText(it) },
        keyboardType = KeyboardType.Decimal,
        enabled = !busy,
    )
}

@Composable
private fun SectionTitle(text: String) {
    Text(text.uppercase(), style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black), color = ArizColors.Accent)
}

@Composable
private fun CheckRow(label: String, checked: Boolean, enabled: Boolean, onChecked: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked = checked, onCheckedChange = onChecked, enabled = enabled)
        Text(label, style = MaterialTheme.typography.bodyMedium, color = ArizColors.Ink)
    }
}

/** El selector no muestra errores por sí mismo: se agrega el texto del error debajo. */
@Composable
private fun DropdownWithError(error: ClubFieldError?, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        content()
        error?.let { Text(errorText(it), style = MaterialTheme.typography.bodySmall, color = ArizColors.Error) }
    }
}

@Composable
private fun errorText(error: ClubFieldError): String = stringResource(
    when (error) {
        ClubFieldError.REQUIRED -> R.string.club_err_required
        ClubFieldError.INVALID_EMAIL -> R.string.club_err_email
        ClubFieldError.INVALID_DNI -> R.string.club_err_dni
        ClubFieldError.INVALID_PHONE -> R.string.club_err_phone
        ClubFieldError.INVALID_DATE -> R.string.club_err_date
        ClubFieldError.FUTURE_DATE -> R.string.club_err_future
        ClubFieldError.INVALID_PRICE -> R.string.club_err_price
        ClubFieldError.TERMS_REQUIRED -> R.string.club_err_terms
    },
)
