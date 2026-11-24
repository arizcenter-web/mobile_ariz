package com.inmobiliaria.app_ariz.feature.payments.ui.portal

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import com.inmobiliaria.app_ariz.core.designsystem.component.ArizPrimaryButton
import com.inmobiliaria.app_ariz.core.designsystem.component.ArizSecondaryButton
import com.inmobiliaria.app_ariz.core.designsystem.component.ArizTextField
import com.inmobiliaria.app_ariz.core.designsystem.theme.ArizColors
import com.inmobiliaria.app_ariz.core.ui.component.PanelCard
import com.inmobiliaria.app_ariz.feature.payments.R
import com.inmobiliaria.app_ariz.feature.payments.domain.validation.PaymentsValidator

/**
 * La cuenta aún no está vinculada con una ficha de cliente. Con el correo verificado el backend la vincula solo;
 * si no, se vincula con el DNI: el código llega al correo que la empresa tiene registrado, no al de la cuenta.
 */
@Composable
internal fun ColumnScope.LinkAccountCard(emailVerified: Boolean, link: LinkUiState, onAction: (PortalAction) -> Unit) {
    PanelCard {
        Text(
            stringResource(R.string.pay_link_title),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
            color = ArizColors.Brand,
        )
        Text(
            stringResource(if (emailVerified) R.string.pay_link_verified_hint else R.string.pay_link_intro),
            style = MaterialTheme.typography.bodyMedium,
            color = ArizColors.Muted,
        )
    }
    if (!emailVerified) {
        PanelCard {
            Text(stringResource(R.string.pay_verify_title), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = ArizColors.Ink)
            Text(stringResource(R.string.pay_verify_text), style = MaterialTheme.typography.bodySmall, color = ArizColors.Muted)
            ArizSecondaryButton(
                onClick = { onAction(PortalAction.SendVerification) },
                modifier = Modifier.fillMaxWidth(),
                enabled = !link.isSendingVerification,
            ) {
                Text(stringResource(if (link.isSendingVerification) R.string.pay_sending else R.string.pay_verify_send))
            }
        }
    }
    PanelCard {
        when (link.step) {
            LinkStep.DNI -> {
                ArizTextField(
                    value = link.dni,
                    onValueChange = { onAction(PortalAction.DniChanged(it)) },
                    label = stringResource(R.string.pay_link_dni),
                    modifier = Modifier.fillMaxWidth(),
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done,
                    enabled = !link.isBusy,
                )
                Text(stringResource(R.string.pay_link_dni_hint), style = MaterialTheme.typography.bodySmall, color = ArizColors.Muted)
            }
            LinkStep.CODE -> {
                Text(stringResource(R.string.pay_link_code_hint), style = MaterialTheme.typography.bodyMedium, color = ArizColors.Muted)
                ArizTextField(
                    value = link.code,
                    onValueChange = { onAction(PortalAction.CodeChanged(it)) },
                    label = stringResource(R.string.pay_link_code),
                    modifier = Modifier.fillMaxWidth(),
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done,
                    enabled = !link.isBusy,
                )
            }
        }
        link.error?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = ArizColors.Error) }
        when (link.step) {
            LinkStep.DNI -> ArizPrimaryButton(
                text = stringResource(R.string.pay_link_send_code),
                onClick = { onAction(PortalAction.RequestCode) },
                modifier = Modifier.fillMaxWidth(),
                enabled = PaymentsValidator.isValidDni(link.dni),
                isLoading = link.isBusy,
            )
            LinkStep.CODE -> {
                ArizPrimaryButton(
                    text = stringResource(R.string.pay_link_confirm),
                    onClick = { onAction(PortalAction.ConfirmCode) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = PaymentsValidator.isValidLinkCode(link.code),
                    isLoading = link.isBusy,
                )
                TextButton(onClick = { onAction(PortalAction.ChangeDni) }, enabled = !link.isBusy) {
                    Text(stringResource(R.string.pay_link_change_dni), color = ArizColors.Brand)
                }
            }
        }
    }
}
