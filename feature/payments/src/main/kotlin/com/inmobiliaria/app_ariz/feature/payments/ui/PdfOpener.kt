package com.inmobiliaria.app_ariz.feature.payments.ui

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import java.io.File

/** Abre un PDF de la caché de la app con otra app; si no hay visor, ofrece compartirlo. */
internal fun openPdf(context: Context, path: String) {
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.paymentfiles", File(path))
    val view = Intent(Intent.ACTION_VIEW).setDataAndType(uri, "application/pdf").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    val intent = if (view.resolveActivity(context.packageManager) != null) {
        view
    } else {
        Intent.createChooser(
            Intent(Intent.ACTION_SEND).setType("application/pdf").putExtra(Intent.EXTRA_STREAM, uri).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION),
            "PDF",
        )
    }
    context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
}
