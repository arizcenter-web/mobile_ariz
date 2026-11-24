package com.inmobiliaria.app_ariz.feature.payments.ui.voucher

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
import com.inmobiliaria.app_ariz.feature.payments.domain.model.VoucherTarget
import com.inmobiliaria.app_ariz.feature.payments.domain.validation.PaymentsValidator

/**
 * Hoja para enviar la imagen de una boleta o comprobante con un comentario opcional. Salir con una imagen elegida
 * o un comentario escrito (botón, gesto o fondo) pregunta antes de descartar.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoucherSheet(
    draft: VoucherDraft,
    onImage: (String) -> Unit,
    onNote: (String) -> Unit,
    onSend: () -> Unit,
    onDismiss: () -> Unit,
) {
    val requestClose = rememberLeaveGuard(
        dirty = draft.isDirty && !draft.isSending,
        onLeave = onDismiss,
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
                stringResource(R.string.pay_voucher_title),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = ArizColors.Ink,
            )
            Text(draft.description, style = MaterialTheme.typography.bodyMedium, color = ArizColors.Muted)

            if (draft.target is VoucherTarget.Partner) {
                PaymentInstructionsCard(
                    title = stringResource(R.string.pay_payment_title),
                    notConfigured = stringResource(R.string.pay_payment_not_configured),
                )
            }

            ReceiptPicker(imageUri = draft.imageUri, onPick = onImage, enabled = !draft.isSending)

            ArizTextField(
                value = draft.note,
                onValueChange = { onNote(it.take(PaymentsValidator.NoteMaxLength)) },
                label = stringResource(R.string.pay_voucher_note),
                modifier = Modifier.fillMaxWidth(),
                singleLine = false,
                minLines = 2,
                enabled = !draft.isSending,
            )
            draft.error?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = ArizColors.Error) }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ArizSecondaryButton(onClick = requestClose, modifier = Modifier.weight(1f), enabled = !draft.isSending) {
                    Text(stringResource(R.string.pay_cancel))
                }
                ArizPrimaryButton(
                    text = stringResource(R.string.pay_voucher_send),
                    onClick = onSend,
                    modifier = Modifier.weight(1f),
                    enabled = draft.imageUri != null,
                    isLoading = draft.isSending,
                )
            }
        }
    }
}
