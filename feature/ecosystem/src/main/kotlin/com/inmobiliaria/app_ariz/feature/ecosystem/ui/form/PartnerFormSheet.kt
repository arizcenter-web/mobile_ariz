package com.inmobiliaria.app_ariz.feature.ecosystem.ui.form

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.inmobiliaria.app_ariz.core.designsystem.component.ArizPrimaryButton
import com.inmobiliaria.app_ariz.core.designsystem.component.ArizSecondaryButton
import com.inmobiliaria.app_ariz.core.designsystem.component.ArizTextField
import com.inmobiliaria.app_ariz.core.designsystem.theme.ArizColors
import com.inmobiliaria.app_ariz.core.ui.component.rememberLeaveGuard
import com.inmobiliaria.app_ariz.feature.ecosystem.R
import com.inmobiliaria.app_ariz.feature.ecosystem.domain.model.PartnerDraft
import com.inmobiliaria.app_ariz.feature.ecosystem.domain.validation.PartnerField
import com.inmobiliaria.app_ariz.feature.ecosystem.domain.validation.PartnerFieldError
import com.inmobiliaria.app_ariz.feature.ecosystem.domain.validation.PartnerFormValidator
import com.inmobiliaria.app_ariz.feature.ecosystem.ui.service.PartnerFormState

/**
 * Hoja para suscribir un negocio a un servicio del ecosistema. El contacto arranca con los datos de la cuenta. Salir con
 * datos escritos (botón, gesto o fondo) pregunta antes de descartar.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PartnerFormSheet(
    form: PartnerFormState,
    prefilled: PartnerDraft,
    serviceName: String,
    onChange: ((PartnerDraft) -> PartnerDraft) -> Unit,
    onSubmit: () -> Unit,
    onDismiss: () -> Unit,
) {
    val draft = form.draft
    val busy = form.isSending
    val requestClose = rememberLeaveGuard(
        dirty = form.isDirty(prefilled) && !busy,
        onLeave = onDismiss,
        title = stringResource(R.string.eco_leave_title),
        text = stringResource(R.string.eco_leave_text),
        confirmLabel = stringResource(R.string.eco_leave_confirm),
        dismissLabel = stringResource(R.string.eco_leave_stay),
    )
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onChange { it.copy(logoUri = uri.toString()) }
    }

    @Composable
    fun formField(
        label: String,
        value: String,
        target: PartnerField?,
        modifier: Modifier = Modifier.fillMaxWidth(),
        keyboard: KeyboardType = KeyboardType.Text,
        required: Boolean = false,
        multiline: Boolean = false,
        update: (PartnerDraft, String) -> PartnerDraft,
    ) = ArizTextField(
        value = value,
        onValueChange = { text -> onChange { update(it, text) } },
        label = label,
        modifier = modifier,
        errorText = target?.let { form.errors[it] }?.let { errorText(it) },
        required = required,
        enabled = !busy,
        keyboardType = keyboard,
        imeAction = if (multiline) ImeAction.Default else ImeAction.Next,
        singleLine = !multiline,
        minLines = if (multiline) 3 else 1,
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
                stringResource(R.string.eco_form_title, serviceName),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = ArizColors.Ink,
            )
            formField(stringResource(R.string.eco_f_business_name), draft.businessName, PartnerField.BUSINESS_NAME, required = true) { d, v ->
                d.copy(businessName = v.take(PartnerFormValidator.BusinessNameMax))
            }
            formField(stringResource(R.string.eco_f_ruc), draft.ruc, PartnerField.RUC, keyboard = KeyboardType.Number, required = true) { d, v ->
                d.copy(ruc = v.filter(Char::isDigit).take(11))
            }
            formField(stringResource(R.string.eco_f_category), draft.category, PartnerField.CATEGORY, required = true) { d, v -> d.copy(category = v.take(80)) }
            formField(stringResource(R.string.eco_f_description), draft.description, PartnerField.DESCRIPTION, required = true, multiline = true) { d, v ->
                d.copy(description = v.take(PartnerFormValidator.DescriptionMax))
            }
            formField(stringResource(R.string.eco_f_offer), draft.offer, null) { d, v -> d.copy(offer = v.take(PartnerFormValidator.OfferMax)) }
            formField(stringResource(R.string.eco_f_whatsapp), draft.whatsapp, PartnerField.WHATSAPP, keyboard = KeyboardType.Phone, required = true) { d, v ->
                d.copy(whatsapp = v.filter(Char::isDigit).take(9))
            }
            formField(stringResource(R.string.eco_f_website), draft.website, PartnerField.WEBSITE, keyboard = KeyboardType.Uri) { d, v -> d.copy(website = v.take(200)) }
            formField(stringResource(R.string.eco_f_social), draft.socialLink, PartnerField.SOCIAL_LINK, keyboard = KeyboardType.Uri) { d, v -> d.copy(socialLink = v.take(200)) }

            LogoPicker(logoUri = draft.logoUri, enabled = !busy, onPick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }, onRemove = { onChange { it.copy(logoUri = null) } })

            formField(stringResource(R.string.eco_f_contact_name), draft.contactName, PartnerField.CONTACT_NAME, required = true) { d, v -> d.copy(contactName = v.take(120)) }
            formField(stringResource(R.string.eco_f_contact_email), draft.contactEmail, PartnerField.CONTACT_EMAIL, keyboard = KeyboardType.Email, required = true) { d, v ->
                d.copy(contactEmail = v.take(120))
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = draft.acceptTerms, onCheckedChange = { checked -> onChange { it.copy(acceptTerms = checked) } }, enabled = !busy)
                Text(stringResource(R.string.eco_f_terms), style = MaterialTheme.typography.bodyMedium, color = ArizColors.Ink)
            }
            form.errors[PartnerField.TERMS]?.let { Text(errorText(it), style = MaterialTheme.typography.bodySmall, color = ArizColors.Error) }
            form.error?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = ArizColors.Error) }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ArizSecondaryButton(onClick = requestClose, modifier = Modifier.weight(1f), enabled = !busy) { Text(stringResource(R.string.eco_cancel)) }
                ArizPrimaryButton(text = stringResource(R.string.eco_form_send), onClick = onSubmit, modifier = Modifier.weight(1f), isLoading = busy)
            }
        }
    }
}

@Composable
private fun LogoPicker(logoUri: String?, enabled: Boolean, onPick: () -> Unit, onRemove: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(R.string.eco_f_logo), style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold), color = ArizColors.Brand)
        if (logoUri == null) {
            ArizSecondaryButton(onClick = onPick, modifier = Modifier.fillMaxWidth(), enabled = enabled) { Text(stringResource(R.string.eco_logo_pick)) }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                AsyncImage(
                    model = logoUri,
                    contentDescription = stringResource(R.string.eco_logo_preview),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(72.dp).clip(RoundedCornerShape(12.dp)),
                )
                ArizSecondaryButton(onClick = onRemove, enabled = enabled) { Text(stringResource(R.string.eco_logo_remove)) }
            }
        }
    }
}

@Composable
private fun errorText(error: PartnerFieldError): String = stringResource(
    when (error) {
        PartnerFieldError.REQUIRED -> R.string.eco_err_required
        PartnerFieldError.INVALID_RUC -> R.string.eco_err_ruc
        PartnerFieldError.INVALID_WHATSAPP -> R.string.eco_err_whatsapp
        PartnerFieldError.INVALID_URL -> R.string.eco_err_url
        PartnerFieldError.INVALID_EMAIL -> R.string.eco_err_email
        PartnerFieldError.TERMS_REQUIRED -> R.string.eco_err_terms
    },
)
