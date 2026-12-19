package com.mhyddnn.mubarokappmobile.feature.invoice_outlet.domain

import com.mhyddnn.mubarokappmobile.core.common.Result
import com.mhyddnn.mubarokappmobile.feature.invoice_outlet.data.InvoiceOutletDto
import com.mhyddnn.mubarokappmobile.feature.invoice_outlet.data.OutletDto
import com.mhyddnn.mubarokappmobile.feature.invoice_outlet.data.PlanDto
import com.mhyddnn.mubarokappmobile.feature.invoice_outlet.data.ProductDto
import kotlinx.coroutines.flow.Flow

interface InvoiceOutletRepository {
    suspend fun getInvoices(): Result<List<InvoiceOutlet>>
    suspend fun cachedInvoices(): List<InvoiceOutlet>
    suspend fun getInvoice(id: Int): Result<InvoiceOutlet>
    suspend fun cachedInvoice(id: Int): InvoiceOutlet?
    suspend fun getInvoiceDetail(id: Int): Result<InvoiceOutletDto>
    suspend fun cachedInvoiceDetail(id: Int): InvoiceOutletDto?
    suspend fun createInvoice(invoice: NewInvoiceOutlet): Result<CreateInvoiceOutcome>
    suspend fun cancelInvoice(id: Int): Result<Unit>
    val pendingInvoices: Flow<List<PendingInvoiceOutlet>>
    suspend fun retryPending(id: String)
    suspend fun discardPending(id: String)

    suspend fun getPlans(): Result<List<PlanDto>>
    suspend fun getOutlets(): Result<List<OutletDto>>
    suspend fun getProducts(): Result<List<ProductDto>>
}