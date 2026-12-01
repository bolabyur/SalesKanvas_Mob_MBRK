package com.mhyddnn.mubarokappmobile.feature.visit.ui

import com.mhyddnn.mubarokappmobile.core.designsystem.ChipSpec
import com.mhyddnn.mubarokappmobile.core.designsystem.StatusTone

/**
 * Status kunjungan (string dari BE) → label & warna chip.
 * Case-insensitive; status baru yang belum dikenal tetap tampil netral (app lama tidak crash).
 */
object VisitStatusUi {
    const val PLANNED = "DIRENCANAKAN"
    const val DONE = "SELESAI"
    const val CANCELLED = "BATAL"

    fun status(status: String): ChipSpec = when (status.uppercase()) {
        PLANNED -> ChipSpec("Direncanakan", StatusTone.Info)
        DONE -> ChipSpec("Selesai", StatusTone.Success)
        CANCELLED -> ChipSpec("Batal", StatusTone.Danger)
        else -> ChipSpec(status, StatusTone.Neutral)
    }
}