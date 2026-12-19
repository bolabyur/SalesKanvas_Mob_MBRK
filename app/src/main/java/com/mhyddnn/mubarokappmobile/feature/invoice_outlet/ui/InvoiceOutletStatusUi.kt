package com.mhyddnn.mubarokappmobile.feature.invoice_outlet.ui

import com.mhyddnn.mubarokappmobile.core.designsystem.ChipSpec
import com.mhyddnn.mubarokappmobile.core.designsystem.StatusTone

object InvoiceOutletStatusUi {
    fun status(status: String): ChipSpec = when (status.uppercase()) {
        "DRAFT" -> ChipSpec("Draft", StatusTone.Neutral)
        "TERKIRIM" -> ChipSpec("Terkirim", StatusTone.Neutral)
        "BATAL" -> ChipSpec("Batal", StatusTone.Danger)
        "LUNAS" -> ChipSpec("Lunas", StatusTone.Success)
        else -> ChipSpec(status.ifBlank { "-" }, StatusTone.Neutral)
    }
}