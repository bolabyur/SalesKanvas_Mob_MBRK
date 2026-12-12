package com.mhyddnn.mubarokappmobile.feature.invoice_outlet.data

import com.mhyddnn.mubarokappmobile.core.network.ApiResponse
import retrofit2.Response
import retrofit2.http.*

interface InvoiceOutletApi {
    // Invoice
    @GET("transaksi/invoice")
    suspend fun getInvoices(): Response<ApiResponse<List<InvoiceOutletDto>>>

    @GET("transaksi/invoice/{id}")
    suspend fun getInvoice(@Path("id") id: Int): Response<ApiResponse<InvoiceOutletDto>>

    @POST("transaksi/invoice")
    suspend fun createInvoice(
        @Header("x-idempotency-key") idempotencyKey: String,
        @Body body: CreateInvoiceRequest
    ): Response<ApiResponse<InvoiceOutletDto>>

    @PATCH("transaksi/invoice/{id}/cancel")
    suspend fun cancelInvoice(@Path("id") id: Int): Response<ApiResponse<CancelInvoiceResponse>>

    // Master Data (Untuk Dropdown)
    @GET("plan")
    suspend fun getPlans(): Response<ApiResponse<PlanPaginationDto>>

    @GET("master/outlets")
    suspend fun getOutlets(): Response<ApiResponse<List<OutletDto>>>

    @GET("master/product")
    suspend fun getProducts(): Response<ApiResponse<List<ProductDto>>>
}