package com.inmobiliaria.app_ariz.feature.payments.ui.portal

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.inmobiliaria.app_ariz.core.designsystem.component.ArizPrimaryButton
import com.inmobiliaria.app_ariz.core.designsystem.component.ArizSecondaryButton
import com.inmobiliaria.app_ariz.core.designsystem.theme.ArizColors
import com.inmobiliaria.app_ariz.core.ui.component.PanelCard
import com.inmobiliaria.app_ariz.core.ui.component.StatusPill
import com.inmobiliaria.app_ariz.feature.payments.R
import com.inmobiliaria.app_ariz.feature.payments.domain.model.OpenInstallment
import com.inmobiliaria.app_ariz.feature.payments.domain.model.Payment
import com.inmobiliaria.app_ariz.feature.payments.domain.model.PaymentStatus
import com.inmobiliaria.app_ariz.feature.payments.domain.model.PortalDocument
import com.inmobiliaria.app_ariz.feature.payments.domain.model.PortalState
import com.inmobiliaria.app_ariz.feature.payments.domain.model.Quote
import com.inmobiliaria.app_ariz.feature.payments.domain.model.ReviewStatus
import com.inmobiliaria.app_ariz.feature.payments.domain.model.Sale
import com.inmobiliaria.app_ariz.feature.payments.domain.model.VoucherTarget
import com.inmobiliaria.app_ariz.core.common.formatDay
import com.inmobiliaria.app_ariz.feature.payments.ui.formatMoney
import com.inmobiliaria.app_ariz.feature.payments.ui.paymentTypeLabel
import com.inmobiliaria.app_ariz.feature.payments.ui.reviewColor
import com.inmobiliaria.app_ariz.feature.payments.ui.reviewLabel

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black), color = ArizColors.Brand)
}

@Composable
private fun lotLabel(project: String, lot: String) = stringResource(R.string.pay_project_lot, project, lot)

/** Una fila de pago o cuota: concepto, proyecto, importe, fecha y, abajo, lo que el usuario puede hacer. */
@Composable
private fun PaymentCard(
    title: String,
    subtitle: String,
    amount: Double,
    dateLabel: String,
    modifier: Modifier = Modifier,
    pill: @Composable (() -> Unit)? = null,
    actions: @Composable ColumnScope.() -> Unit = {},
) {
    PanelCard(modifier) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = ArizColors.Ink)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = ArizColors.Muted)
                if (dateLabel.isNotBlank()) Text(dateLabel, style = MaterialTheme.typography.bodySmall, color = ArizColors.Muted)
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(formatMoney(amount), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black), color = ArizColors.Brand)
                pill?.invoke()
            }
        }
        actions()
    }
}

/** Cuotas del cronograma y pagos pendientes: el cliente envía aquí su boleta. */
@Composable
internal fun ColumnScope.PendingSection(portal: PortalState.Ready, onAction: (PortalAction) -> Unit) {
    val upcoming = portal.sales.mapNotNull { sale -> sale.nextInstallment?.let { sale to it } }
    val pending = portal.payments.filter { it.status != PaymentStatus.PAID }
    SectionTitle(stringResource(R.string.pay_section_pending))
    if (upcoming.isEmpty() && pending.isEmpty()) {
        PanelCard { Text(stringResource(R.string.pay_pending_empty), style = MaterialTheme.typography.bodyMedium, color = ArizColors.Muted) }
        return
    }
    upcoming.forEach { (sale, installment) -> InstallmentCard(sale, installment, onAction) }
    pending.forEach { PendingPaymentCard(it, onAction) }
}

@Composable
private fun InstallmentCard(sale: Sale, installment: OpenInstallment, onAction: (PortalAction) -> Unit) {
    val title = stringResource(R.string.pay_installment_n, installment.number)
    val description = "$title · ${formatMoney(installment.amount)} · ${lotLabel(sale.project, sale.lot)}"
    PaymentCard(
        title = title,
        subtitle = lotLabel(sale.project, sale.lot),
        amount = installment.amount,
        dateLabel = stringResource(R.string.pay_due, formatDay(installment.dueDate)),
        pill = { StatusPill(stringResource(R.string.pay_status_pending), ArizColors.Warning) },
    ) {
        SendButton(retry = false) { onAction(PortalAction.SendVoucher(VoucherTarget.Installment(installment.id), description)) }
    }
}

@Composable
private fun PendingPaymentCard(payment: Payment, onAction: (PortalAction) -> Unit) {
    val title = paymentTypeLabel(payment.type)
    val description = "$title · ${formatMoney(payment.amount)} · ${lotLabel(payment.project, payment.lot)}"
    val submission = payment.submission
    PaymentCard(
        title = title,
        subtitle = lotLabel(payment.project, payment.lot),
        amount = payment.amount,
        dateLabel = stringResource(R.string.pay_due, formatDay(payment.dueDate)),
        pill = {
            when (submission?.status) {
                ReviewStatus.PENDING -> StatusPill(stringResource(R.string.pay_voucher_in_review), ArizColors.Warning)
                ReviewStatus.REJECTED -> StatusPill(stringResource(R.string.pay_voucher_rejected), ArizColors.Error)
                else -> StatusPill(stringResource(R.string.pay_status_pending), ArizColors.Warning)
            }
        },
    ) {
        if (submission?.status == ReviewStatus.REJECTED) {
            submission.rejectionReason?.let {
                Text(stringResource(R.string.pay_reason, it), style = MaterialTheme.typography.bodySmall, color = ArizColors.Error)
            }
        }
        if (submission?.status != ReviewStatus.PENDING) {
            SendButton(retry = submission?.status == ReviewStatus.REJECTED) {
                onAction(PortalAction.SendVoucher(VoucherTarget.Payment(payment.id), description))
            }
        }
    }
}

@Composable
private fun SendButton(retry: Boolean, onClick: () -> Unit) {
    val label = stringResource(if (retry) R.string.pay_send_another else R.string.pay_send_voucher)
    if (retry) {
        ArizSecondaryButton(onClick = onClick, modifier = Modifier.fillMaxWidth()) { Text(label) }
    } else {
        ArizPrimaryButton(text = label, onClick = onClick, modifier = Modifier.fillMaxWidth())
    }
}

/** Pagos ya confirmados, con su recibo en PDF. */
@Composable
internal fun ColumnScope.PaidSection(payments: List<Payment>, downloading: PortalDocument?, onAction: (PortalAction) -> Unit) {
    val paid = payments.filter { it.status == PaymentStatus.PAID }
    if (paid.isEmpty()) return
    SectionTitle(stringResource(R.string.pay_section_paid))
    paid.forEach { payment ->
        PaymentCard(
            title = paymentTypeLabel(payment.type),
            subtitle = lotLabel(payment.project, payment.lot),
            amount = payment.amount,
            dateLabel = stringResource(R.string.pay_paid_on, formatDay(payment.paidAt ?: payment.dueDate)),
            pill = { StatusPill(stringResource(R.string.pay_status_paid), ArizColors.Success) },
        ) {
            if (payment.receiptAvailable) {
                val document = PortalDocument.Receipt(payment.id)
                DocumentButton(stringResource(R.string.pay_receipt), document, downloading, onAction)
            }
        }
    }
}

@Composable
internal fun ColumnScope.SalesSection(sales: List<Sale>) {
    if (sales.isEmpty()) return
    SectionTitle(stringResource(R.string.pay_section_sales))
    sales.forEach { sale ->
        PanelCard {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(lotLabel(sale.project, sale.lot), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = ArizColors.Ink, modifier = Modifier.weight(1f))
                Text(formatMoney(sale.price), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black), color = ArizColors.Brand)
            }
            Text(stringResource(R.string.pay_sale_date, formatDay(sale.saleDate)), style = MaterialTheme.typography.bodySmall, color = ArizColors.Muted)
            if (sale.installmentsCount > 0) {
                Text(
                    stringResource(R.string.pay_sale_installments, sale.installmentsPaid, sale.installmentsCount, formatMoney(sale.installmentAmount)),
                    style = MaterialTheme.typography.bodySmall,
                    color = ArizColors.Muted,
                )
            }
        }
    }
}

@Composable
internal fun ColumnScope.QuotesSection(quotes: List<Quote>, downloading: PortalDocument?, onAction: (PortalAction) -> Unit) {
    SectionTitle(stringResource(R.string.pay_section_quotes))
    if (quotes.isEmpty()) {
        PanelCard { Text(stringResource(R.string.pay_quotes_empty), style = MaterialTheme.typography.bodyMedium, color = ArizColors.Muted) }
        return
    }
    quotes.forEach { quote ->
        PaymentCard(
            title = lotLabel(quote.project, quote.lot),
            subtitle = formatDay(quote.createdAt),
            amount = quote.price,
            dateLabel = "",
            pill = { StatusPill(reviewLabel(quote.reviewStatus), reviewColor(quote.reviewStatus)) },
        ) {
            DocumentButton(stringResource(R.string.pay_quote_pdf), PortalDocument.Quote(quote.id), downloading, onAction)
        }
    }
}

@Composable
private fun DocumentButton(label: String, document: PortalDocument, downloading: PortalDocument?, onAction: (PortalAction) -> Unit) {
    ArizSecondaryButton(
        onClick = { onAction(PortalAction.OpenDocument(document)) },
        modifier = Modifier.fillMaxWidth(),
        enabled = downloading == null,
    ) {
        Text(if (downloading == document) stringResource(R.string.pay_opening) else label)
    }
}
