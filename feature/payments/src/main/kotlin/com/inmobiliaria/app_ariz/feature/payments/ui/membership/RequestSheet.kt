package com.inmobiliaria.app_ariz.feature.payments.ui.membership

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.inmobiliaria.app_ariz.core.designsystem.component.ArizPrimaryButton
import com.inmobiliaria.app_ariz.core.designsystem.component.ArizSecondaryButton
import com.inmobiliaria.app_ariz.core.designsystem.component.ArizTextField
import com.inmobiliaria.app_ariz.core.designsystem.theme.ArizColors
import com.inmobiliaria.app_ariz.core.ui.component.PaymentInstructionsCard
import com.inmobiliaria.app_ariz.core.ui.component.rememberLeaveGuard
import com.inmobiliaria.app_ariz.feature.payments.R
import com.inmobiliaria.app_ariz.feature.payments.domain.model.ArizProgram
import com.inmobiliaria.app_ariz.feature.payments.ui.programLabel
import com.inmobiliaria.app_ariz.feature.payments.ui.voucher.ReceiptPicker

/**
 * Hoja para solicitar una membresía: en Business e Impulsa, el nombre del negocio y el comprobante; en Club, el plan
 * elegido y (si tiene precio) el comprobante. Salir con datos sin enviar pregunta antes de descartar.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun RequestSheet(draft: RequestDraft, onAction: (MembershipAction) -> Unit) {
    val close = { onAction(MembershipAction.Dismiss) }
    val requestClose = rememberLeaveGuard(
        dirty = draft.isDirty && !draft.isSending,
        onLeave = close,
        title = stringResource(R.string.pay_leave_title),
        text = stringResource(R.string.pay_leave_text),
        confirmLabel = stringResource(R.string.pay_leave_confirm),
        dismissLabel = stringResource(R.string.pay_leave_stay),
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
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                stringResource(R.string.pay_request_title, programLabel(draft.program)),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = ArizColors.Ink,
            )
            draft.plan?.let { Text(planLabel(it), style = MaterialTheme.typography.bodyMedium, color = ArizColors.Muted) }

            if (draft.program != ArizProgram.CLUB) {
                ArizTextField(
                    value = draft.businessName,
                    onValueChange = { onAction(MembershipAction.BusinessNameChanged(it)) },
                    label = stringResource(R.string.pay_business_name),
                    modifier = Modifier.fillMaxWidth(),
                    required = true,
                    enabled = !draft.isSending,
                )
            }
            if (draft.needsReceipt) PaymentInstructionsCard(
                title = stringResource(R.string.pay_payment_title),
                notConfigured = stringResource(R.string.pay_payment_not_configured),
            )
            if (draft.needsReceipt) {
                ReceiptPicker(imageUri = draft.imageUri, onPick = { onAction(MembershipAction.ImageChosen(it)) }, enabled = !draft.isSending)
            } else {
                Text(stringResource(R.string.pay_free_plan_hint), style = MaterialTheme.typography.bodyMedium, color = ArizColors.Muted)
            }
            draft.error?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = ArizColors.Error) }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ArizSecondaryButton(onClick = requestClose, modifier = Modifier.weight(1f), enabled = !draft.isSending) {
                    Text(stringResource(R.string.pay_cancel))
                }
                ArizPrimaryButton(
                    text = stringResource(R.string.pay_request_send),
                    onClick = { onAction(MembershipAction.Send) },
                    modifier = Modifier.weight(1f),
                    enabled = draft.canSend,
                    isLoading = draft.isSending,
                )
            }
        }
    }
}
