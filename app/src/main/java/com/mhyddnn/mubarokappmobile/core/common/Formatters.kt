package com.mhyddnn.mubarokappmobile.core.common

import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

object Formatters {

    // Gunakan getNumberInstance (bukan getCurrencyInstance) agar tidak ada simbol otomatis
    private val numberFormat: NumberFormat = NumberFormat.getNumberInstance(Locale("in", "ID")).apply {
        maximumFractionDigits = 0
    }

    val apiDate: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    private val displayDate: DateTimeFormatter =
        DateTimeFormatter.ofPattern("dd MMM yyyy", Locale("in", "ID"))

    /** 983000 -> "Rp 983.000". Menerima Long agar aman dari pembulatan. */
    fun rupiah(amount: Long): String = "Rp ${numberFormat.format(amount)}"

    fun displayDate(isoDate: String): String =
        runCatching { LocalDate.parse(isoDate, apiDate).format(displayDate) }
            .getOrDefault(isoDate)

    fun displayIsoDate(iso: String): String = displayDate(iso.take(10))

    fun toApiDate(date: LocalDate): String = date.format(apiDate)
}