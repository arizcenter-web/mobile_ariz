package com.inmobiliaria.app_ariz.feature.payments.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.inmobiliaria.app_ariz.feature.payments.R

/** Aviso de una sola vez tras una acción; el ViewModel lo emite y la pantalla lo traduce a texto. */
sealed interface PaymentsMessage {
    data object VoucherSent : PaymentsMessage

    data object LinkCodeSent : PaymentsMessage

    data object Linked : PaymentsMessage

    data object VerificationSent : PaymentsMessage

    data object RequestSent : PaymentsMessage

    data class Failure(val text: String) : PaymentsMessage
}

@Composable
fun PaymentsMessage?.text(): String? = when (this) {
    null -> null
    PaymentsMessage.VoucherSent -> stringResource(R.string.pay_msg_voucher_sent)
    PaymentsMessage.LinkCodeSent -> stringResource(R.string.pay_msg_code_sent)
    PaymentsMessage.Linked -> stringResource(R.string.pay_msg_linked)
    PaymentsMessage.VerificationSent -> stringResource(R.string.pay_msg_verification_sent)
    PaymentsMessage.RequestSent -> stringResource(R.string.pay_msg_request_sent)
    is PaymentsMessage.Failure -> text
}
