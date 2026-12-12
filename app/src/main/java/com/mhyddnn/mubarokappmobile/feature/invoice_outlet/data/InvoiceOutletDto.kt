package com.mhyddnn.mubarokappmobile.feature.invoice_outlet.data

import com.google.gson.annotations.SerializedName

// --- REQUEST ---
data class CreateInvoiceRequest(
    @SerializedName("outlet_id") val outletId: Int,
    @SerializedName("sales_kanvas_plan_id") val salesKanvasPlanId: Int,
    @SerializedName("tipe_pembayaran") val tipePembayaran: String,
    @SerializedName("tgl_invoice") val tglInvoice: String,
    val details: List<CreateInvoiceDetailRequest>
)

data class CreateInvoiceDetailRequest(
    @SerializedName("produk_id") val produkId: Int,
    val qty: Int
)

// --- RESPONSE INVOICE ---
data class CancelInvoiceResponse(val success: Boolean, val message: String)

data class InvoiceOutletDto(
    val id: Int,
    @SerializedName("outlet_id") val outletId: Int,
    @SerializedName("sales_kanvas_plan_id") val salesKanvasPlanId: Int,
    @SerializedName("document_number") val documentNumber: String? = null,
    @SerializedName("tipe_pembayaran") val tipePembayaran: String? = null,
    @SerializedName("total_tagihan") val totalTagihan: String? = null,
    @SerializedName("tgl_invoice") val tglInvoice: String? = null,
    val status: String? = null,
    val outlet: OutletDto? = null,
    val salesKanvasPlan: PlanDto? = null,
    @SerializedName("detailInvoiceOutlets") val detailInvoiceOutlets: List<DetailInvoiceOutletDto>? = null,
    @SerializedName("kartuPiutangOutlet") val kartuPiutangOutlet: KartuPiutangOutletDto? = null
)

data class DetailInvoiceOutletDto(
    val id: Int,
    @SerializedName("batch_id") val batchId: Int,
    @SerializedName("produk_id") val produkId: Int,
    val qty: Int,
    @SerializedName("harga_satuan") val hargaSatuan: String? = null,
    val subtotal: String? = null,
    val produk: ProductDto? = null,
    val batch: BatchDto? = null
)

data class KartuPiutangOutletDto(
    @SerializedName("sisa_piutang") val sisaPiutang: String? = null,
    @SerializedName("jatuh_tempo") val jatuhTempo: String? = null
)

// --- MASTER DATA ---
data class PlanPaginationDto(
    val items: List<PlanDto>? = null
)

data class PlanDto(
    val id: Int,
    val invoice: String? = null,
    @SerializedName("tgl_pergi_kanvas") val tglPergiKanvas: String? = null
)

data class OutletDto(
    val id: Int,
    @SerializedName("nama_toko") val namaToko: String? = null,
    @SerializedName("tipe_harga_id") val tipeHargaId: Int? = null,
    val alamat: String? = null
)

data class ProductDto(
    val id: Int,
    val name: String? = null,
    val code: String? = null,
    @SerializedName("produkHargas") val produkHargas: List<ProdukHargaDto>? = null
)

data class ProdukHargaDto(
    @SerializedName("tipe_harga_id") val tipeHargaId: Int,
    val harga: Double
)

data class BatchDto(
    val id: Int,
    @SerializedName("kode_batch") val kodeBatch: String? = null,
    @SerializedName("expired_date") val expiredDate: String? = null
)