package com.mhyddnn.mubarokappmobile.feature.invoice_outlet.domain

data class InvoiceOutlet(
    val id: Int,
    val documentNumber: String?,
    val outletName: String?,
    val totalTagihan: Double, // Dikonversi dari String (Decimal)
    val tglInvoice: String,
    val status: String,
    val tipePembayaran: String
)

data class InvoiceOutletDetail(
    val produkId: Int,
    val produkName: String?,
    val qty: Int,
    val hargaSatuan: Double,
    val subtotal: Double
)

data class NewInvoiceOutlet(
    val outletId: Int,
    val salesKanvasPlanId: Int,
    val tipePembayaran: String,
    val tglInvoice: String,
    val details: List<NewInvoiceOutletDetail>
)

data class NewInvoiceOutletDetail(
    val produkId: Int,
    val qty: Int
)

/** Item antrean sinkron (offline) */
data class PendingInvoiceOutlet(
    val id: String, // UUID (Idempotency Key)
    val outletId: Int,
    val totalTagihan: Double,
    val failedMessage: String?
)

sealed interface CreateInvoiceOutcome {
    data class Created(val invoice: InvoiceOutlet) : CreateInvoiceOutcome
    data object Queued : CreateInvoiceOutcome
}